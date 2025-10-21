package com.velogica.batch.nnsiniestrosmayoresapi.businesslogic;

import java.io.IOException;
import java.rmi.RemoteException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

import javax.xml.rpc.ServiceException;

import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;

import com.scortelemed.servicios.Pago;
import com.scortelemed.servicios.Provision;
import com.scortelemed.servicios.TipoPago;
import com.scortelemed.servicios.TipoPerceptor;
import com.scortelemed.servicios.TipoProvision;
import com.scortelemed.servicios.TipoReserva;
import com.scortelemed.servicios.TipoSubPago;
import com.velogica.batch.nnsiniestrosmayoresapi.config.SingletonProperties;
import com.velogica.batch.nnsiniestrosmayoresapi.constants.NNSiniestrosMayoresApiConstants;
import com.velogica.batch.nnsiniestrosmayoresapi.enums.PaymentStateType;
import com.velogica.batch.nnsiniestrosmayoresapi.exceptions.AccessTokenException;
import com.velogica.batch.nnsiniestrosmayoresapi.models.ApiResponseModel;
import com.velogica.batch.nnsiniestrosmayoresapi.models.DossierDB;
import com.velogica.batch.nnsiniestrosmayoresapi.models.PaymentDB;
import com.velogica.batch.nnsiniestrosmayoresapi.models.ReserveDB;
import com.velogica.batch.nnsiniestrosmayoresapi.thirdpartyservices.FrontalApi;
import com.velogica.batch.nnsiniestrosmayoresapi.thirdpartyservices.NNSeniorClaimsApi;
import com.velogica.batch.nnsiniestrosmayoresapi.utils.DataBaseUtils;
import com.velogica.client.nn_senior_claims.ApiException;
import com.velogica.client.nn_senior_claims.model.AddExpensePayReportResponse;
import com.velogica.client.nn_senior_claims.model.ContractExpensePayReport;
import com.velogica.client.nn_senior_claims.model.ContractExpenses;
import com.velogica.client.nn_senior_claims.model.DatosExp;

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

public class ExpenseProcess {
    // ===============================//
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
     * has provisions that are not in the db dossier, insert the reservation data of
     * the new provisions into the database.
     *
     * @return true, if successful
     */
    public boolean insertReservationsInBD() {
        boolean isOld = false;

        // First we create a new array with the new crm provisions
        // We iterate the crm array and compare its elements with the database array and
        // if there are elements in the crm array that are not in the database array we
        // add to newProvisions list.

        // crm dossier = dossierDB.getDossier()
        // db dossier = dossierDB.getDossierBeforeUpdate()
        for (Provision crmProvision : dossierDB.getDossier().getListaSiniestros()[0].getProvisiones()) {
            isOld = false;

            // To verify that the provision had not yet been processed
            if (dossierDB.getDossierBeforeUpdate().getListaSiniestros()[0].getProvisiones() != null) {
                for (Provision dbProvision : dossierDB.getDossierBeforeUpdate().getListaSiniestros()[0]
                        .getProvisiones()) {
                    if (crmProvision.getIdProvision().equals(dbProvision.getIdProvision())) {
                        try {
                            isOld = dbUtils.selectReserveByProvisionId(dbProvision.getIdProvision());
                        } catch (Exception e) {
                            isOld = false;
                        }
                    }
                }
            }
            if (!isOld) {
                ReserveDB reserveDB = null;

                // Then we check the type of expense:
                if (crmProvision.getTipoProvision().getValue().equals(TipoProvision._RESERVA_COLABORADOR)
                        && (crmProvision.getTipoReserva().getValue().equals(TipoReserva._MEDICO)
                                || crmProvision.getTipoReserva().getValue().equals(TipoReserva._ABOGADO))) {
                    reserveDB = fillNewcoReserve(crmProvision);

                }
                if (reserveDB != null) {
                    try {
                        dbUtils.insertReserve(reserveDB);

                        // we insert in the payment table the data associated with the reserves
                        // dbUtils.insertPayment(paymentDB);
                    } catch (SQLException | ClassNotFoundException e) {
                        log.error("Error when trying to insert the reservation: {}", e);
                    }
                }
            }
        }

        return true;
    }

    /**
     * Insert expense reserve action.
     *
     * @return true, if successful
     */
    public void insertExpenseReserveAction() {
        List<ReserveDB> lsReservesDB = new ArrayList<>();

        try {
            dbUtils.updateReserveDamageSeq();
            // We obtain the reservations for which the claimExpenseSeq is null (-1), this
            // means that we have not yet sent the reservation to National Nederlanded or
            // that the reservation submission has failed.
            lsReservesDB = dbUtils.getReservesClaimExpenseSeqEqualsNull();
        } catch (SQLException | ClassNotFoundException e) {
            log.error("Error when trying to get all reservations with claimExpenseSeq null: {}", e);
        }

        for (ReserveDB reserve : lsReservesDB) {
            ContractExpenses insertContractRequest = new ContractExpenses();
            insertContractRequest.setClaimObjSeq(reserve.getDamageSeq());
            insertContractRequest.setRequestNo(reserve.getRequestNo());
            insertContractRequest.setExpenseId(reserve.getExpenseId());
            insertContractRequest.setExpenseSum(reserve.getExpenseSum());
            insertContractRequest.setPayTo(reserve.getPayTo());
            insertContractRequest.setVat(reserve.getVat());
            sendInsertExpenseReserve(insertContractRequest, reserve.getId());
        }
    }

