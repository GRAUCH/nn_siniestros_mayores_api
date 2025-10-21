package com.velogica.batch.nnsiniestrosmayoresapi.businesslogic;

import java.io.IOException;
import java.rmi.RemoteException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

import javax.xml.rpc.ServiceException;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;

import com.scortelemed.servicios.Pago;
import com.scortelemed.servicios.TipoPerceptor;
import com.velogica.batch.nnsiniestrosmayoresapi.config.SingletonProperties;
import com.velogica.batch.nnsiniestrosmayoresapi.constants.NNSiniestrosMayoresApiConstants;
import com.velogica.batch.nnsiniestrosmayoresapi.enums.PaymentStateType;
import com.velogica.batch.nnsiniestrosmayoresapi.exceptions.AccessTokenException;
import com.velogica.batch.nnsiniestrosmayoresapi.models.ApiResponseModel;
import com.velogica.batch.nnsiniestrosmayoresapi.models.DossierDB;
import com.velogica.batch.nnsiniestrosmayoresapi.models.IndemnityDB;
import com.velogica.batch.nnsiniestrosmayoresapi.thirdpartyservices.FrontalApi;
import com.velogica.batch.nnsiniestrosmayoresapi.thirdpartyservices.NNSeniorClaimsApi;
import com.velogica.batch.nnsiniestrosmayoresapi.utils.DataBaseUtils;
import com.velogica.client.nn_senior_claims.ApiException;
import com.velogica.client.nn_senior_claims.model.AddIndemnityPayReportResponse;
import com.velogica.client.nn_senior_claims.model.ContractPayReportsIndemnity;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/** The Constant log. */
@Slf4j

/**
 * Instantiates a new expense process.
 *
 * @param dossierDB      the dossier DB
 * @param sp             the sp
 * @param dbUtils        the db utils
 * @param emailOperator  the email operator
 * @param emailItSupport the email it support
 */
@AllArgsConstructor
public class IndemnityProcess {

    // Class fields
    // ===============================//
    /** Table dossier retrieved from DB. */
    private DossierDB dossierDB;

    /** The sp. */
    private SingletonProperties sp;

    /** The db utils. */
    private DataBaseUtils dbUtils;

    /** The mail service. */
    private NNSendEmails emailOperator;

    /** The email it support. */
    private NNSendEmails emailItSupport;

    /**
     * Insert in BD.
     * 
     * Method to compare the crm dossier and the bd dossier, and if the crm dossier
     * has object indemnity (payments in dossier json) that are not in the db
     * dossier, insert the indemnity data of the new indmnity into the database.
     *
     * @return true, if successful
     */
    public boolean insertIndemnitiesInBD() {
        boolean isOld = false;

        // First we create a new array with the new crm provisions
        // We iterate the crm array and compare its elements with the database array and
        // if there are elements in the crm array that are not in the database array we
        // add to newProvisions list.

        for (Pago crmPayment : dossierDB.getDossier().getListaSiniestros()[0].getPagos()) {
            isOld = false;

            // To verify that the indmity had not yet been processed
            if (dossierDB.getDossierBeforeUpdate().getListaSiniestros()[0].getPagos() != null) {
                for (Pago dbPago : dossierDB.getDossierBeforeUpdate().getListaSiniestros()[0].getPagos()) {
                    if (crmPayment.getIdPago().equals(dbPago.getIdPago())) {
                        try {
                            isOld = dbUtils.getIndemnityByPagoId(dbPago.getIdPago());
                        } catch (Exception e) {
                            isOld = false;
                        }
                    }
                }
            }
            if (!isOld) {
                IndemnityDB indemnityDB = null;

                // Next, we check the type of expense other than payments:
                if (!crmPayment.getTipoPerceptor().getValue().equals(TipoPerceptor._COLABORADOR)) {
                    indemnityDB = fillIndemnity(crmPayment);

                    if (indemnityDB != null) {
                        try {
                            dbUtils.insertIndemnity(indemnityDB);
                        } catch (SQLException | ClassNotFoundException e) {
                            log.error("Error when trying to insert the indemnity: {}", e);
                        }
                    }
                }
            }
        }

        return true;
    }