    /**
     * Fill newco reserve.
     *
     * @param provision the provision
     * @return the reserve DB
     */
    private ReserveDB fillNewcoReserve(Provision provision) {
        ReserveDB reserveDB = null;
        if (Double.valueOf(provision.getImporte()) > 0.0) {
            reserveDB = new ReserveDB();
            reserveDB.setClaimId(dossierDB.getClaimId());
            reserveDB.setDamageSeq(dossierDB.getDamageSeq() == null ? -1 : Long.valueOf(dossierDB.getDamageSeq()));
            reserveDB.setPayTo(Long.valueOf(sp.getProperty("payTo")));
            reserveDB.setRequestNo(Integer.valueOf(dossierDB.getRequestNo()));
            reserveDB.setExpenseId(provision.getTipoReserva().getValue().equals(TipoReserva._MEDICO)
                    ? Integer.valueOf(sp.getProperty("expenseIdMedico"))
                    : Integer.valueOf(sp.getProperty("expenseIdAbogado")));
            reserveDB.setExpenseSum(Double.valueOf(provision.getImporte()));
            reserveDB.setVat(Double.valueOf(provision.getImporte()) * (Double.valueOf(sp.getProperty("vat")) / 100));
            reserveDB.setClaimExpenseSeq(-1);
            reserveDB.setCrmReserveId(provision.getIdProvision());
        }
        return reserveDB;
    }