    /**
     * Fill indemnity.
     *
     * @param payment the payment
     * @return the indemnity DB
     */
    private IndemnityDB fillIndemnity(Pago payment) {
        IndemnityDB indemnityDB = null;

        // initialized to true so that if there is an error when executing the select,
        // the application does not try to insert the indemnity in the database.
        boolean isReapeted = true;

        try {
            isReapeted = dbUtils.getIndemnityByPagoId(payment.getIdPago());
        } catch (SQLException | ClassNotFoundException e) {
            log.error("Error when trying to know if the indemnity is repeted when run select in database: {}", e);
        }

        // If candidate hasn't iban or the indemnity have been added already, return
        // null
        if (!isReapeted) {
            if (null != dossierDB.getDossier().getCandidato().getIban()) {
                indemnityDB = new IndemnityDB();
                indemnityDB.setClaimId(dossierDB.getClaimId());
                indemnityDB
                        .setDamageSeq(dossierDB.getDamageSeq() == null ? -1 : Long.valueOf(dossierDB.getDamageSeq()));
                indemnityDB.setIndemSum(Double.parseDouble(payment.getImporteBruto()));
                indemnityDB.setPaymentCase("STANDARD");
                // The value will be updated with the record identifier when the evaluation
                // number field is updated.
                indemnityDB.setReportNo(-1);
                indemnityDB.setRequestNo(Integer.parseInt(dossierDB.getRequestNo()));
                indemnityDB.setAccountNo(dossierDB.getDossier().getCandidato().getIban());
                indemnityDB.setPhysicalOrLegalPerson((short) 1);
                indemnityDB.setNifCif(dossierDB.getDossier().getCandidato().getNumeroDocumento());
                indemnityDB.setBenefType("BENEFICIAR");
                indemnityDB.setCrmPaymentId(payment.getIdPago());
                // The value will be updated with the acceptance evaluation number when the
                // acceptance evaluation is executed.
                indemnityDB.setEvaluationNum(-1);
            } else {
                log.error(
                        "Error:  error when trying to insert the payment in the database, because the participant with name {} {} does not have IBAN",
                        dossierDB.getDossier().getCandidato().getNombre(),
                        dossierDB.getDossier().getCandidato().getApellidos());

                String emailMsg = String.format(
                        sp.getProperty(NNSiniestrosMayoresApiConstants.PAYMENT_PROCCESSED_NN_NOT_IBAN_PARTICIPANT),
                        dossierDB.getDossier().getCandidato().getNombre()
                                + dossierDB.getDossier().getCandidato().getApellidos());

                // Send emailOperator with error
                emailOperator.enviarMail(
                        new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT))
                                .append(StringUtils.SPACE).append(dossierDB.getDossier().getCodigoST()).toString(),
                        emailMsg);
                return null;
            }
        }

        return indemnityDB;
    }

    /**
     * Insert indemnity action.
     */
    public void insertIndemnityAction() {
        List<IndemnityDB> lsIndemnitiesDB = null;

        try {

            for (Integer reportNo : dbUtils.getReportNoFromIndemnityWhereEvaluationNumNull()) {
                dbUtils.updateIndemnitiesEvaluationNumAndReportNo(reportNo);
            }

            // We obtain the indemnities for which the status is null, this
            // means that we have not yet sent the indemnity to National Nederlanded
            lsIndemnitiesDB = dbUtils.getIndemnitiesToSend();
        } catch (SQLException | ClassNotFoundException e) {
            // The above code is logging an error message using the SLF4J logging framework
            // in Java. It is
            // logging an error message with a placeholder for the exception 'e'. The actual
            // exception message
            // will be inserted in place of the placeholder when the log message is printed.
            log.error("Error when trying to get all reservations with claimExpenseSeq null: {}", e);

        }

        if (CollectionUtils.isNotEmpty(lsIndemnitiesDB)) {
            for (IndemnityDB indemnity : lsIndemnitiesDB) {
                ContractPayReportsIndemnity contractPayReportsIndemnity = new ContractPayReportsIndemnity();
                contractPayReportsIndemnity.setClaimObjectSeq(indemnity.getDamageSeq());
                contractPayReportsIndemnity.setEvaluationNum(indemnity.getEvaluationNum());
                contractPayReportsIndemnity.setIndemSum(indemnity.getIndemSum());
                contractPayReportsIndemnity.setPaymentCase(indemnity.getPaymentCase());
                contractPayReportsIndemnity.setReportNo(indemnity.getReportNo());
                contractPayReportsIndemnity.setRequestNo(indemnity.getRequestNo());
                contractPayReportsIndemnity.setBenefAccountNo(indemnity.getAccountNo());
                contractPayReportsIndemnity
                        .setPhysicalOrLegalPerson(Integer.valueOf(indemnity.getPhysicalOrLegalPerson()));
                contractPayReportsIndemnity.setBenefNifCif(indemnity.getNifCif());
                contractPayReportsIndemnity.setBenefType(indemnity.getBenefType());

                sendInsertIndemnity(indemnity.getDamageSeq(), contractPayReportsIndemnity, indemnity.getId());
            }
        }
    }

    /**
     * Send insert indemnity.
     *
     * @param damageSeq                   the damage seq
     * @param contractPayReportsIndemnity the contract pay reports indemnity
     * @param id                          the id
     */
    private void sendInsertIndemnity(long damageSeq, ContractPayReportsIndemnity contractPayReportsIndemnity, int id) {
        DossierDB dossier = null;
        ApiResponseModel<AddIndemnityPayReportResponse> indemnityResponse = null;
        try {
            NNSeniorClaimsApi nnSeniorClaimsApi = new NNSeniorClaimsApi();
            dossier = dbUtils.getDossierByDamageSequence(damageSeq);

            /*
             * As we can't check as if the dossier object is null because we need a
             * mandatory instance we will check if damageseq which is a mandatory field is
             * different from null.
             * 
             * This error will occur if you insert some damage in indemnity table (database)
             * and then
             * change the damage in dossier table (database) without finishing sendt it to
             * Nationale Nederlanded, I don't think it will ever
             * happen but just in case.
             */
            if (ObjectUtils.allNotNull(dossier.getDamageSeq())) {
                // save in file the request
                new DossierActions().saveRequest(contractPayReportsIndemnity.toJson(),
                        dossier.getDossier().getCodigoST(),
                        sp.getProperty(NNSiniestrosMayoresApiConstants.INSERT_EXPENSE_INDEMNITY_FILE_NAME),
                        sp.getProperty(NNSiniestrosMayoresApiConstants.URL_BASE_NN_SENIOR_CLAIMS)
                                .concat(NNSiniestrosMayoresApiConstants.POLICIES_ENDPOINT)
                                .concat(NNSiniestrosMayoresApiConstants.BAR).concat(dossier.getDossier().getNumPoliza())
                                .concat(NNSiniestrosMayoresApiConstants.CLAIMS_ENDPOINT)
                                .concat(NNSiniestrosMayoresApiConstants.BAR).concat(dossier.getClaimId())
                                .concat(NNSiniestrosMayoresApiConstants.INDEMNITIES_ENDPOINT)
                                .concat(NNSiniestrosMayoresApiConstants.PAY_REPORTS_ENDPOINT));

                indemnityResponse = nnSeniorClaimsApi.insertIndemnity(dossier.getDossier().getNumPoliza(),
                        Long.valueOf(dossier.getClaimId()), contractPayReportsIndemnity);

                // save in file the response
                new DossierActions().saveResponse(NNSiniestrosMayoresApiConstants.HTTP_RESPONSE_CODE
                        .concat(String.valueOf(indemnityResponse.getStatusCode()))
                        .concat(NNSiniestrosMayoresApiConstants.BREAK_LINE)
                        .concat(NNSiniestrosMayoresApiConstants.HTTP_RESPONSE_BODY)
                        .concat(indemnityResponse.getBody().toJson()).concat(NNSiniestrosMayoresApiConstants.BREAK_LINE)
                        .concat(NNSiniestrosMayoresApiConstants.HTTP_RESPONSE_HEADERS)
                        .concat(indemnityResponse.getHeaders()), dossier.getDossier().getCodigoST(),
                        sp.getProperty(NNSiniestrosMayoresApiConstants.INSERT_EXPENSE_INDEMNITY_FILE_NAME));

                dbUtils.updatestatuasAndMessageIndemnityById(indemnityResponse.getBody().getStatus(),
                        indemnityResponse.getBody().getMessage(), id);

                log.info(NNSiniestrosMayoresApiConstants.LOG_MSG_INSERT_EXPENSE_INDEMNITY);

                // send mail
                emailOperator.enviarMail(
                        new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT))
                                .append(StringUtils.SPACE).append(dossier.getDossier().getCodigoST()).toString(),
                        new StringBuilder(
                                sp.getProperty(NNSiniestrosMayoresApiConstants.INSERT_EXPENSE_INDEMNITY_SUCCESS))
                                .toString());
            }
        } catch (AccessTokenException e) {
            log.error(NNSiniestrosMayoresApiConstants.ACCESS_TOKEN_ERROR, e);

            StringBuilder message = new StringBuilder(
                    sp.getProperty(NNSiniestrosMayoresApiConstants.INSERT_EXPENSE_INDEMNITY_FAILED))
                    .append(StringUtils.LF).append(sp.getProperty(NNSiniestrosMayoresApiConstants.TOKEN_NN_FAILED));

            // Send emailOperator with error
            emailOperator.enviarMail(
                    new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT)).append(StringUtils.SPACE)
                            .append(dossier != null ? dossier.getDossier().getCodigoST() : "N/A").toString(),
                    emailOperator.formatMensaje(message.toString().concat(StringUtils.LF)
                            .concat(sp.getProperty(NNSiniestrosMayoresApiConstants.CONTACT_IT)), null));

            // Send emailItSupport with error
            emailItSupport.enviarMail(
                    new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT)).append(StringUtils.SPACE)
                            .append(dossier != null ? dossier.getDossier().getCodigoST() : "N/A").toString(),
                    emailItSupport.formatMensaje(message.toString().concat(StringUtils.LF), e.toString()));

        } catch (ApiException e) {
            log.error(NNSiniestrosMayoresApiConstants.NATIONALE_NEDERLANDEN_API_ERROR, "expense_indeminityt",
                    dossier.getDossier().getCodigoST(), e);

            // save in file the response
            new DossierActions().saveResponse(e.toString(), dossier.getDossier().getCodigoST(),
                    sp.getProperty(NNSiniestrosMayoresApiConstants.INSERT_EXPENSE_INDEMNITY_FILE_NAME));

            if (e.getMessage().contains("java.net.SocketTimeoutException: timeout")) {
                StringBuilder message = new StringBuilder(
                        sp.getProperty(NNSiniestrosMayoresApiConstants.INSERT_EXPENSE_INDEMNITY_FAILED))
                        .append(StringUtils.LF)
                        .append(sp.getProperty(NNSiniestrosMayoresApiConstants.API_TIME_OUT_FAILED));

                // Send emailOperator with error
                emailOperator.enviarMail(
                        new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT))
                                .append(StringUtils.SPACE).append(dossier.getDossier().getCodigoST()).toString(),
                        emailOperator.formatMensaje(message.toString(), null));
            } else {
                StringBuilder message = new StringBuilder(
                        sp.getProperty(NNSiniestrosMayoresApiConstants.INSERT_EXPENSE_INDEMNITY_FAILED))
                        .append(StringUtils.LF).append(saveSpecificErrorAndReturnErrorMessage(id));

                // Send emailOperator with error
                emailOperator.enviarMail(
                        new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT))
                                .append(StringUtils.SPACE).append(dossier.getDossier().getCodigoST()).toString(),
                        emailOperator.formatMensaje(
                                message.toString().concat(sp.getProperty(NNSiniestrosMayoresApiConstants.CONTACT_IT)),
                                null));

                // traces for IT Support
                String request = StringUtils.LF.concat("endpoint: ")
                        .concat(sp.getProperty(NNSiniestrosMayoresApiConstants.URL_BASE_NN_SENIOR_CLAIMS))
                        .concat(NNSiniestrosMayoresApiConstants.POLICIES_ENDPOINT)
                        .concat(NNSiniestrosMayoresApiConstants.BAR).concat(dossier.getDossier().getNumPoliza())
                        .concat(NNSiniestrosMayoresApiConstants.CLAIMS_ENDPOINT)
                        .concat(NNSiniestrosMayoresApiConstants.BAR).concat(dossier.getClaimId())
                        .concat(NNSiniestrosMayoresApiConstants.INDEMNITIES_ENDPOINT).concat(StringUtils.LF)
                        .concat("body: ").concat(StringUtils.LF).concat(contractPayReportsIndemnity.toJson());

                // Send emailItSupport with error
                emailItSupport.enviarMail(
                        new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT))
                                .append(StringUtils.SPACE).append(dossier.getDossier().getCodigoST()).toString(),
                        emailItSupport.formatMensaje(message.toString().concat(StringUtils.LF), request, e.toString()));
            }
        } catch (SQLException | ClassNotFoundException e) {
            log.error(NNSiniestrosMayoresApiConstants.LOG_MSG_SQL_DOSSIER_TABLE_ERROR, e);

            StringBuilder message = new StringBuilder(
                    sp.getProperty(NNSiniestrosMayoresApiConstants.INSERT_EXPENSE_INDEMNITY_FAILED))
                    .append(StringUtils.LF)
                    .append(sp.getProperty(NNSiniestrosMayoresApiConstants.BD_CONNECTION_FAILED));

            // Send emailOperator with error
            emailOperator.enviarMail(
                    new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT)).append(StringUtils.SPACE)
                            .append(dossier != null ? dossier.getDossier().getCodigoST() : "N/A").toString(),
                    emailOperator.formatMensaje(message.toString().concat(StringUtils.LF)
                            .concat(sp.getProperty(NNSiniestrosMayoresApiConstants.CONTACT_IT)), null));

            // Send emailItSupport with error
            emailItSupport.enviarMail(
                    new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT)).append(StringUtils.SPACE)
                            .append(dossier != null ? dossier.getDossier().getCodigoST() : "N/A").toString(),
                    emailItSupport
                            .formatMensaje(message.toString().concat(StringUtils.LF),
                                    e.toString().concat(StringUtils.LF)
                                            .concat(NNSiniestrosMayoresApiConstants.API_RETURN_DATA))
                            .concat(StringUtils.LF).concat(indemnityResponse.getBody().toJson()));
        }
    }

    /**
     * Cancel indemnity not procesed by NN.
     */
    public void cancelIndemnityNotProcesedByNN() {
        List<IndemnityDB> lsIndemnitiesDB = null;
        String msg = null;
        try {
            lsIndemnitiesDB = dbUtils.getIndemnityToCancel();
        } catch (SQLException | ClassNotFoundException e) {
            log.error("Error when trying to get all canceled indemnities: {}", e);

            emailItSupport.enviarMail(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT_INDEMNITIES_NOT_PROCESED),
                    emailItSupport.formatMensaje(
                            sp.getProperty(NNSiniestrosMayoresApiConstants.INDEMNITY_NOT_PROCCESSED_NN_UNRECOVERED),
                            e.toString()));

            lsIndemnitiesDB = new ArrayList<>();
        }

        for (IndemnityDB indemnity : lsIndemnitiesDB) {
            try {
                dossierDB = dbUtils.getDossierByClaimId(indemnity.getClaimId());
                if (dossierDB.getDossier() != null) {

                    dbUtils.updatestatuasAndMessageIndemnityById(PaymentStateType.FAILED.name(), "not proccessed by NN",
                            indemnity.getId());

                    msg = sp.getProperty(NNSiniestrosMayoresApiConstants.INDEMNITY_NOT_PROCCESSED_NN_CANCELED);

                    msg = msg.replace("[idIndemnizacion]", indemnity.getClaimId())
                            .replace("[valorImporte]", String.valueOf(indemnity.getIndemSum()))
                            .replace("[numeroNif]", indemnity.getNifCif())
                            .replace("[idSiniestro]", dossierDB.getDossier().getListaSiniestros(0).getCodigoSt())
                            .replace("[idExpediente]", dossierDB.getDossier().getCodigoST());

                    // If there is no exception, mail is sent to the operator to advise that the
                    // indemnity has not been processed by National Nederlanded.
                    emailOperator.enviarMail(new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT))
                            .append(StringUtils.SPACE)
                            .append(dossierDB != null ? dossierDB.getDossier().getCodigoST() : "N/A").toString(), msg);
                } else {
                    log.error(
                            "The dossier associated with the indemnity with id {} and claim id {} could not be obtained from the database.",
                            indemnity.getId(), indemnity.getClaimId());

                    emailItSupport.enviarMail(
                            sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT_INDEMNITIES_NOT_PROCESED),
                            String.format(sp.getProperty(
                                    NNSiniestrosMayoresApiConstants.INDEMNITY_NOT_PROCCESSED_NN_DOSSIER_NOT_FOUND),
                                    indemnity.getClaimId()));
                }

            } catch (SQLException | ClassNotFoundException e) {
                log.error(
                        "Error when trying to get the dossier associated to the indemnity with id {} and claim id {}: {}",
                        indemnity.getId(), indemnity.getClaimId(), e);

                String emailMsg = String.format(
                        sp.getProperty(NNSiniestrosMayoresApiConstants.PAYMENT_NOT_PROCCESSED_NN_NOT_UPDATE),
                        indemnity.getClaimId(), dossierDB.getDossier().getCodigoST());

                emailItSupport.enviarMail(
                        new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT))
                                .append(StringUtils.SPACE)
                                .append(dossierDB != null ? dossierDB.getDossier().getCodigoST() : "N/A").toString(),
                        emailItSupport.formatMensaje(emailMsg, e.toString()));
            } catch (Exception e) {
                log.error("Error porcessing the dossier of payment with id={} and claim id={}: {}", indemnity.getId(),
                        indemnity.getClaimId(), e);

                String emailMsg = String.format(
                        sp.getProperty(NNSiniestrosMayoresApiConstants.PAYMENT_NOT_PROCCESSED_NN_UNKNOW_ERROR),
                        indemnity.getClaimId(), dossierDB.getDossier().getCodigoST());

                emailItSupport.enviarMail(
                        new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT))
                                .append(StringUtils.SPACE)
                                .append(dossierDB != null ? dossierDB.getDossier().getCodigoST() : "N/A").toString(),
                        emailItSupport.formatMensaje(emailMsg, e.toString()));
            }
        }
    }

    /**
     * Update crm acepted and canceled indemnities.
     */
    public void updateCrmAceptedAndCanceledIndemnities() {
        List<IndemnityDB> lsIndemnitiesDB = null;

        try {
            lsIndemnitiesDB = dbUtils.getIndemnitiesWhereStatusAcceptedOrCanceled();
        } catch (SQLException | ClassNotFoundException e) {
            log.error("Error when trying to get all accepted or canceled indemnity: {}", e);

            emailItSupport.enviarMail(
                    new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT)).append(StringUtils.SPACE)
                            .append(dossierDB != null ? dossierDB.getDossier().getCodigoST() : "N/A").toString(),
                    emailItSupport.formatMensaje(
                            sp.getProperty(NNSiniestrosMayoresApiConstants.INDEMNITY_NOT_PROCCESSED_NN_UNRECOVERED),
                            e.toString()));

            lsIndemnitiesDB = new ArrayList<>();
        }

        for (IndemnityDB indemnityDB : lsIndemnitiesDB) {
            try {
                dossierDB = dbUtils.getDossierByClaimId(indemnityDB.getClaimId());

                boolean paymentUpdated = false;

                // check that the indmnityDb payment id was equals to paymentDossier payment id.
				// And payment status equals null,because it means that this payment was never updated in crm.
                Pago indemnityCrm = Arrays.asList(dossierDB.getDossier().getListaSiniestros(0).getPagos()).stream()
                        .filter(paymentDossier -> paymentDossier.getEstadoPago() == null && indemnityDB.getCrmPaymentId().equals(paymentDossier.getIdPago()))
                        .findFirst().orElse(null);

				
				//if indemnityCrm is null mean that the choose indemnity in accepted or canceled status not, exist in choose dossier,
				//else the all indmnity is passed to update in crm instance of only the payment, becase frontal nedd all indmnity toupdate the indemnity
				if (Objects.nonNull(indemnityCrm)) {
					paymentUpdated = updateCrm(indemnityDB);
				}

						

                // if the indemnityDB accepted has been updated in Microsoft Dynamics crm, the
                // payment status
                // is updated to Completed accepted in the database.
                if (paymentUpdated && indemnityDB.getStatus().equals(PaymentStateType.ACCEPTED.getDescription())) {
                    dbUtils.updateIndemnity(PaymentStateType.COMPLETED_ACCEPTED.getDescription(), indemnityDB.getMessage(),
                            indemnityDB.getId());
                }

                // if the indemnityDB canceled has been updated in Microsoft Dynamics crm, the
                // payment status
                // is updated to Completed canceled in the database.
                if (paymentUpdated && indemnityDB.getStatus().equals(PaymentStateType.CANCELED.getDescription())) {
                    dbUtils.updateIndemnity(PaymentStateType.COMPLETED_CANCELED.getDescription(), indemnityDB.getMessage(),
                            indemnityDB.getId());
                }

            } catch (ClassNotFoundException | SQLException e) {
                log.error("Error when trying to get the dossier of indemnityDB with id={} and claim id={}: {}",
                        indemnityDB.getId(), indemnityDB.getClaimId(), e);

                String emailMsg = String.format(
                        sp.getProperty(NNSiniestrosMayoresApiConstants.INDEMNITY_NOT_PROCCESSED_NN_NOT_UPDATE),
                        indemnityDB.getClaimId(), dossierDB.getDossier().getCodigoST());

                emailItSupport.enviarMail(
                        new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT))
                                .append(StringUtils.SPACE)
                                .append(dossierDB != null ? dossierDB.getDossier().getCodigoST() : "N/A").toString(),
                        emailItSupport.formatMensaje(emailMsg, e.toString()));
            } catch (Exception e) {
                log.error("Error porcessing the dossier of indemnityDB with id={} and claim id={}: {}", indemnityDB.getId(),
                        indemnityDB.getClaimId(), e);

                String emailMsg = String.format(
                        sp.getProperty(NNSiniestrosMayoresApiConstants.INDEMNITY_NOT_PROCCESSED_NN_UNKNOW_ERROR),
                        indemnityDB.getClaimId(), dossierDB.getDossier().getCodigoST());

                emailItSupport.enviarMail(
                        new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT))
                                .append(StringUtils.SPACE)
                                .append(dossierDB != null ? dossierDB.getDossier().getCodigoST() : "N/A").toString(),
                        emailItSupport.formatMensaje(emailMsg, e.toString()));
            }
        }
    }

    /**
     * Update crm.
     *
     * @param indemnity        the indemnity
     * @param indemnityDossier the indemnity dossier
     * @return true, if successful
     */
    private boolean updateCrm(IndemnityDB indemnity) {
        boolean result = false;
        try {

			FrontalApi f = new FrontalApi(sp.getProperty("pass"), sp.getProperty("domain"), sp.getProperty("Ou"),
					sp.getProperty("user_crm"));
			result = f.updateCrmPayments(dossierDB.getDossier(), indemnity);

			if (result) {
				String msg = sp
						.getProperty(NNSiniestrosMayoresApiConstants.INDEMNITY_PROCCESSED_NN_ACCEPTED_OR_CANCELED);

				msg = msg.replace("[idIndemnizacion]", indemnity.getClaimId())
						.replace("[valorImporte]", String.valueOf(indemnity.getIndemSum()))
						.replace("[numeroNif]", indemnity.getNifCif())
						.replace("[idSiniestro]", dossierDB.getDossier().getListaSiniestros(0).getCodigoSt())
						.replace("[idExpediente]", dossierDB.getDossier().getCodigoST())
						.replace("[aceptado/rechazado]",
								indemnity.getStatus().equals(PaymentStateType.ACCEPTED.getDescription())
										? "aceptado"
										: "rechazado");

				emailOperator.enviarMail(
						sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT_INDEMNITIES_UPDATE_CRM),
						msg);
			}
        } catch (RemoteException | ServiceException e) {
            log.error("Error when trying to update the payment of indemnity with id {} in Microsoft Dynamic: {}",
                    indemnity.getId(), e);
        } catch (IOException e) {
            log.error("Error when trying to update the payment of indemnity with id {} in Microsoft Dynamic: {}",
                    indemnity.getId(), e);
        }
        return result;
    }

    /**
     * Save specific error and return error message.
     *
     * @param id the id
     * @return the string
     * @throws SQLException
     * @throws ClassNotFoundException
     */
    private String saveSpecificErrorAndReturnErrorMessage(int id) {
        String emailMessage = null;
        String bdMessage = null;

        // Decommenting, if necessary to handle some errors, now this code is not used

        // if (e.getMessage().contains("It is not possible to register the same expense
        // twice on an object")) {
        // emailMessage =
        // sp.getProperty(NNSiniestrosMayoresApiConstants.EXPENSE_TWICE_ONE_OBJECT);
        // bdMessage = "It is not possible to register the same expense twice on an
        // object";
        //
        // } else if (e.getMessage().contains("It is not possible to do expense due
        // current claim state")) {
        // emailMessage =
        // sp.getProperty(NNSiniestrosMayoresApiConstants.EXPENSE_CURRENT_CLAIM_STATE);
        // bdMessage = "It is not possible to do expense due current claim state";
        // } else {
        // emailMessage =
        // sp.getProperty(NNSiniestrosMayoresApiConstants.UNKNOW_APPLICATION_ERROR);
        // bdMessage = "Unknow error";
        // }

        emailMessage = sp.getProperty(NNSiniestrosMayoresApiConstants.APINN_ERROR);
        bdMessage = "An error has occurred";

        try {
            // We update status to FAILED of the indemnity table to avoid resending the
            // indemnity.
            dbUtils.updatestatuasAndMessageIndemnityById("FAILED", bdMessage, id);
        } catch (SQLException | ClassNotFoundException e1) {
            log.error("Error while to try an execute  update operation in reserve table: ", e1);

            emailItSupport.enviarMail(
                    new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT))
                            .append(StringUtils.SPACE)
                            .append(dossierDB != null ? dossierDB.getDossier().getCodigoST() : "N/A").toString(),
                    emailItSupport.formatMensaje("Error while to try an execute  update operation in reserve table: ",
                            e1.toString()));
        }

        return emailMessage;
    }

}