    /**
     * Send insert payment.
     *
     * @param insertContractRequest the insert contract request
     * @param id                    the id
     * @return true, if successful
     */
    private void sendInsertExpenseReserve(ContractExpenses insertContractRequest, int id) {
        DossierDB dossier = null;
        ApiResponseModel<DatosExp> expenseResponse = null;
        try {
            NNSeniorClaimsApi nnSeniorClaimsApi = new NNSeniorClaimsApi();
            dossier = dbUtils.getDossierByDamageSequence(insertContractRequest.getClaimObjSeq());

            /*
             * As we can't check as if the dossier object is null because we need a
             * mandatory instance we will check if damageseq which is a mandatory field is
             * different from null.
             * 
             * This error will occur if you insert some damage in reserve table (database)
             * and then
             * change the damage in dossier table (database) without finishing sendt it to
             * Nationale Nederlanded, I don't think it will ever
             * happen but just in case.
             */
            if (ObjectUtils.allNotNull(dossier.getDamageSeq())) {
                // save in file the request
                new DossierActions().saveRequest(insertContractRequest.toJson(), dossier.getDossier().getCodigoST(),
                        sp.getProperty(NNSiniestrosMayoresApiConstants.INSERT_EXPENSE_RESERVE_FILE_NAME),
                        sp.getProperty(NNSiniestrosMayoresApiConstants.URL_BASE_NN_SENIOR_CLAIMS)
                                .concat(NNSiniestrosMayoresApiConstants.POLICIES_ENDPOINT)
                                .concat(NNSiniestrosMayoresApiConstants.BAR).concat(dossier.getDossier().getNumPoliza())
                                .concat(NNSiniestrosMayoresApiConstants.CLAIMS_ENDPOINT)
                                .concat(NNSiniestrosMayoresApiConstants.BAR).concat(dossier.getClaimId())
                                .concat(NNSiniestrosMayoresApiConstants.EXPENSES_ENDPOINT));

                expenseResponse = nnSeniorClaimsApi.insertExpenseReserve(dossier.getDossier().getNumPoliza(),
                        Long.valueOf(dossier.getClaimId()), insertContractRequest);

                // save in file the response
                new DossierActions().saveResponse(NNSiniestrosMayoresApiConstants.HTTP_RESPONSE_CODE
                        .concat(String.valueOf(expenseResponse.getStatusCode()))
                        .concat(NNSiniestrosMayoresApiConstants.BREAK_LINE)
                        .concat(NNSiniestrosMayoresApiConstants.HTTP_RESPONSE_BODY)
                        .concat(expenseResponse.getBody().toJson()).concat(NNSiniestrosMayoresApiConstants.BREAK_LINE)
                        .concat(NNSiniestrosMayoresApiConstants.HTTP_RESPONSE_HEADERS)
                        .concat(expenseResponse.getHeaders()), dossier.getDossier().getCodigoST(),
                        sp.getProperty(NNSiniestrosMayoresApiConstants.INSERT_EXPENSE_RESERVE_FILE_NAME));

                dbUtils.updateReserve(expenseResponse.getBody().getClaimExpenseSeq(), id);

                log.info(NNSiniestrosMayoresApiConstants.LOG_MSG_INSERT_EXPENSE_RESERVE);

                // send mail
                emailOperator.enviarMail(
                        new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT))
                                .append(StringUtils.SPACE).append(dossier.getDossier().getCodigoST()).toString(),
                        new StringBuilder(
                                sp.getProperty(NNSiniestrosMayoresApiConstants.INSERT_EXPENSE_RESERVE_SUCCESS))
                                .toString());
            } else {
                // TODO ¿Si pasa por aqui borrar la reserva ya que si pasa no se puede enviar?
                // El primer if ya estaba sreria añadir solo el else

            }
        } catch (AccessTokenException e) {
            log.error(NNSiniestrosMayoresApiConstants.ACCESS_TOKEN_ERROR, e);

            StringBuilder message = new StringBuilder(
                    sp.getProperty(NNSiniestrosMayoresApiConstants.INSERT_EXPENSE_RESERVE_FAILED))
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
            log.error(NNSiniestrosMayoresApiConstants.NATIONALE_NEDERLANDEN_API_ERROR, "expense_reserve",
                    dossier.getDossier().getCodigoST(), e);

            // save in file the response
            new DossierActions().saveResponse(e.toString(), dossier.getDossier().getCodigoST(),
                    sp.getProperty(NNSiniestrosMayoresApiConstants.INSERT_EXPENSE_RESERVE_FILE_NAME));

            if (e.getMessage().contains("java.net.SocketTimeoutException: timeout")) {
                StringBuilder message = new StringBuilder(
                        sp.getProperty(NNSiniestrosMayoresApiConstants.INSERT_EXPENSE_RESERVE_FAILED))
                        .append(StringUtils.LF)
                        .append(sp.getProperty(NNSiniestrosMayoresApiConstants.API_TIME_OUT_FAILED));

                // Send emailOperator with error
                emailOperator.enviarMail(
                        new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT))
                                .append(StringUtils.SPACE).append(dossier.getDossier().getCodigoST()).toString(),
                        emailOperator.formatMensaje(message.toString(), null));
            } else {
                StringBuilder message = new StringBuilder(
                        sp.getProperty(NNSiniestrosMayoresApiConstants.INSERT_EXPENSE_RESERVE_FAILED))
                        .append(StringUtils.LF).append(saveSpecificErrorAndReturnErrorMessage(id, e, "reserve"));

                // Send emailOperator with error
                emailOperator.enviarMail(
                        new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT))
                                .append(StringUtils.SPACE).append(dossier.getDossier().getCodigoST()).toString(),
                        emailOperator.formatMensaje(message.toString().concat(StringUtils.LF)
                                .concat(sp.getProperty(NNSiniestrosMayoresApiConstants.CONTACT_IT)), null));

                // traces for IT Support
                String request = StringUtils.LF.concat("endpoint: ")
                        .concat(sp.getProperty(NNSiniestrosMayoresApiConstants.URL_BASE_NN_SENIOR_CLAIMS))
                        .concat(NNSiniestrosMayoresApiConstants.POLICIES_ENDPOINT)
                        .concat(NNSiniestrosMayoresApiConstants.BAR).concat(dossier.getDossier().getNumPoliza())
                        .concat(NNSiniestrosMayoresApiConstants.CLAIMS_ENDPOINT)
                        .concat(NNSiniestrosMayoresApiConstants.BAR).concat(dossier.getClaimId())
                        .concat(NNSiniestrosMayoresApiConstants.EXPENSES_ENDPOINT).concat(StringUtils.LF)
                        .concat("body: ").concat(StringUtils.LF).concat(insertContractRequest.toJson());

                // Send emailItSupport with error
                emailItSupport.enviarMail(
                        new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT))
                                .append(StringUtils.SPACE).append(dossier.getDossier().getCodigoST()).toString(),
                        emailItSupport.formatMensaje(message.toString().concat(StringUtils.LF), request, e.toString()));
            }
        } catch (SQLException | ClassNotFoundException e) {
            log.error(NNSiniestrosMayoresApiConstants.LOG_MSG_SQL_DOSSIER_TABLE_ERROR, e);

            StringBuilder message = new StringBuilder(
                    sp.getProperty(NNSiniestrosMayoresApiConstants.INSERT_EXPENSE_RESERVE_FAILED))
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
                            .concat(StringUtils.LF).concat(expenseResponse.getBody().toJson()));
        }
    }

    /**
     * Insert payments in BD.
     *
     * @return true, if successful
     */
    public boolean insertPaymentsInBD() {
        boolean isOld = false;

        // First we create a new array with the new crm provisions
        // We iterate the crm array and compare its elements with the database array and
        // if there are elements in the crm array that are not in the database array we
        // add to newProvisions list.

        // crm dossier = dossierDB.getDossier()
        // db dossier = dossierDB.getDossierBeforeUpdate()
        for (Pago crmPayment : dossierDB.getDossier().getListaSiniestros()[0].getPagos()) {
            isOld = false;

            if (dossierDB.getDossierBeforeUpdate().getListaSiniestros()[0].getPagos() != null) {
                // To verify that the provision had not yet been processed
                for (Pago dbPago : dossierDB.getDossierBeforeUpdate().getListaSiniestros()[0].getPagos()) {
                    if (crmPayment.getIdPago().equals(dbPago.getIdPago())) {
                        try {
                            isOld = dbUtils.selectPaymnentByPaymentsId(dbPago.getIdPago());
                        } catch (Exception e) {
                            isOld = false;
                        }
                    }
                }
            }

            if (!isOld) {
                PaymentDB paymentDB = null;

                // Then we check the type of expense:
                if (crmPayment.getTipoPago().getValue().equals(TipoPago._FINAL)
                        && crmPayment.getTipoPerceptor().getValue().equals(TipoPerceptor._COLABORADOR)
                        && (crmPayment.getTipoSubPago().getValue().equals(TipoSubPago._MEDICO)
                                || crmPayment.getTipoSubPago().getValue().equals(TipoSubPago._ABOGADO))) {
                    String reserveAssociated = getReserveAssociated(crmPayment);
                    if (reserveAssociated != null) {
                        paymentDB = fillNewcoPayment(crmPayment, reserveAssociated);
                    }
                }
                if (paymentDB != null) {
                    try {
                        dbUtils.insertPayment(paymentDB);
                    } catch (SQLException | ClassNotFoundException e) {
                        log.error("Error when trying to insert the reservation: {}", e);
                    }
                }
            }
        }
        return true;
    }

    /**
     * Insert expense payment action.
     */
    public void insertExpensePaymentAction() {
        List<PaymentDB> lsPaymentsDB = null;

        try {
            dbUtils.updatePaymensExpenseSeq();
            // We obtain the reservations for which the claimExpenseSeq is null (-1), this
            // means that we have not yet sent the reservation to National Nederlanded or
            // that the reservation submission has failed.
            lsPaymentsDB = dbUtils.getPaymentsToSend();
        } catch (SQLException | ClassNotFoundException e) {
            log.error("Error when trying to get all reservations with claimExpenseSeq null: {}", e);
        }

        for (PaymentDB payment : lsPaymentsDB) {
            ContractExpensePayReport contractExpensePayReport = new ContractExpensePayReport();
            contractExpensePayReport.setClaimExpenseSeq(Long.valueOf(payment.getClaimExpenseSeq()));
            contractExpensePayReport.setExpenseSum(payment.getExpenseSum() + payment.getVat());
            // the ID of the payment report (unique value)
            contractExpensePayReport.setReportNo(payment.getReportNo());
            contractExpensePayReport.setRequestNo(payment.getRequestNo());
            contractExpensePayReport.setBenefAccountNo(payment.getAccountNo().replace("-", ""));
            contractExpensePayReport.setPhysicalOrLegalPerson(Integer.valueOf(payment.getPhysicalOrLegalPerson()));
            contractExpensePayReport.setBenefNifCif(payment.getNifCif());
            contractExpensePayReport.setBenefType(payment.getBenefType());
            // contractExpensePayReport.setVat(BigDecimal.valueOf(payment.getVat()));

            sendInsertExpensePayment(payment.getDamageSeq(), contractExpensePayReport, payment.getId());
        }
    }

    /**
     * Gets the reserve associated.
     *
     * @param crmPayment the crm payment
     * @return the reserve associated
     */
    private String getReserveAssociated(Pago crmPayment) {
        String valret = null;
        String tipoPerceptor = crmPayment.getTipoPerceptor().getValue();
        String tipoSubPago = crmPayment.getTipoSubPago().getValue();
        String importe = crmPayment.getImporteBruto();

        if (dossierDB.getDossier().getListaSiniestros() != null
                && dossierDB.getDossier().getListaSiniestros()[0].getProvisiones() != null) {
            for (Provision dbProvision : dossierDB.getDossier().getListaSiniestros()[0].getProvisiones()) {
                if (dbProvision.getTipoProvision().getValue().equals("RESERVA_" + tipoPerceptor)
                        && dbProvision.getTipoReserva().getValue().equals(tipoSubPago)
                        && dbProvision.getImporte().equals(importe)) {
                    valret = dbProvision.getIdProvision();
                }
            }
        } else {
            log.error("Check carefully because this error should not happen");
        }
        return valret;
    }

    /**
     * Fill newco payment.
     *
     * @param payment   the payment
     * @param reserveId the reserve id
     * @return the payment DB
     */
    private PaymentDB fillNewcoPayment(Pago payment, String reserveId) {
        /*
         * How for the dossier rejection operation.
         * When the fee payment is inserted, the data obtained from the file table does
         * not have damageSeq,
         * when the dummy object is inserted.
         * So the damageSeq will be obtained from the database instead of the attribute
         * object called dossierDb.
         */
        try {
            dossierDB = dbUtils.getDossierByClaimId(dossierDB.getClaimId());
        } catch (ClassNotFoundException | SQLException e) {
            // this block will never be executed
        }

        PaymentDB paymentDB = new PaymentDB();
        paymentDB.setClaimId(dossierDB.getClaimId());
        paymentDB.setDamageSeq(Long.valueOf(dossierDB.getDamageSeq()));
        paymentDB.setClaimExpenseSeq(-1);
        paymentDB.setExpenseSum(Double.valueOf(payment.getImporteBruto()));
        paymentDB.setRequestNo(Integer.valueOf(dossierDB.getRequestNo()));
        // The value will be updated with the record identifier when the claimExpenseSeq
        // field is updated.
        paymentDB.setReportNo(-1);
        paymentDB.setAccountNo(payment.getProveedor().getNumeroCuenta());
        paymentDB.setPhysicalOrLegalPerson(Short.valueOf(sp.getProperty("physicalOrLegalPerson")));
        paymentDB.setNifCif(payment.getProveedor().getNif());
        paymentDB.setBenefType(sp.getProperty("role"));
        paymentDB.setVat(Double.valueOf(payment.getImporteBruto()) * (Double.valueOf(sp.getProperty("vat")) / 100));
        paymentDB.setCrmPaymentId(payment.getIdPago());
        paymentDB.setCrmReserveId(reserveId);

        return paymentDB;
    }

    /**
     * Send insert expense payment.
     *
     * @param damageSeq                the damage seq
     * @param contractExpensePayReport the contract expense pay report
     * @param id                       the id
     */
    private void sendInsertExpensePayment(long damageSeq, ContractExpensePayReport contractExpensePayReport, int id) {
        DossierDB dossier = null;
        ApiResponseModel<AddExpensePayReportResponse> expenseResponse = null;
        try {
            NNSeniorClaimsApi nnSeniorClaimsApi = new NNSeniorClaimsApi();
            dossier = dbUtils.getDossierByDamageSequence(damageSeq);

            /*
             * As we can't check as if the dossier object is null because we need a
             * mandatory instance we will check if damageseq which is a mandatory field is
             * different from null.
             * 
             * This error will occur if you insert some damage in payment table (database)
             * and then
             * change the damage in dossier table (database) without finishing sendt it to
             * Nationale Nederlanded, I don't think it will ever
             * happen but just in case.
             */
            if (ObjectUtils.allNotNull(dossier.getDamageSeq())) {
                // save in file the request
                new DossierActions().saveRequest(contractExpensePayReport.toJson(), dossier.getDossier().getCodigoST(),
                        sp.getProperty(NNSiniestrosMayoresApiConstants.INSERT_EXPENSE_PAYMENT_FILE_NAME),
                        sp.getProperty(NNSiniestrosMayoresApiConstants.URL_BASE_NN_SENIOR_CLAIMS)
                                .concat(NNSiniestrosMayoresApiConstants.POLICIES_ENDPOINT)
                                .concat(NNSiniestrosMayoresApiConstants.BAR).concat(dossier.getDossier().getNumPoliza())
                                .concat(NNSiniestrosMayoresApiConstants.CLAIMS_ENDPOINT)
                                .concat(NNSiniestrosMayoresApiConstants.BAR).concat(dossier.getClaimId())
                                .concat(NNSiniestrosMayoresApiConstants.EXPENSES_ENDPOINT)
                                .concat(NNSiniestrosMayoresApiConstants.PAY_REPORTS_ENDPOINT));

                expenseResponse = nnSeniorClaimsApi.insertExpensePayReports(dossier.getDossier().getNumPoliza(),
                        Long.valueOf(dossier.getClaimId()), contractExpensePayReport);

                // save in file the response
                new DossierActions().saveResponse(NNSiniestrosMayoresApiConstants.HTTP_RESPONSE_CODE
                        .concat(String.valueOf(expenseResponse.getStatusCode()))
                        .concat(NNSiniestrosMayoresApiConstants.BREAK_LINE)
                        .concat(NNSiniestrosMayoresApiConstants.HTTP_RESPONSE_BODY)
                        // .concat(NNSiniestrosMayoresApiConstants.BREAK_LINE)
                        .concat(expenseResponse.getBody().toJson()).concat(NNSiniestrosMayoresApiConstants.BREAK_LINE)
                        .concat(NNSiniestrosMayoresApiConstants.HTTP_RESPONSE_HEADERS)
                        .concat(expenseResponse.getHeaders()), dossier.getDossier().getCodigoST(),
                        sp.getProperty(NNSiniestrosMayoresApiConstants.INSERT_EXPENSE_PAYMENT_FILE_NAME));

                dbUtils.updatePayment(expenseResponse.getBody().getStatus(), expenseResponse.getBody().getMessage(),
                        id);

                log.info(NNSiniestrosMayoresApiConstants.LOG_MSG_INSERT_EXPENSE_PAYMENT);

                // send mail
                emailOperator.enviarMail(
                        new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT))
                                .append(StringUtils.SPACE).append(dossier.getDossier().getCodigoST()).toString(),
                        new StringBuilder(
                                sp.getProperty(NNSiniestrosMayoresApiConstants.INSERT_EXPENSE_PAYMENT_SUCCESS))
                                .toString());
            }
        } catch (AccessTokenException e) {
            log.error(NNSiniestrosMayoresApiConstants.ACCESS_TOKEN_ERROR, e);

            StringBuilder message = new StringBuilder(
                    sp.getProperty(NNSiniestrosMayoresApiConstants.INSERT_EXPENSE_PAYMENT_FAILED))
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
            log.error(NNSiniestrosMayoresApiConstants.NATIONALE_NEDERLANDEN_API_ERROR, "expense_payment",
                    dossier.getDossier().getCodigoST(), e);

            // save in file the response
            new DossierActions().saveResponse(e.toString(), dossier.getDossier().getCodigoST(),
                    sp.getProperty(NNSiniestrosMayoresApiConstants.INSERT_EXPENSE_PAYMENT_FILE_NAME));

            if (e.getMessage().contains("java.net.SocketTimeoutException: timeout")) {
                StringBuilder message = new StringBuilder(
                        sp.getProperty(NNSiniestrosMayoresApiConstants.INSERT_EXPENSE_PAYMENT_FAILED))
                        .append(StringUtils.LF)
                        .append(sp.getProperty(NNSiniestrosMayoresApiConstants.API_TIME_OUT_FAILED));

                // Send emailOperator with error
                emailOperator.enviarMail(
                        new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT))
                                .append(StringUtils.SPACE).append(dossier.getDossier().getCodigoST()).toString(),
                        emailOperator.formatMensaje(message.toString(), null));
            } else {
                StringBuilder message = new StringBuilder(
                        sp.getProperty(NNSiniestrosMayoresApiConstants.INSERT_EXPENSE_PAYMENT_FAILED))
                        .append(StringUtils.LF).append(saveSpecificErrorAndReturnErrorMessage(id, e, "payment"));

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
                        .concat(NNSiniestrosMayoresApiConstants.EXPENSES_ENDPOINT).concat(StringUtils.LF)
                        .concat("body: ").concat(StringUtils.LF).concat(contractExpensePayReport.toJson());

                // Send emailItSupport with error
                emailItSupport.enviarMail(
                        new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT))
                                .append(StringUtils.SPACE).append(dossier.getDossier().getCodigoST()).toString(),
                        emailItSupport.formatMensaje(message.toString().concat(StringUtils.LF), request, e.toString()));
            }
        } catch (SQLException | ClassNotFoundException e) {
            log.error(NNSiniestrosMayoresApiConstants.LOG_MSG_SQL_DOSSIER_TABLE_ERROR, e);

            StringBuilder message = new StringBuilder(
                    sp.getProperty(NNSiniestrosMayoresApiConstants.INSERT_EXPENSE_PAYMENT_FAILED))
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
                            .concat(StringUtils.LF).concat(expenseResponse.getBody().toJson()));
        }
    }

    /**
     * Cancel payments not procesed by NN.
     */
    public void cancelPaymentsNotProcesedByNN() {
        List<PaymentDB> lsPaymentsDB = null;
        String msg = null;

        try {
            lsPaymentsDB = dbUtils.getPaymentsToCancel();
        } catch (SQLException | ClassNotFoundException e) {
            log.error("Error when trying to get all canceled payments: {}", e);

            emailItSupport.enviarMail(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT_PAYMENTS_NOT_PROCESED),
                    emailItSupport.formatMensaje(
                            sp.getProperty(NNSiniestrosMayoresApiConstants.PAYMENT_NOT_PROCCESSED_NN_UNRECOVERED),
                            e.toString()));

            lsPaymentsDB = new ArrayList<>();
        }

        for (PaymentDB payment : lsPaymentsDB) {
            try {
                dossierDB = dbUtils.getDossierByClaimId(payment.getClaimId());

                if (dossierDB.getDossier() != null) {

                    dbUtils.updatePayment(PaymentStateType.FAILED.name(), "not proccessed by NN", payment.getId());

                    msg = sp.getProperty(NNSiniestrosMayoresApiConstants.PAYMENT_NOT_PROCCESSED_NN_CANCELED);
                    msg = msg.replace("[idPago]", payment.getClaimId())
                            .replace("[valorImporte]", String.valueOf(payment.getExpenseSum() + payment.getVat()))
                            .replace("[numeroNif]", payment.getNifCif())
                            .replace("[idSiniestro]", dossierDB.getDossier().getListaSiniestros(0).getCodigoSt())
                            .replace("[idExpediente]", dossierDB.getDossier().getCodigoST());

                    // If there is no exception, mail is sent to the operator to advise that the
                    // payment has not been processed by National Nederlanded.
                    emailOperator.enviarMail(new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT))
                            .append(StringUtils.SPACE)
                            .append(dossierDB != null ? dossierDB.getDossier().getCodigoST() : "N/A").toString(), msg);

                } else {
                    log.error(
                            "The dossier associated with the payment with id {} and claim id {} could not be obtained from the database.",
                            payment.getId(), payment.getClaimId());

                    emailItSupport.enviarMail(
                            sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT_PAYMENTS_NOT_PROCESED),
                            String.format(sp.getProperty(
                                    NNSiniestrosMayoresApiConstants.PAYMENT_NOT_PROCCESSED_NN_DOSSIER_NOT_FOUND),
                                    payment.getClaimId()));
                }

            } catch (SQLException | ClassNotFoundException e) {
                log.error(
                        "Error trying to update cancelled payment with claim id {} and claim id {}, in the database: {}",
                        payment.getId(), payment.getClaimId(), e);

                String emailMsg = String.format(
                        sp.getProperty(NNSiniestrosMayoresApiConstants.PAYMENT_NOT_PROCCESSED_NN_NOT_UPDATE),
                        payment.getClaimId(), dossierDB.getDossier().getCodigoST());

                emailItSupport.enviarMail(
                        new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT))
                                .append(StringUtils.SPACE)
                                .append(dossierDB != null ? dossierDB.getDossier().getCodigoST() : "N/A").toString(),
                        emailItSupport.formatMensaje(emailMsg, e.toString()));

            } catch (Exception e) {
                log.error(
                        "Error when trying to get the dossier associated to the payment with id {} and claim id {}: {}",
                        payment.getId(), payment.getClaimId(), e);

                String emailMsg = String.format(
                        sp.getProperty(NNSiniestrosMayoresApiConstants.PAYMENT_NOT_PROCCESSED_NN_UNKNOW_ERROR),
                        payment.getClaimId(), dossierDB.getDossier().getCodigoST());

                emailItSupport.enviarMail(
                        new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT))
                                .append(StringUtils.SPACE)
                                .append(dossierDB != null ? dossierDB.getDossier().getCodigoST() : "N/A").toString(),
                        emailItSupport.formatMensaje(emailMsg, e.toString()));
            }
        }
    }

    /**
     * Update crm acepted and canceled payments.
     */
    public void updateCrmAceptedAndCanceledPayments() {
        List<PaymentDB> lsPaymentsDB = null;

        try {
            lsPaymentsDB = dbUtils.selectPaymentsWhereStatusAcceptedOrCanceled();
        } catch (SQLException | ClassNotFoundException e) {
            log.error("Error when trying to get all accepted or canceled payments: {}", e);

            emailItSupport.enviarMail(
                    new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT)).append(StringUtils.SPACE)
                            .append(dossierDB != null ? dossierDB.getDossier().getCodigoST() : "N/A").toString(),
                    emailItSupport.formatMensaje(
                            sp.getProperty(NNSiniestrosMayoresApiConstants.PAYMENT_NOT_PROCCESSED_NN_UNRECOVERED),
                            e.toString()));

            lsPaymentsDB = new ArrayList<>();
        }

        for (PaymentDB paymentDb : lsPaymentsDB) {
            try {

                dossierDB = dbUtils.getDossierByClaimId(paymentDb.getClaimId());

                boolean paymentUpdated = false;

                
				// check that the paymentDb payment id was equals to paymentDossier payment id.
				// And payment status equals null,because it means that this payment was never updated in crm.
                Pago paymentCrm = Arrays.asList(dossierDB.getDossier().getListaSiniestros(0).getPagos()).stream()
                        .filter(paymentCrmItem -> paymentCrmItem.getEstadoPago() == null && paymentDb.getCrmPaymentId().equals(paymentCrmItem.getIdPago()))
                        .findFirst().orElse(null);

                //if paymentCrm is null mean that the choose payment in accepted or canceled status not, exist in choose dossier,
                //else the all payment is passed to update in crm instance of only the payment, becase frontal nedd all payment toupdate the payment
                if (Objects.nonNull(paymentCrm)) {
					paymentUpdated = updateCrm(paymentDb);
                }

                // if the payment accepted has been updated in Microsoft Dynamics crm, the
                // payment status
                // is updated to Completed accepted in the database.
                if (paymentUpdated && paymentDb.getStatus().equals(PaymentStateType.ACCEPTED.getDescription())) {
                    dbUtils.updatePayment(PaymentStateType.COMPLETED_ACCEPTED.getDescription(), paymentDb.getMessage(),
                            paymentDb.getId());
                }

                // if the payment canceled has been updated in Microsoft Dynamics crm, the
                // payment status
                // is updated to Completed canceled in the database.
                if (paymentUpdated && paymentDb.getStatus().equals(PaymentStateType.CANCELED.getDescription())) {
                    dbUtils.updatePayment(PaymentStateType.COMPLETED_CANCELED.getDescription(), paymentDb.getMessage(),
                            paymentDb.getId());
                }

            } catch (ClassNotFoundException | SQLException e) {
                log.error("Error when trying to get the dossier of payment with id={} and claim id={}: {}",
                        paymentDb.getId(), paymentDb.getClaimId(), e);

                String emailMsg = String.format(
                        sp.getProperty(NNSiniestrosMayoresApiConstants.PAYMENT_NOT_PROCCESSED_NN_NOT_UPDATE),
                        paymentDb.getClaimId(), dossierDB.getDossier().getCodigoST());

                emailItSupport.enviarMail(
                        new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT))
                                .append(StringUtils.SPACE)
                                .append(dossierDB != null ? dossierDB.getDossier().getCodigoST() : "N/A").toString(),
                        emailItSupport.formatMensaje(emailMsg, e.toString()));
            } catch (Exception e) {
                log.error("Error porcessing the dossier of payment with id={} and claim id={}: {}", paymentDb.getId(),
                        paymentDb.getClaimId(), e);

                String emailMsg = String.format(
                        sp.getProperty(NNSiniestrosMayoresApiConstants.PAYMENT_NOT_PROCCESSED_NN_UNKNOW_ERROR),
                        paymentDb.getClaimId(), dossierDB.getDossier().getCodigoST());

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
     * @param payment        the payment
     * @param paymentDossier the payment dossier
     * @return true, if successful
     */
    private boolean updateCrm(PaymentDB payment) {
        boolean result = false;
        try {
			FrontalApi f = new FrontalApi(sp.getProperty("pass"), sp.getProperty("domain"), sp.getProperty("Ou"),
					sp.getProperty("user_crm"));
			result = f.updateCrmPayments(dossierDB.getDossier(), payment);

			if (result) {
				String msg = sp
						.getProperty(NNSiniestrosMayoresApiConstants.PAYMENT_PROCCESSED_NN_ACCEPTED_OR_CANCELED);

				msg = msg.replace("[idPago]", payment.getClaimId())
						.replace("[valorImporte]", String.valueOf(payment.getExpenseSum() + payment.getVat()))
						.replace("[numeroNif]", payment.getNifCif())
						.replace("[idSiniestro]", dossierDB.getDossier().getListaSiniestros(0).getCodigoSt())
						.replace("[idExpediente]", dossierDB.getDossier().getCodigoST())
						.replace("[aceptado/rechazado]",
								payment.getStatus().equals(PaymentStateType.ACCEPTED.getDescription()) ? "aceptado"
										: "rechazado");

				emailOperator.enviarMail(
						sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT_PAYMENTS_UPDATE_CRM), msg);

			}
        } catch (RemoteException | ServiceException e) {
            log.error("Error when trying to update the payment with id {} in Microsoft Dynamic: {}", payment.getId(),
                    e);
        } catch (IOException e) {
            log.error("Error when trying to update the payment with id {} in Microsoft Dynamic: {}", payment.getId(),
                    e);
        }

        return result;
    }

    /**
     * Save specific error and return error message.
     *
     * @param id   the id
     * @param e    the e
     * @param type the type
     * @return the string
     */
    private String saveSpecificErrorAndReturnErrorMessage(int id, ApiException e, String type) {
        String emailMessage = null;
        String bdMessage = null;

        if (e.getMessage().contains("It is not possible to register the same expense twice on an object")) {
            emailMessage = sp.getProperty(NNSiniestrosMayoresApiConstants.EXPENSE_TWICE_ONE_OBJECT);
            bdMessage = "It is not possible to register the same expense twice on an object";

        } else if (e.getMessage().contains("It is not possible to do expense due current claim state")) {
            emailMessage = sp.getProperty(NNSiniestrosMayoresApiConstants.EXPENSE_CURRENT_CLAIM_STATE);
            bdMessage = "It is not possible to do expense due current claim state";
        } else {
            emailMessage = sp.getProperty(NNSiniestrosMayoresApiConstants.APINN_ERROR);
            bdMessage = "Unknow error";
        }

        try {
            if (type.equals("payment")) {
                // We update status to FAILED of the payment table to avoid resending the
                // payment.
                dbUtils.updatePayment("FAILED", bdMessage, id);
            } else {
                // We update claiExpenseSeq to 0 of the reserve table to avoid resending the
                // reserve.
                dbUtils.updateReserve(0, id);
            }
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
