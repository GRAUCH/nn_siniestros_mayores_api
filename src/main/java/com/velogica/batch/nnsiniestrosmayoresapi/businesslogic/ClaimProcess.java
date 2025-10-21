package com.velogica.batch.nnsiniestrosmayoresapi.businesslogic;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import javax.xml.rpc.ServiceException;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import com.scortelemed.servicios.Expediente;
import com.scortelemed.servicios.Siniestro;
import com.velogica.batch.nnsiniestrosmayoresapi.config.SingletonProperties;
import com.velogica.batch.nnsiniestrosmayoresapi.constants.NNSiniestrosMayoresApiConstants;
import com.velogica.batch.nnsiniestrosmayoresapi.exceptions.AccessTokenException;
import com.velogica.batch.nnsiniestrosmayoresapi.exceptions.JsonTransformException;
import com.velogica.batch.nnsiniestrosmayoresapi.models.AcceptRequestParameters;
import com.velogica.batch.nnsiniestrosmayoresapi.models.ApiResponseModel;
import com.velogica.batch.nnsiniestrosmayoresapi.models.DossierDB;
import com.velogica.batch.nnsiniestrosmayoresapi.models.NNApiForwardingObject;
import com.velogica.batch.nnsiniestrosmayoresapi.thirdpartyservices.FrontalApi;
import com.velogica.batch.nnsiniestrosmayoresapi.thirdpartyservices.NNSeniorClaimsApi;
import com.velogica.batch.nnsiniestrosmayoresapi.translate.NN2StAndSt2NN;
import com.velogica.batch.nnsiniestrosmayoresapi.utils.DataBaseUtils;
import com.velogica.batch.nnsiniestrosmayoresapi.utils.GSONConverted;
import com.velogica.client.nn_senior.model.ParticipantsData;
import com.velogica.client.nn_senior.model.ThirdPartiesPolicyItemResponse;
import com.velogica.client.nn_senior_claims.ApiException;
import com.velogica.client.nn_senior_claims.model.ContractModifyRequest;
import com.velogica.client.nn_senior_claims.model.ContractRegisterClaimRequest;
import com.velogica.client.nn_senior_claims.model.Question;
import com.velogica.client.nn_senior_claims.model.RegisterClaimResponse;
import com.velogica.client.nn_senior_claims.model.Reopen;
import com.velogica.client.nn_senior_claims.model.UpdateRejectStatusRequest;
import com.velogica.client.nn_senior_claims.model.UpdateStatusReopenResponse;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/** The Constant log. */
@Slf4j

/**
 * Instantiates a new claim process.
 *
 * @param dossierDB      the dossier DB
 * @param sp             the sp
 * @param dbUtils        the db utils
 * @param emailOperator  the email operator
 * @param emailItSupport the email it support
 * @param nnApiData      the nn api data
 */
@AllArgsConstructor

/**
 * The Class ClaimProcess.
 */
public class ClaimProcess {

    /** Table dossier retrieved from DB. */
    private DossierDB dossierDB;

    /** The sp. */
    private SingletonProperties sp;

    /** The db utils. */
    private DataBaseUtils dbUtils;

    /** The email operator. */
    private NNSendEmails emailOperator;

    /** The email it support. */
    private NNSendEmails emailItSupport;

    /** The nn api data. */
    private ThirdPartiesPolicyItemResponse nnApiData;

    /**
     * Notification claim action.
     *
     * @return true, if successful
     */
    public boolean notificationClaimAction() {
        boolean isOk = false;
        ContractRegisterClaimRequest contractRegisterClaimRequest = null;

        List<ParticipantsData> participants = nnApiData.getParticipants();

        String manId = null;

        if (CollectionUtils.isNotEmpty(participants)) {
            for (ParticipantsData participantsData : participants) {
                if (dossierDB.getDossier().getCandidato().getNumeroDocumento()
                        .equals(participantsData.getPersonalData().getIdentificationNumber())) {
                    manId = participantsData.getManId();
                }
            }
        }

        if (manId == null) {
            log.error("The manId of the participant can't be null");

        } else {
            if (validateDossier(dossierDB.getDossier())) {
                NN2StAndSt2NN nn2StAndSt2NN = new NN2StAndSt2NN();
                contractRegisterClaimRequest = new ContractRegisterClaimRequest();

                contractRegisterClaimRequest.setClaimantNIF(dossierDB.getDossier().getCandidato().getNumeroDocumento());

                String formaterOccurrenceDate = StringUtils
                        .replace(dossierDB.getDossier().getListaSiniestros(0).getFechaOcurrencia(), "/", "-");
                contractRegisterClaimRequest.setClaimDate(formaterOccurrenceDate);

                if (dossierDB.getDossier().getListaSiniestros(0).getFechaDeclaracion() != null) {
                    contractRegisterClaimRequest.setClaimOpeningDate(StringUtils
                            .replace(dossierDB.getDossier().getListaSiniestros(0).getFechaDeclaracion(), "/", "-"));
                } else {
                    contractRegisterClaimRequest.setClaimOpeningDate(StringUtils
                            .replace(dossierDB.getDossier().getListaSiniestros(0).getFechaOcurrencia(), "/", "-"));
                }

                // The cause of the claim is harcoded at number 11 because in our application it
                // is the only cause of the claim
                contractRegisterClaimRequest.setClaimCause(11);

                contractRegisterClaimRequest.setClaimEventType(
                        Integer.valueOf(dossierDB.getDossier().getListaSiniestros(0).getCodigoCie().getCodigoCie()));

                contractRegisterClaimRequest.setClaimantId(Long.valueOf(manId));

                contractRegisterClaimRequest
                        .setClaimDescription(dossierDB.getDossier().getListaSiniestros(0).getDescripcion());

                contractRegisterClaimRequest.setClaimNo(dossierDB.getDossier().getListaSiniestros(0).getCodigoSt());

                contractRegisterClaimRequest.setClaimComments(
                        nn2StAndSt2NN
                                .getScale(dossierDB.getDossier().getListaSiniestros(0).getCodigoCie().getCodigoCie())
                                .getEvenDescription());

                contractRegisterClaimRequest.setEventPlace(dossierDB.getDossier().getCandidato().getLocalidad());

            }

        }

        if (contractRegisterClaimRequest != null) {
            // send notification to NN
            isOk = sendNotificationClaim(contractRegisterClaimRequest);
        }
        return isOk;

    }

    /**
     * Forwarding notification claim action.
     *
     * @param nnApiForwardingObject the nn api forwarding object
     */
    public void forwardingNotificationClaimAction(NNApiForwardingObject nnApiForwardingObject) {

        Gson g = new Gson();
        ContractRegisterClaimRequest contractRegisterClaimRequest = null;

        try {
            contractRegisterClaimRequest = g.fromJson(nnApiForwardingObject.getForwardingObject(),
                    ContractRegisterClaimRequest.class);
        } catch (Exception e) {

            log.error(NNSiniestrosMayoresApiConstants.LOG_MSG_JSON_TRANSFORM_ERROR, e);
        }

        if (contractRegisterClaimRequest != null) {
            // send notification to NN
            boolean isOk = sendNotificationClaim(contractRegisterClaimRequest);
            if (isOk) {
                // we delete the register of error table
                new DossierActions().deleteInErrorTable(nnApiForwardingObject.getStCode());
            }

        } else {
            log.error(
                    "The program cannot get the data to send to National Nederlanded, so we will have to send the dossier with stCode {} by hand.",
                    dossierDB.getDossier().getCodigoST());

            StringBuilder message = new StringBuilder(
                    sp.getProperty(NNSiniestrosMayoresApiConstants.NOTIFIED_CLAIMS_FAILED))
                    .append(sp.getProperty(NNSiniestrosMayoresApiConstants.FORWARDING_STANDARD_ERROR))
                    .append(StringUtils.LF).append(NNSiniestrosMayoresApiConstants.FORWARDING_NOTIFICATION_CLAIM_ERROR);

            emailItSupport.enviarMail(
                    new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT)).append(StringUtils.SPACE)
                            .append(dossierDB.getDossier().getCodigoST()).toString(),
                    emailItSupport.formatMensaje(message.toString(), ""));
        }
    }

    /**
     * Send notification claim.
     *
     * @param contractRegisterClaimRequest the contract register claim request
     * @return true, if successful
     */
    private boolean sendNotificationClaim(ContractRegisterClaimRequest contractRegisterClaimRequest) {
        boolean isOk = false;
        ApiResponseModel<RegisterClaimResponse> apiResponseModel = null;

        try {

            NNSeniorClaimsApi nnSeniorClaimsApi = new NNSeniorClaimsApi();

            // save in file the request
            new DossierActions().saveRequest(contractRegisterClaimRequest.toJson(),
                    dossierDB.getDossier().getCodigoST(),
                    sp.getProperty(NNSiniestrosMayoresApiConstants.NOTIFIED_CLAIM_FILE_NAME),
                    sp.getProperty(NNSiniestrosMayoresApiConstants.URL_BASE_NN_SENIOR_CLAIMS)
                            .concat(NNSiniestrosMayoresApiConstants.POLICIES_ENDPOINT)
                            .concat(NNSiniestrosMayoresApiConstants.BAR).concat(dossierDB.getDossier().getNumPoliza())
                            .concat(NNSiniestrosMayoresApiConstants.CLAIMS_ENDPOINT));

            apiResponseModel = nnSeniorClaimsApi.newClaim(dossierDB.getDossier().getNumPoliza(),
                    contractRegisterClaimRequest);

            // save in file the response
            new DossierActions().saveResponse(NNSiniestrosMayoresApiConstants.HTTP_RESPONSE_CODE
                    .concat(String.valueOf(apiResponseModel.getStatusCode()))
                    .concat(NNSiniestrosMayoresApiConstants.BREAK_LINE)
                    .concat(NNSiniestrosMayoresApiConstants.HTTP_RESPONSE_BODY)
                    .concat(apiResponseModel.getBody().toJson()).concat(NNSiniestrosMayoresApiConstants.BREAK_LINE)
                    .concat(NNSiniestrosMayoresApiConstants.HTTP_RESPONSE_HEADERS)
                    .concat(apiResponseModel.getHeaders()), dossierDB.getDossier().getCodigoST(),
                    sp.getProperty(NNSiniestrosMayoresApiConstants.NOTIFIED_CLAIM_FILE_NAME));

            // save in crm
            Siniestro sinister = dossierDB.getDossier().getListaSiniestros(0);
            sinister.setSiniestroNN(apiResponseModel.getBody().getClaimId().toString());
            FrontalApi f = new FrontalApi(sp.getProperty("pass"), sp.getProperty("domain"), sp.getProperty("Ou"),
                    sp.getProperty("user_crm"));
            f.updateSinisterDossier(30, dossierDB.getDossier(), dossierDB.getDossier().getListaSiniestros(0));
            log.info(NNSiniestrosMayoresApiConstants.LOG_MSG_DOSSIER_HAS_BEEN_UPDATED_CRM,
                    dossierDB.getDossier().getCodigoST());

            // save in data base
            dbUtils.updateDossier(apiResponseModel.getBody().getRequestNo(), apiResponseModel.getBody().getClaimId(),
                    null, dossierDB.getDossier(), null, null, null, dossierDB.getDossier().getCodigoST());
            log.info(NNSiniestrosMayoresApiConstants.LOG_MSG_DOSSIER_HAS_BEEN_UPDATED,
                    dossierDB.getDossier().getCodigoST());

            // update dossierDb
            dossierDB.setRequestNo(apiResponseModel.getBody().getRequestNo().toString());
            dossierDB.setClaimId(apiResponseModel.getBody().getClaimId().toString());

            // send mail
            emailOperator.enviarMail(
                    new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT)).append(StringUtils.SPACE)
                            .append(dossierDB.getDossier().getCodigoST()).toString(),
                    sp.getProperty(NNSiniestrosMayoresApiConstants.NOTIFIED_CLAIMS_SUCCESS));

            isOk = true;
        } catch (AccessTokenException e) {
            log.error(NNSiniestrosMayoresApiConstants.ACCESS_TOKEN_ERROR, e);
            StringBuilder message = new StringBuilder(
                    sp.getProperty(NNSiniestrosMayoresApiConstants.NOTIFIED_CLAIMS_FAILED)).append(StringUtils.LF)
                    .append(sp.getProperty(NNSiniestrosMayoresApiConstants.TOKEN_NN_FAILED));

            // Send emailOperator with error
            emailOperator.enviarMail(
                    new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT)).append(StringUtils.SPACE)
                            .append(dossierDB.getDossier().getCodigoST()).toString(),
                    emailOperator.formatMensaje(message.toString().concat(StringUtils.LF)
                            .concat(sp.getProperty(NNSiniestrosMayoresApiConstants.CONTACT_IT)), null));

            // Send emailItSupport with error
            emailItSupport.enviarMail(
                    new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT)).append(StringUtils.SPACE)
                            .append(dossierDB.getDossier().getCodigoST()).toString(),
                    emailItSupport.formatMensaje(message.toString().concat(StringUtils.LF), e.toString()));

            // not NN api response yet
        } catch (ApiException e) {
            log.error(NNSiniestrosMayoresApiConstants.NATIONALE_NEDERLANDEN_API_ERROR, "claim",
                    dossierDB.getDossier().getCodigoST(), e);

            // save in file the response
            new DossierActions().saveResponse(e.toString(), dossierDB.getDossier().getCodigoST(),
                    sp.getProperty(NNSiniestrosMayoresApiConstants.NOTIFIED_CLAIM_FILE_NAME));

            if (e.getMessage().contains("java.net.SocketTimeoutException: timeout")) {
                StringBuilder message = new StringBuilder(
                        sp.getProperty(NNSiniestrosMayoresApiConstants.NOTIFIED_CLAIMS_FAILED)).append(StringUtils.LF)
                        .append(sp.getProperty(NNSiniestrosMayoresApiConstants.API_TIME_OUT_FAILED));

                // Send emailOperator with error
                emailOperator.enviarMail(
                        new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT))
                                .append(StringUtils.SPACE).append(dossierDB.getDossier().getCodigoST()).toString(),
                        emailOperator.formatMensaje(message.toString(), null));

                // save in NNApiForwarding table (error table)
                new DossierActions().saveInErrorTable(dossierDB.getDossier().getCodigoST(), null, null, null,
                        NNSiniestrosMayoresApiConstants.NOTIFICATION_FORWARDING, contractRegisterClaimRequest.toJson());
            } else {
                StringBuilder message = new StringBuilder(
                        sp.getProperty(NNSiniestrosMayoresApiConstants.NOTIFIED_CLAIMS_FAILED)).append(StringUtils.LF)
                        .append(saveSpecificErrorAndReturnErrorMessage(e));

                // Send emailOperator with error
                emailOperator.enviarMail(
                        new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT))
                                .append(dossierDB.getDossier().getCodigoST()).toString(),
                        emailOperator.formatMensaje(
                                message.toString().concat(sp.getProperty(NNSiniestrosMayoresApiConstants.CONTACT_IT)),
                                null));

                // traces for IT Support
                String request = StringUtils.LF.concat("endpoint: ")
                        .concat(sp.getProperty(NNSiniestrosMayoresApiConstants.URL_BASE_NN_SENIOR_CLAIMS))
                        .concat(NNSiniestrosMayoresApiConstants.POLICIES_ENDPOINT)
                        .concat(NNSiniestrosMayoresApiConstants.BAR).concat(dossierDB.getDossier().getNumPoliza())
                        .concat(NNSiniestrosMayoresApiConstants.CLAIMS_ENDPOINT).concat(StringUtils.LF).concat("body: ")
                        .concat(StringUtils.LF)
                        .concat(apiResponseModel != null ? apiResponseModel.getBody().toJson() : "null");

                // Send emailItSupport with error
                emailItSupport.enviarMail(
                        new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT))
                                .append(StringUtils.SPACE).append(dossierDB.getDossier().getCodigoST()).toString(),
                        emailItSupport.formatMensaje(message.toString().concat(StringUtils.LF), request, e.toString()));

                // save in NNApiForwarding table (error table)
                new DossierActions().saveInErrorTable(dossierDB.getDossier().getCodigoST(), null, null, null,
                        NNSiniestrosMayoresApiConstants.NOTIFICATION_FORWARDING, contractRegisterClaimRequest.toJson());

            }
        } catch (JsonTransformException e) {
            log.error(e.toString());

            StringBuilder message = new StringBuilder(
                    sp.getProperty(NNSiniestrosMayoresApiConstants.NOTIFIED_CLAIMS_FAILED)).append(StringUtils.LF)
                    .append(sp.getProperty(NNSiniestrosMayoresApiConstants.JSON_TRANSFORM_ERROR));

            // Send emailOperator with error
            emailOperator.enviarMail(
                    new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT)).append(StringUtils.SPACE)
                            .append(dossierDB.getDossier().getCodigoST()).toString(),
                    emailOperator.formatMensaje(message.toString().concat(StringUtils.LF)
                            .concat(sp.getProperty(NNSiniestrosMayoresApiConstants.CONTACT_IT)), null));

            // Send emailItSupport with error
            emailItSupport.enviarMail(
                    new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT)).append(StringUtils.SPACE)
                            .append(dossierDB.getDossier().getCodigoST()).toString(),
                    emailItSupport
                            .formatMensaje(message.toString().concat(StringUtils.LF),
                                    e.toString().concat(StringUtils.LF)
                                            .concat(NNSiniestrosMayoresApiConstants.JSON_TO_TRANSFORM))
                            .concat(StringUtils.LF)
                            .concat(apiResponseModel != null ? apiResponseModel.getBody().toJson() : "null"));

            // save in NNApiForwarding table (error table)
            new DossierActions().saveInErrorTable(dossierDB.getDossier().getCodigoST(), null, null, null,
                    NNSiniestrosMayoresApiConstants.NOTIFICATION_FORWARDING, null);
        } catch (SQLException | ClassNotFoundException e) {
            log.error(NNSiniestrosMayoresApiConstants.LOG_MSG_SQL_DOSSIER_TABLE_ERROR, e);

            StringBuilder message = new StringBuilder(
                    sp.getProperty(NNSiniestrosMayoresApiConstants.NOTIFIED_CLAIMS_FAILED)).append(StringUtils.LF)
                    .append(sp.getProperty(NNSiniestrosMayoresApiConstants.BD_CONNECTION_FAILED));

            // Send emailOperator with error
            emailOperator.enviarMail(
                    new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT)).append(StringUtils.SPACE)
                            .append(dossierDB.getDossier().getCodigoST()).toString(),
                    emailOperator.formatMensaje(message.toString().concat(StringUtils.LF)
                            .concat(sp.getProperty(NNSiniestrosMayoresApiConstants.CONTACT_IT)), null));

            // Send emailItSupport with error
            emailItSupport.enviarMail(
                    new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT)).append(StringUtils.SPACE)
                            .append(dossierDB.getDossier().getCodigoST()).toString(),
                    emailItSupport
                            .formatMensaje(message.toString().concat(StringUtils.LF),
                                    e.toString().concat(StringUtils.LF)
                                            .concat(NNSiniestrosMayoresApiConstants.API_RETURN_DATA))
                            .concat(StringUtils.LF)
                            .concat(apiResponseModel != null ? apiResponseModel.getBody().toJson() : "null"));

            // save in NNApiForwarding table (error table)
            new DossierActions().saveInErrorTable(dossierDB.getDossier().getCodigoST(), null, null, null,
                    NNSiniestrosMayoresApiConstants.NOTIFICATION_FORWARDING, contractRegisterClaimRequest.toJson());
        } catch (IOException | ServiceException e) {
            log.error("Error while to update the crm Dynamics", e);

            // Send emailOperator with error
            emailOperator.enviarMail(
                    new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT)).append(StringUtils.SPACE)
                            .append(dossierDB.getDossier().getCodigoST()).toString(),
                    emailOperator.formatMensaje(sp.getProperty(NNSiniestrosMayoresApiConstants.NOTIFIED_CLAIMS_FAILED),
                            "", ""));

            StringBuilder message = new StringBuilder(
                    sp.getProperty(NNSiniestrosMayoresApiConstants.NOTIFIED_CLAIMS_FAILED)).append(StringUtils.LF)
                    .append(sp.getProperty(NNSiniestrosMayoresApiConstants.CRM_CONNECTION_FAILED));

            // Send emailOperator with error
            emailOperator.enviarMail(
                    new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT)).append(StringUtils.SPACE)
                            .append(dossierDB.getDossier().getCodigoST()).toString(),
                    emailOperator.formatMensaje(message.toString().concat(StringUtils.LF)
                            .concat(sp.getProperty(NNSiniestrosMayoresApiConstants.CONTACT_IT)), null));

            // Send emailItSupport with error
            emailItSupport.enviarMail(
                    new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT)).append(StringUtils.SPACE)
                            .append(dossierDB.getDossier().getCodigoST()).toString(),
                    emailItSupport.formatMensaje(message.toString().concat(StringUtils.LF),
                            e.toString().concat(StringUtils.LF)
                                    .concat(NNSiniestrosMayoresApiConstants.DOSSIER_TO_UPDATE).concat(StringUtils.LF)
                                    .concat(GSONConverted.toJSONString(dossierDB.getDossier(), Expediente.class,
                                            "yyyy-MM-dd"))));

            // save in NNApiForwarding table (error table)
            new DossierActions().saveInErrorTable(dossierDB.getDossier().getCodigoST(), null, null, null,
                    NNSiniestrosMayoresApiConstants.NOTIFICATION_FORWARDING, contractRegisterClaimRequest.toJson());

        }

        return isOk;
    }

    /**
     * Accept claim action.
     *
     * @return true, if successful
     */
    public boolean acceptClaimAction() {
        boolean isOk = false;
        if (dossierDB.getClaimId() != null && dossierDB.getRequestNo() != null) {
            // is transformed into an object to facilitate the storage of the json string in
            // the database.
            AcceptRequestParameters acceptRequestParameters = new AcceptRequestParameters();
            acceptRequestParameters.setPolicyNumber(dossierDB.getDossier().getNumPoliza());
            acceptRequestParameters.setClaimId(dossierDB.getClaimId());
            acceptRequestParameters.setRequestNo(dossierDB.getRequestNo());

            isOk = sendAcceptanceClaim(acceptRequestParameters);
        } else {
            // Send emailOperator with error
            emailOperator.enviarMail(
                    new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT)).append(StringUtils.SPACE)
                            .append(dossierDB.getDossier().getCodigoST()).toString(),
                    emailOperator.formatMensaje(
                            new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.ACCEPTANCE_CLAIMS_FAILED))
                                    .append(StringUtils.SPACE)
                                    .append(sp.getProperty(NNSiniestrosMayoresApiConstants.CLAIM_ALREADY_ACCEPTED))
                                    .toString(),
                            "", ""));

        }

        return isOk;

    }

    /**
     * Forwarding accept claim action..
     *
     * @param nnApiForwardingObject the nn api forwarding object
     */
    public void forwardingAcceptClaimAction(NNApiForwardingObject nnApiForwardingObject) {

        Gson g = new Gson();
        AcceptRequestParameters acceptRequestParameters = null;
        try {
            acceptRequestParameters = g.fromJson(nnApiForwardingObject.getForwardingObject(),
                    AcceptRequestParameters.class);
        } catch (JsonSyntaxException e) {
            log.error(NNSiniestrosMayoresApiConstants.LOG_MSG_JSON_TRANSFORM_ERROR, e);
        }

        if (nnApiForwardingObject != null) {
            // send notification to NN
            boolean isOk = sendAcceptanceClaim(acceptRequestParameters);
            if (isOk) {
                // we delete the register of error table
                new DossierActions().deleteInErrorTable(dossierDB.getDossier().getCodigoST());
            }
        } else {
            log.error(
                    "The program cannot get the data to send to National Nederlanded, so we will have to send the dossier with stCode {} by hand.",
                    dossierDB.getDossier().getCodigoST());

            StringBuilder message = new StringBuilder(
                    sp.getProperty(NNSiniestrosMayoresApiConstants.NOTIFIED_CLAIMS_FAILED))
                    .append(sp.getProperty(NNSiniestrosMayoresApiConstants.FORWARDING_STANDARD_ERROR))
                    .append(StringUtils.LF).append(NNSiniestrosMayoresApiConstants.FORWARDING_ACCEPT_CLAIM_ERROR);

            emailItSupport.enviarMail(
                    new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT)).append(StringUtils.SPACE)
                            .append(dossierDB.getDossier().getCodigoST()).toString(),
                    emailItSupport.formatMensaje(message.toString(), ""));

            emailItSupport.formatMensaje(message.toString(), "");
        }

    }

    /**
     * Accept claim action.
     *
     * @param acceptRequestParameters the accept request parameters
     * @return true, if successful
     */
    private boolean sendAcceptanceClaim(AcceptRequestParameters acceptRequestParameters) {
        boolean isOk = false;
        try {
            NNSeniorClaimsApi nnSeniorClaimsApi = new NNSeniorClaimsApi();

            StringBuilder body = new StringBuilder("Numero Poliza: ").append(acceptRequestParameters.getPolicyNumber())
                    .append(",").append("claim id").append(acceptRequestParameters.getClaimId())
                    .append("request number").append(acceptRequestParameters.getRequestNo());

            // save in file the request
            new DossierActions().saveRequest(body.toString(), dossierDB.getDossier().getCodigoST(),
                    sp.getProperty(NNSiniestrosMayoresApiConstants.ACCEPTANCE_CLAIM_FILE_NAME),
                    sp.getProperty(NNSiniestrosMayoresApiConstants.URL_BASE_NN_SENIOR_CLAIMS)
                            .concat(NNSiniestrosMayoresApiConstants.POLICIES_ENDPOINT)
                            .concat(NNSiniestrosMayoresApiConstants.BAR)
                            .concat(acceptRequestParameters.getPolicyNumber())
                            .concat(NNSiniestrosMayoresApiConstants.CLAIMS_ENDPOINT)
                            .concat(NNSiniestrosMayoresApiConstants.BAR).concat(acceptRequestParameters.getClaimId())
                            .concat(NNSiniestrosMayoresApiConstants.BAR)
                            .concat(NNSiniestrosMayoresApiConstants.REQUESTS_ENDPOINT)
                            .concat(NNSiniestrosMayoresApiConstants.BAR).concat(acceptRequestParameters.getRequestNo())
                            .concat(NNSiniestrosMayoresApiConstants.STATUSCONFIRM_ENDPOINT));

            ApiResponseModel<Void> apiResponseModel = nnSeniorClaimsApi.acceptanceClaim(
                    acceptRequestParameters.getPolicyNumber(), Long.valueOf(acceptRequestParameters.getClaimId()),
                    Integer.valueOf(acceptRequestParameters.getRequestNo()));

            // save in file the response
            new DossierActions().saveResponse(
                    NNSiniestrosMayoresApiConstants.HTTP_RESPONSE_CODE
                            .concat(String.valueOf(apiResponseModel.getStatusCode()))
                            .concat(NNSiniestrosMayoresApiConstants.BREAK_LINE)
                            .concat(NNSiniestrosMayoresApiConstants.HTTP_RESPONSE_BODY).concat("no-content")
                            .concat(NNSiniestrosMayoresApiConstants.BREAK_LINE)
                            .concat(NNSiniestrosMayoresApiConstants.HTTP_RESPONSE_HEADERS)
                            .concat(apiResponseModel.getHeaders()),
                    dossierDB.getDossier().getCodigoST(),
                    sp.getProperty(NNSiniestrosMayoresApiConstants.ACCEPTANCE_CLAIM_FILE_NAME));

            // Update the dossier in db
            dbUtils.updateDossier(null, null, null, dossierDB.getDossier(), null, null, null,
                    dossierDB.getDossier().getCodigoST());
            log.info(NNSiniestrosMayoresApiConstants.LOG_MSG_DOSSIER_HAS_BEEN_UPDATED,
                    dossierDB.getDossier().getCodigoST());

            // it is not necessary to update dossierDb

            // Send emailOperator with changes
            emailOperator.enviarMail(
                    new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT)).append(StringUtils.SPACE)
                            .append(dossierDB.getDossier().getCodigoST()).toString(),
                    new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.ACCEPTANCE_CLAIMS_SUCCESS))
                            .toString());

            isOk = true;
        } catch (AccessTokenException e) {
            log.error(NNSiniestrosMayoresApiConstants.ACCESS_TOKEN_ERROR, e);

            StringBuilder message = new StringBuilder(
                    sp.getProperty(NNSiniestrosMayoresApiConstants.ACCEPTANCE_CLAIMS_FAILED)).append(StringUtils.LF)
                    .append(sp.getProperty(NNSiniestrosMayoresApiConstants.TOKEN_NN_FAILED));

            // Send emailOperator with error
            emailOperator.enviarMail(
                    new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT)).append(StringUtils.SPACE)
                            .append(dossierDB.getDossier().getCodigoST()).toString(),
                    emailOperator.formatMensaje(message.toString().concat(StringUtils.LF)
                            .concat(sp.getProperty(NNSiniestrosMayoresApiConstants.CONTACT_IT)), null));

            // Send emailItSupport with error
            emailItSupport.enviarMail(
                    new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT)).append(StringUtils.SPACE)
                            .append(dossierDB.getDossier().getCodigoST()).toString(),
                    emailItSupport.formatMensaje(message.toString().concat(StringUtils.LF), e.toString()));

            // not NN api response yet
        } catch (ApiException e) {
            log.error(NNSiniestrosMayoresApiConstants.NATIONALE_NEDERLANDEN_API_ERROR, "claim",
                    dossierDB.getDossier().getCodigoST(), e);

            // save in file the response
            new DossierActions().saveResponse(e.toString(), dossierDB.getDossier().getCodigoST(),
                    sp.getProperty(NNSiniestrosMayoresApiConstants.ACCEPTANCE_CLAIM_FILE_NAME));
            if (e.getMessage().contains("java.net.SocketTimeoutException: timeout")) {
                StringBuilder message = new StringBuilder(
                        sp.getProperty(NNSiniestrosMayoresApiConstants.ACCEPTANCE_CLAIMS_FAILED)).append(StringUtils.LF)
                        .append(sp.getProperty(NNSiniestrosMayoresApiConstants.API_TIME_OUT_FAILED));

                // Send emailOperator with error
                emailOperator.enviarMail(
                        new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT))
                                .append(StringUtils.SPACE).append(dossierDB.getDossier().getCodigoST()).toString(),
                        emailOperator.formatMensaje(message.toString(), null));

                Gson g = new Gson();
                // save in NNApiForwarding table (error table)
                new DossierActions().saveInErrorTable(dossierDB.getDossier().getCodigoST(), dossierDB.getRequestNo(),
                        dossierDB.getClaimId(), null, NNSiniestrosMayoresApiConstants.INITIAL_ACCEPTANCE_FORWARDING,
                        g.toJson(acceptRequestParameters));
            } else {
                StringBuilder message = new StringBuilder(
                        sp.getProperty(NNSiniestrosMayoresApiConstants.ACCEPTANCE_CLAIMS_FAILED)).append(StringUtils.LF)
                        .append(saveSpecificErrorAndReturnErrorMessage(e));

                // Send emailOperator with error
                emailOperator.enviarMail(
                        new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT))
                                .append(dossierDB.getDossier().getCodigoST()).toString(),
                        emailOperator.formatMensaje(
                                message.toString().concat(sp.getProperty(NNSiniestrosMayoresApiConstants.CONTACT_IT)),
                                null));

                // traces for IT Support
                String request = StringUtils.LF.concat("endpoint: ")
                        .concat(sp.getProperty(NNSiniestrosMayoresApiConstants.URL_BASE_NN_SENIOR_CLAIMS))
                        .concat(NNSiniestrosMayoresApiConstants.POLICIES_ENDPOINT)
                        .concat(NNSiniestrosMayoresApiConstants.BAR).concat(acceptRequestParameters.getPolicyNumber())
                        .concat(NNSiniestrosMayoresApiConstants.CLAIMS_ENDPOINT)
                        .concat(NNSiniestrosMayoresApiConstants.BAR).concat(acceptRequestParameters.getClaimId())
                        .concat(NNSiniestrosMayoresApiConstants.BAR)
                        .concat(NNSiniestrosMayoresApiConstants.REQUESTS_ENDPOINT)
                        .concat(NNSiniestrosMayoresApiConstants.BAR).concat(acceptRequestParameters.getRequestNo())
                        .concat(NNSiniestrosMayoresApiConstants.STATUSCONFIRM_ENDPOINT).concat(StringUtils.LF)
                        .concat("body: ").concat(StringUtils.LF).concat("no-content");

                // Send emailItSupport with error
                emailItSupport.enviarMail(
                        new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT))
                                .append(StringUtils.SPACE).append(dossierDB.getDossier().getCodigoST()).toString(),
                        emailItSupport.formatMensaje(message.toString().concat(StringUtils.LF), request, e.toString()));

                Gson g = new Gson();
                // save in NNApiForwarding table (error table)
                new DossierActions().saveInErrorTable(dossierDB.getDossier().getCodigoST(), dossierDB.getRequestNo(),
                        dossierDB.getClaimId(), null, NNSiniestrosMayoresApiConstants.INITIAL_ACCEPTANCE_FORWARDING,
                        g.toJson(acceptRequestParameters));

            }
        } catch (SQLException | ClassNotFoundException e) {
            log.error(NNSiniestrosMayoresApiConstants.LOG_MSG_SQL_DOSSIER_TABLE_ERROR, e);

            StringBuilder message = new StringBuilder(
                    sp.getProperty(NNSiniestrosMayoresApiConstants.ACCEPTANCE_CLAIMS_FAILED)).append(StringUtils.LF)
                    .append(sp.getProperty(NNSiniestrosMayoresApiConstants.BD_CONNECTION_FAILED));

            // Send emailOperator with error
            emailOperator.enviarMail(
                    new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT)).append(StringUtils.SPACE)
                            .append(dossierDB.getDossier().getCodigoST()).toString(),
                    emailOperator.formatMensaje(message.toString().concat(StringUtils.LF)
                            .concat(sp.getProperty(NNSiniestrosMayoresApiConstants.CONTACT_IT)), null));

            // Send emailItSupport with error
            emailItSupport.enviarMail(
                    new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT)).append(StringUtils.SPACE)
                            .append(dossierDB.getDossier().getCodigoST()).toString(),
                    emailItSupport
                            .formatMensaje(message.toString().concat(StringUtils.LF),
                                    e.toString().concat(StringUtils.LF)
                                            .concat(NNSiniestrosMayoresApiConstants.API_RETURN_DATA))
                            .concat(StringUtils.LF).concat("no-content"));

            Gson g = new Gson();
            // save in NNApiForwarding table (error table)
            new DossierActions().saveInErrorTable(dossierDB.getDossier().getCodigoST(), dossierDB.getRequestNo(),
                    dossierDB.getClaimId(), null, NNSiniestrosMayoresApiConstants.INITIAL_ACCEPTANCE_FORWARDING,
                    g.toJson(acceptRequestParameters));
        }

        return isOk;
    }

    /**
     * Process dossiers to rejection.
     * 
     * Method that processes the files that are sent to reject NN, once the fee has
     * been paid.
     */
    public void processDossiersToRejection() {

        List<DossierDB> lsDossiersDb = new ArrayList<>();
        try {
            // We get the files to send the rejection to NN
            lsDossiersDb = dbUtils.getDossierRejectedToSend();
        } catch (ClassNotFoundException | SQLException e) {
            StringBuilder operatorMsg = new StringBuilder(
                    sp.getProperty(NNSiniestrosMayoresApiConstants.REJECT_CLAIMS_FAILED)).append(StringUtils.LF)
                    .append(sp.getProperty(NNSiniestrosMayoresApiConstants.NOT_FOUNDED_REJECTION_CLAIMS))
                    .append(StringUtils.LF).append(sp.getProperty(NNSiniestrosMayoresApiConstants.CONTACT_IT));
            // Send emailOperator with error
            emailOperator.enviarMail(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT_REJECT_CLAIM),
                    operatorMsg.toString());

            // Send emailItSupport with error
            emailItSupport.enviarMail(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT_REJECT_CLAIM),
                    emailItSupport.formatMensaje(
                            new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.REJECT_CLAIMS_FAILED))
                                    .append(StringUtils.LF)
                                    .append(sp
                                            .getProperty(NNSiniestrosMayoresApiConstants.NOT_FOUNDED_REJECTION_CLAIMS))
                                    .toString(),
                            e.toString()));
        }

        for (DossierDB dossier : lsDossiersDb) {
            // ************************************************************//
            // This application is composed of two flows:
            // 1- state machine type flow.
            // 2- database control flow, using key fields.
            //
            // In this class two types of flow are used, but the second one is only used in
            // this method,
            // therefore to facilitate the management of the flow of the application since
            // we overwrite
            // the variable dbDossier (attribute class) which is the one that contains the
            // value of the dossierwhen
            // the flow enters through the state machine flow.
            //
            // Be careful if we do not overwrite dbDossier unexpected bugs occur.
            // ************************************************************//
            dossierDB = dossier;

            UpdateRejectStatusRequest updateRejectStatusRequest = new UpdateRejectStatusRequest();
            updateRejectStatusRequest.setRefuseCode(1);
            updateRejectStatusRequest.setRefuseComment("Irregular documentation");

            // send reject to NN
            sendRejectionClaim(Long.valueOf(dossierDB.getClaimId()), updateRejectStatusRequest);
        }
    }

    /**
     * 
     * "This commented method is in case, in the future, it is decided to send a
     * rejection code and reason different from '1' (code) 'Irregular documentation'
     * (rejection reason).
     * 
     * As it was working before, which is mapped from the CRM.
     * 
     * This functionality needs to add the RejectionCause.json file to the resources
     * folder."
     * 
     * 
     * 
     * Processes dossiers to rejection by performing the following steps:
     * 1. Retrieves the list of dossiers to be rejected from the database.
     * 2. If an error occurs during retrieval, sends an email notification to the
     * operator and IT support.
     * 3. Reads the rejection causes from a JSON file.
     * 4. For each dossier, determines the appropriate rejection cause based on the
     * dossier's details.
     * 5. If a rejection cause is found, updates the rejection status and sends the
     * rejection claim.
     * 6. If no rejection cause is found, sends an email notification to the
     * operator.
     *
     * Error handling:
     * - If an error occurs while reading the rejection causes file, logs the error
     * and sends an email notification to IT support.
     * - If a dossier has a rejection reason of "OTROS" but no policy duration,
     * sends an email notification to the operator.
     * - If no matching rejection cause is found for a dossier, sends an email
     * notification to the operator.
     *
     * Note:
     * - This method uses both state machine and database control flows. The
     * database control flow is used only in this method.
     * - The variable `dossierDB` (a class attribute) is overwritten to manage the
     * application flow correctly.
     */
    // public void processDossiersToRejection() {

    // List<DossierDB> lsDossiersDb = new ArrayList<>();
    // List<RejectionCause> lsRejectionCauses = null;
    // UpdateRejectStatusRequest updateRejectStatusRequest = null;
    // try {
    // // We get the files to send the rejection to NN
    // lsDossiersDb = dbUtils.getDossierRejectedToSend();
    // } catch (ClassNotFoundException | SQLException e) {
    // StringBuilder operatorMsg = new StringBuilder(
    // sp.getProperty(NNSiniestrosMayoresApiConstants.REJECT_CLAIMS_FAILED)).append(StringUtils.LF)
    // .append(sp.getProperty(NNSiniestrosMayoresApiConstants.NOT_FOUNDED_REJECTION_CLAIMS))
    // .append(StringUtils.LF).append(sp.getProperty(NNSiniestrosMayoresApiConstants.CONTACT_IT));
    // // Send emailOperator with error
    // emailOperator.enviarMail(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT_REJECT_CLAIM),
    // operatorMsg.toString());

    // // Send emailItSupport with error
    // emailItSupport.enviarMail(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT_REJECT_CLAIM),
    // emailItSupport.formatMensaje(
    // new
    // StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.REJECT_CLAIMS_FAILED))
    // .append(StringUtils.LF)
    // .append(sp
    // .getProperty(NNSiniestrosMayoresApiConstants.NOT_FOUNDED_REJECTION_CLAIMS))
    // .toString(),
    // e.toString()));
    // }

    // if (CollectionUtils.isNotEmpty(lsDossiersDb)) {
    // String stringJson = null;
    // try {
    // stringJson =
    // FileUtils.readFile(sp.getProperty("config_file_path").concat("RejectionCause.json"),
    // null);
    // } catch (IOException e) {

    // // log error
    // log.error("Error when reading file with name 'RejectionCause.json' : {}", e);

    // // Send emailItSupport with error
    // emailItSupport.enviarMail(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT_REJECT_CLAIM),
    // emailItSupport.formatMensaje("Error when reading file with name
    // 'RejectionCause.json' :",
    // e.toString()));
    // }

    // lsRejectionCauses = GSONConverted.fromJson(stringJson, RejectionCause.class,
    // true, null);

    // }

    // for (DossierDB dossier : lsDossiersDb) {
    // updateRejectStatusRequest = new UpdateRejectStatusRequest();
    // RejectionCause rejectionCause = null;

    // if
    // (dossier.getDossier().getTipoMotivoEstadoExpediente().getValue().equals("OTROS"))
    // {
    // if (dossier.getDossier().getDuracionPoliza() != null) {
    // rejectionCause = new
    // RejectionCause(Integer.parseInt(dossier.getDossier().getDuracionPoliza()),
    // null, 0, null);
    // } else {
    // StringBuilder msg = new StringBuilder(
    // sp.getProperty(NNSiniestrosMayoresApiConstants.REJECT_CLAIMS_FAILED))
    // .append(StringUtils.SPACE)
    // .append(sp.getProperty(
    // NNSiniestrosMayoresApiConstants.CLAIM_REJECTED_REASON_OTHER_NOT_POLICY_DURATION));

    // emailOperator.enviarMail(
    // new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT))
    // .append(StringUtils.SPACE)
    // .append(dossier != null ? dossier.getDossier().getCodigoST() :
    // "N/A").toString(),
    // msg.toString());
    // }

    // } else {
    // rejectionCause = lsRejectionCauses != null ? lsRejectionCauses.stream()
    // .filter(item -> (dossier.getDossier()
    // .getTipoMotivoEstadoExpediente().getValue().equals(item.getNameNewco())))
    // .findAny()
    // .orElse(null) : null;
    // }

    // if (rejectionCause != null) {
    // updateRejectStatusRequest.setRefuseCode(rejectionCause.getCodeNN());
    // updateRejectStatusRequest.setRefuseComment(rejectionCause.getNameNN());
    // // ************************************************************//
    // // This application is composed of two flows:
    // // 1- state machine type flow.
    // // 2- database control flow, using key fields.
    // //
    // // In this class two types of flow are used, but the second one is only used
    // in
    // // this method,
    // // therefore to facilitate the management of the flow of the application
    // since
    // // we overwrite
    // // the variable dbDossier (attribute class) which is the one that contains
    // the
    // // value of the dossierwhen
    // // the flow enters through the state machine flow.
    // //
    // // Be careful if we do not overwrite dbDossier unexpected bugs occur.
    // // ************************************************************//
    // dossierDB = dossier;
    // // send reject to NN
    // sendRejectionClaim(Long.valueOf(dossierDB.getClaimId()),
    // updateRejectStatusRequest);
    // } else {
    // StringBuilder msg = new StringBuilder(
    // sp.getProperty(NNSiniestrosMayoresApiConstants.REJECT_CLAIMS_FAILED)).append(StringUtils.SPACE)
    // .append(sp.getProperty(NNSiniestrosMayoresApiConstants.CLAIM_REJECTED_STATUS_REASON_NOT_FOUND));
    // emailOperator.enviarMail(
    // new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT))
    // .append(StringUtils.SPACE)
    // .append(dossier != null ? dossier.getDossier().getCodigoST() :
    // "N/A").toString(),
    // msg.toString());
    // }
    // }

    // }

    /**
     * Forwarding rejection claim action.
     *
     * @param nnApiForwardingObject the nn api forwarding object
     */
    public void forwardingRejectionClaimAction(NNApiForwardingObject nnApiForwardingObject) {
        Gson g = new Gson();
        UpdateRejectStatusRequest updateRejectStatusRequest = null;

        try {
            updateRejectStatusRequest = g.fromJson(nnApiForwardingObject.getForwardingObject(),
                    UpdateRejectStatusRequest.class);
        } catch (Exception e) {
            log.error(NNSiniestrosMayoresApiConstants.LOG_MSG_JSON_TRANSFORM_ERROR, e);
        }

        if (dossierDB.getClaimId() != null && updateRejectStatusRequest != null) {

            // send reject to NN
            boolean isOk = sendRejectionClaim(Long.valueOf(dossierDB.getClaimId()), updateRejectStatusRequest);
            if (isOk) {
                // we delete the register of error table
                new DossierActions().deleteInErrorTable(nnApiForwardingObject.getStCode());
            }
        } else {
            log.error(
                    "The program cannot get the data to send to National Nederlanded, so we will have to send the dossier with stCode {} by hand.",
                    dossierDB.getDossier().getCodigoST());

            StringBuilder message = new StringBuilder(
                    sp.getProperty(NNSiniestrosMayoresApiConstants.NOTIFIED_CLAIMS_FAILED))
                    .append(sp.getProperty(NNSiniestrosMayoresApiConstants.FORWARDING_STANDARD_ERROR))
                    .append(StringUtils.LF).append(NNSiniestrosMayoresApiConstants.FORWARDING_REJECTION_CLAIM_ERROR);

            emailItSupport.enviarMail(
                    new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT)).append(StringUtils.SPACE)
                            .append(dossierDB.getDossier().getCodigoST()).toString(),
                    emailItSupport.formatMensaje(message.toString(), ""));
        }
    }

    /**
     * Send rejection claim.
     *
     * @param claimId                    the claim id
     * @param contractRejectClaimRequest the contract reject claim request
     * @return true, if successful
     */
    private boolean sendRejectionClaim(long claimId, UpdateRejectStatusRequest updateRejectStatusRequest) {
        boolean isOk = false;
        try {

            NNSeniorClaimsApi nnSeniorClaimsApi = new NNSeniorClaimsApi();

            // save in file the request
            new DossierActions().saveRequest(updateRejectStatusRequest.toJson(), dossierDB.getDossier().getCodigoST(),
                    sp.getProperty(NNSiniestrosMayoresApiConstants.REJECT_CLAIM_FILE_NAME),
                    sp.getProperty(NNSiniestrosMayoresApiConstants.URL_BASE_NN_SENIOR_CLAIMS)
                            .concat(NNSiniestrosMayoresApiConstants.POLICIES_ENDPOINT)
                            .concat(NNSiniestrosMayoresApiConstants.BAR).concat(dossierDB.getDossier().getNumPoliza())
                            .concat(NNSiniestrosMayoresApiConstants.CLAIMS_ENDPOINT)
                            .concat(NNSiniestrosMayoresApiConstants.BAR).concat(dossierDB.getClaimId())
                            .concat(NNSiniestrosMayoresApiConstants.REQUESTS_ENDPOINT)
                            .concat(NNSiniestrosMayoresApiConstants.BAR).concat(dossierDB.getRequestNo())
                            .concat(NNSiniestrosMayoresApiConstants.STATUSREJECT_ENDPOINT));

            ApiResponseModel<String> rejectClaim = nnSeniorClaimsApi.rejectClaim(dossierDB.getDossier().getNumPoliza(),
                    claimId, Integer.valueOf(dossierDB.getRequestNo()), updateRejectStatusRequest);

            // save in file the response
            new DossierActions().saveResponse(NNSiniestrosMayoresApiConstants.HTTP_RESPONSE_CODE
                    .concat(String.valueOf(rejectClaim.getStatusCode()))
                    .concat(NNSiniestrosMayoresApiConstants.BREAK_LINE)
                    .concat(NNSiniestrosMayoresApiConstants.HTTP_RESPONSE_BODY).concat("no-content")
                    .concat(NNSiniestrosMayoresApiConstants.BREAK_LINE)
                    .concat(NNSiniestrosMayoresApiConstants.HTTP_RESPONSE_HEADERS).concat(rejectClaim.getHeaders()),
                    dossierDB.getDossier().getCodigoST(),
                    sp.getProperty(NNSiniestrosMayoresApiConstants.REJECT_CLAIM_FILE_NAME));

            // update database
            dbUtils.updateDossier(null, null, null, dossierDB.getDossier(), null, false, null,
                    dossierDB.getDossier().getCodigoST());
            log.info(NNSiniestrosMayoresApiConstants.LOG_MSG_DOSSIER_HAS_BEEN_UPDATED,
                    dossierDB.getDossier().getCodigoST());

            // send mail
            emailOperator.enviarMail(
                    new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT)).append(StringUtils.SPACE)
                            .append(dossierDB.getDossier().getCodigoST()).toString(),
                    sp.getProperty(NNSiniestrosMayoresApiConstants.REJECT_CLAIMS_SUCCESS));

            isOk = true;
        } catch (AccessTokenException e) {
            log.error(NNSiniestrosMayoresApiConstants.ACCESS_TOKEN_ERROR, e);

            StringBuilder message = new StringBuilder(
                    sp.getProperty(NNSiniestrosMayoresApiConstants.REJECT_CLAIMS_FAILED)).append(StringUtils.LF)
                    .append(sp.getProperty(NNSiniestrosMayoresApiConstants.TOKEN_NN_FAILED));

            // Send emailOperator with error
            emailOperator.enviarMail(
                    new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT)).append(StringUtils.SPACE)
                            .append(dossierDB.getDossier().getCodigoST()).toString(),
                    emailOperator.formatMensaje(message.toString().concat(StringUtils.LF)
                            .concat(sp.getProperty(NNSiniestrosMayoresApiConstants.CONTACT_IT)), null));

            // Send emailItSupport with error
            emailItSupport.enviarMail(
                    new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT)).append(StringUtils.SPACE)
                            .append(dossierDB.getDossier().getCodigoST()).toString(),
                    emailItSupport.formatMensaje(message.toString().concat(StringUtils.LF), e.toString()));
            // not NN api response yet
        } catch (ApiException e) {
            log.error(NNSiniestrosMayoresApiConstants.NATIONALE_NEDERLANDEN_API_ERROR, "claim",
                    dossierDB.getDossier().getCodigoST(), e);

            // save in file the response
            new DossierActions().saveResponse(e.toString(), dossierDB.getDossier().getCodigoST(),
                    sp.getProperty(NNSiniestrosMayoresApiConstants.REJECT_CLAIM_FILE_NAME));

            if (e.getMessage().contains("java.net.SocketTimeoutException: timeout")) {
                StringBuilder message = new StringBuilder(
                        sp.getProperty(NNSiniestrosMayoresApiConstants.REJECT_CLAIMS_FAILED)).append(StringUtils.LF)
                        .append(sp.getProperty(NNSiniestrosMayoresApiConstants.API_TIME_OUT_FAILED));

                // Send emailOperator with error
                emailOperator.enviarMail(
                        new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT))
                                .append(StringUtils.SPACE).append(dossierDB.getDossier().getCodigoST()).toString(),
                        emailOperator.formatMensaje(message.toString(), null));

                // save in NNApiForwarding table (error table)
                new DossierActions().saveInErrorTable(dossierDB.getDossier().getCodigoST(), dossierDB.getRequestNo(),
                        dossierDB.getClaimId(), dossierDB.getDamageSeq(),
                        NNSiniestrosMayoresApiConstants.INITIAL_REJECTION_FORWARDING,
                        updateRejectStatusRequest.toJson());

            } else if (e.getMessage().contains("Not possible to refuse a claim twice")) {
                // E-mail is not necessary, because the user cannot do anything.

                // update dossierDb
                try {
                    dbUtils.updateDossier(null, null, null, null, null, false, null,
                            dossierDB.getDossier().getCodigoST());
                } catch (ClassNotFoundException | SQLException e1) {
                    // no action is necessary, the next time the batch is run, the rejected field in
                    // the dossier table
                    // will be updated so that the rejection will never be sent to national again.
                }

                // save in NNApiForwarding table (error table)
                new DossierActions().saveInErrorTable(dossierDB.getDossier().getCodigoST(), dossierDB.getRequestNo(),
                        dossierDB.getClaimId(), dossierDB.getDamageSeq(),
                        NNSiniestrosMayoresApiConstants.INITIAL_REJECTION_FORWARDING,
                        updateRejectStatusRequest.toJson());
            } else {
                StringBuilder message = new StringBuilder(
                        sp.getProperty(NNSiniestrosMayoresApiConstants.REJECT_CLAIMS_FAILED)).append(StringUtils.LF)
                        .append(saveSpecificErrorAndReturnErrorMessage(e));

                // Send emailOperator with error
                emailOperator.enviarMail(
                        new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT))
                                .append(dossierDB.getDossier().getCodigoST()).toString(),
                        emailOperator.formatMensaje(
                                message.toString().concat(sp.getProperty(NNSiniestrosMayoresApiConstants.CONTACT_IT)),
                                null));

                // traces for IT Support
                String request = StringUtils.LF.concat("endpoint: ")
                        .concat(sp.getProperty(NNSiniestrosMayoresApiConstants.URL_BASE_NN_SENIOR_CLAIMS))
                        .concat(NNSiniestrosMayoresApiConstants.POLICIES_ENDPOINT)
                        .concat(NNSiniestrosMayoresApiConstants.BAR).concat(dossierDB.getDossier().getNumPoliza())
                        .concat(NNSiniestrosMayoresApiConstants.CLAIMS_ENDPOINT)
                        .concat(NNSiniestrosMayoresApiConstants.BAR).concat(dossierDB.getClaimId())
                        .concat(NNSiniestrosMayoresApiConstants.STATUS_ENDPOINT).concat(StringUtils.LF).concat("body: ")
                        .concat(StringUtils.LF).concat("no-content");

                // Send emailItSupport with error
                emailItSupport.enviarMail(
                        new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT))
                                .append(StringUtils.SPACE).append(dossierDB.getDossier().getCodigoST()).toString(),
                        emailItSupport.formatMensaje(message.toString().concat(StringUtils.LF), request, e.toString()));

                // save in NNApiForwarding table (error table)
                new DossierActions().saveInErrorTable(dossierDB.getDossier().getCodigoST(), dossierDB.getRequestNo(),
                        dossierDB.getClaimId(), dossierDB.getDamageSeq(),
                        NNSiniestrosMayoresApiConstants.INITIAL_REJECTION_FORWARDING,
                        updateRejectStatusRequest.toJson());
            }
        } catch (SQLException | ClassNotFoundException e) {
            log.error(NNSiniestrosMayoresApiConstants.LOG_MSG_SQL_DOSSIER_TABLE_ERROR, e);

            StringBuilder message = new StringBuilder(
                    sp.getProperty(NNSiniestrosMayoresApiConstants.REJECT_CLAIMS_FAILED)).append(StringUtils.LF)
                    .append(sp.getProperty(NNSiniestrosMayoresApiConstants.BD_CONNECTION_FAILED));

            // Send emailOperator with error
            emailOperator.enviarMail(
                    new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT)).append(StringUtils.SPACE)
                            .append(dossierDB.getDossier().getCodigoST()).toString(),
                    emailOperator.formatMensaje(message.toString().concat(StringUtils.LF)
                            .concat(sp.getProperty(NNSiniestrosMayoresApiConstants.CONTACT_IT)), null));

            // Send emailItSupport with error
            emailItSupport.enviarMail(
                    new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT)).append(StringUtils.SPACE)
                            .append(dossierDB.getDossier().getCodigoST()).toString(),
                    emailItSupport
                            .formatMensaje(message.toString().concat(StringUtils.LF),
                                    e.toString()));

            // save in NNApiForwarding table (error table)
            new DossierActions().saveInErrorTable(dossierDB.getDossier().getCodigoST(), dossierDB.getRequestNo(),
                    dossierDB.getClaimId(), null, NNSiniestrosMayoresApiConstants.INITIAL_REJECTION_FORWARDING,
                    updateRejectStatusRequest.toJson());
        }

        return isOk;
    }

    /**
     * Process dossiers to reopen.
     * 
     * Method that processes the files that are sent to reopen NN
     */
    public boolean processDossiersToReopen() {
        boolean isOk = false;

        Reopen reopen = new Reopen();

        // Since it is desired that every dossier reopened by Newco Telemed be sent to
        // Nationale-Nederlanden with cause code 1,
        // only need harcoded 1.
        reopen.setReopenReason(1);

        // send notification to NN
        isOk = sendReopenClaim(reopen);

        return isOk;
    }

    /**
     * Forwarding rejection claim action.
     *
     * @param nnApiForwardingObject the nn api forwarding object
     */
    public void forwardingReopenClaimAction(NNApiForwardingObject nnApiForwardingObject) {
        Gson g = new Gson();
        Reopen reopen = null;

        try {
            reopen = g.fromJson(nnApiForwardingObject.getForwardingObject(),
                    Reopen.class);
        } catch (Exception e) {
            log.error(NNSiniestrosMayoresApiConstants.LOG_MSG_JSON_TRANSFORM_ERROR, e);
        }

        if (dossierDB.getClaimId() != null && reopen != null) {

            // send reject to NN
            sendReopenClaim(reopen);
        } else {
            StringBuilder message = new StringBuilder(
                    sp.getProperty(NNSiniestrosMayoresApiConstants.NOTIFIED_CLAIMS_FAILED))
                    .append(sp.getProperty(NNSiniestrosMayoresApiConstants.FORWARDING_STANDARD_ERROR))
                    .append(StringUtils.LF).append(NNSiniestrosMayoresApiConstants.FORWARDING_REJECTION_CLAIM_ERROR);

            emailItSupport.enviarMail(
                    new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT)).append(StringUtils.SPACE)
                            .append(dossierDB.getDossier().getCodigoST()).toString(),
                    emailItSupport.formatMensaje(message.toString(), ""));
        }
    }

    /**
     * Reopen claim.
     *
     * @param reopen the policy no
     * @return true, if successful
     */
    private boolean sendReopenClaim(Reopen reopen) {
        boolean isOk = false;
         log.info("Sending reopen_action for codigosSt: ",
                    dossierDB.getDossier().getCodigoST());
        try {

            NNSeniorClaimsApi nnSeniorClaimsApi = new NNSeniorClaimsApi();

            // save in file the request
            new DossierActions().saveRequest(reopen.toJson(), dossierDB.getDossier().getCodigoST(),
                    sp.getProperty(NNSiniestrosMayoresApiConstants.REOPEN_CLAIM_FILE_NAME),
                    sp.getProperty(NNSiniestrosMayoresApiConstants.URL_BASE_NN_SENIOR_CLAIMS)
                            .concat(NNSiniestrosMayoresApiConstants.POLICIES_ENDPOINT)
                            .concat(NNSiniestrosMayoresApiConstants.BAR).concat(dossierDB.getDossier().getNumPoliza())
                            .concat(NNSiniestrosMayoresApiConstants.CLAIMS_ENDPOINT)
                            .concat(NNSiniestrosMayoresApiConstants.BAR).concat(dossierDB.getClaimId())
                            .concat(NNSiniestrosMayoresApiConstants.STATUS_ENDPOINT));

            ApiResponseModel<UpdateStatusReopenResponse> reopenClaim = nnSeniorClaimsApi.reopenClaim(
                    dossierDB.getDossier().getNumPoliza(),
                    Long.valueOf(dossierDB.getClaimId()), Integer.valueOf(dossierDB.getRequestNo()), reopen);

            // save in file the response
            new DossierActions().saveResponse(NNSiniestrosMayoresApiConstants.HTTP_RESPONSE_CODE
                    .concat(String.valueOf(reopenClaim.getStatusCode()))
                    .concat(NNSiniestrosMayoresApiConstants.BREAK_LINE)
                    .concat(NNSiniestrosMayoresApiConstants.HTTP_RESPONSE_BODY)
                    .concat(reopenClaim.getBody().toJson())
                    .concat(NNSiniestrosMayoresApiConstants.BREAK_LINE)
                    .concat(NNSiniestrosMayoresApiConstants.HTTP_RESPONSE_HEADERS).concat(reopenClaim.getHeaders()),
                    dossierDB.getDossier().getCodigoST(),
                    sp.getProperty(NNSiniestrosMayoresApiConstants.REOPEN_CLAIM_FILE_NAME));

            // update database
            dbUtils.updateDossier(reopenClaim.getBody().getRequestNo(), null, 0L, dossierDB.getDossier(), null, false,
                    null,
                    dossierDB.getDossier().getCodigoST());
            log.info(NNSiniestrosMayoresApiConstants.LOG_MSG_DOSSIER_HAS_BEEN_UPDATED,
                    dossierDB.getDossier().getCodigoST());

            // send mail
            emailOperator.enviarMail(
                    new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT)).append(StringUtils.SPACE)
                            .append(dossierDB.getDossier().getCodigoST()).toString(),
                    sp.getProperty(NNSiniestrosMayoresApiConstants.REOPEN_CLAIMS_SUCCESS));

            isOk = true;
        } catch (AccessTokenException e) {
            log.error(NNSiniestrosMayoresApiConstants.ACCESS_TOKEN_ERROR, e);

            StringBuilder message = new StringBuilder(
                    sp.getProperty(NNSiniestrosMayoresApiConstants.REOPEN_CLAIMS_FAILED)).append(StringUtils.LF)
                    .append(sp.getProperty(NNSiniestrosMayoresApiConstants.TOKEN_NN_FAILED));

            // Send emailOperator with error
            emailOperator.enviarMail(
                    new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT)).append(StringUtils.SPACE)
                            .append(dossierDB.getDossier().getCodigoST()).toString(),
                    emailOperator.formatMensaje(message.toString().concat(StringUtils.LF)
                            .concat(sp.getProperty(NNSiniestrosMayoresApiConstants.CONTACT_IT)), null));

            // Send emailItSupport with error
            emailItSupport.enviarMail(
                    new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT)).append(StringUtils.SPACE)
                            .append(dossierDB.getDossier().getCodigoST()).toString(),
                    emailItSupport.formatMensaje(message.toString().concat(StringUtils.LF), e.toString()));
            // not NN api response yet
        } catch (ApiException e) {
            log.error(NNSiniestrosMayoresApiConstants.NATIONALE_NEDERLANDEN_API_ERROR, "claim",
                    dossierDB.getDossier().getCodigoST(), e);

            // save in file the response
            new DossierActions().saveResponse(e.toString(), dossierDB.getDossier().getCodigoST(),
                    sp.getProperty(NNSiniestrosMayoresApiConstants.REOPEN_CLAIM_FILE_NAME));

            if (e.getMessage().contains("java.net.SocketTimeoutException: timeout")) {
                StringBuilder message = new StringBuilder(
                        sp.getProperty(NNSiniestrosMayoresApiConstants.REOPEN_CLAIMS_FAILED)).append(StringUtils.LF)
                        .append(sp.getProperty(NNSiniestrosMayoresApiConstants.API_TIME_OUT_FAILED));

                // Send emailOperator with error
                emailOperator.enviarMail(
                        new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT))
                                .append(StringUtils.SPACE).append(dossierDB.getDossier().getCodigoST()).toString(),
                        emailOperator.formatMensaje(message.toString(), null));

                // save in NNApiForwarding table (error table)
                new DossierActions().saveInErrorTable(dossierDB.getDossier().getCodigoST(), dossierDB.getRequestNo(),
                        dossierDB.getClaimId(), null, NNSiniestrosMayoresApiConstants.REOPEN_FORWARDING,
                        reopen.toJson());

            } else {
                StringBuilder message = new StringBuilder(
                        sp.getProperty(NNSiniestrosMayoresApiConstants.REOPEN_CLAIMS_FAILED)).append(StringUtils.LF)
                        .append(saveSpecificErrorAndReturnErrorMessage(e));

                // Send emailOperator with error
                emailOperator.enviarMail(
                        new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT))
                                .append(dossierDB.getDossier().getCodigoST()).toString(),
                        emailOperator.formatMensaje(
                                message.toString().concat(sp.getProperty(NNSiniestrosMayoresApiConstants.CONTACT_IT)),
                                null));

                // traces for IT Support
                String request = StringUtils.LF.concat("endpoint: ")
                        .concat(sp.getProperty(NNSiniestrosMayoresApiConstants.URL_BASE_NN_SENIOR_CLAIMS))
                        .concat(NNSiniestrosMayoresApiConstants.POLICIES_ENDPOINT)
                        .concat(NNSiniestrosMayoresApiConstants.BAR).concat(dossierDB.getDossier().getNumPoliza())
                        .concat(NNSiniestrosMayoresApiConstants.CLAIMS_ENDPOINT)
                        .concat(NNSiniestrosMayoresApiConstants.BAR).concat(dossierDB.getClaimId())
                        .concat(NNSiniestrosMayoresApiConstants.STATUS_ENDPOINT).concat(StringUtils.LF).concat("body: ")
                        .concat(StringUtils.LF).concat("no-content");

                // Send emailItSupport with error
                emailItSupport.enviarMail(
                        new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT))
                                .append(StringUtils.SPACE).append(dossierDB.getDossier().getCodigoST()).toString(),
                        emailItSupport.formatMensaje(message.toString().concat(StringUtils.LF), request, e.toString()));

                // save in NNApiForwarding table (error table)
                new DossierActions().saveInErrorTable(dossierDB.getDossier().getCodigoST(), dossierDB.getRequestNo(),
                        dossierDB.getClaimId(), null, NNSiniestrosMayoresApiConstants.REOPEN_FORWARDING,
                        reopen.toJson());
            }
        } catch (NumberFormatException | IOException e) {
            log.error(NNSiniestrosMayoresApiConstants.LOG_MSG_NUMBER_EXCEPTION, e);

            StringBuilder message = new StringBuilder(
                    sp.getProperty(NNSiniestrosMayoresApiConstants.REOPEN_CLAIMS_FAILED)).append(StringUtils.LF)
                    .append(sp.getProperty(NNSiniestrosMayoresApiConstants.GENERIC_ERROR));

            // Send emailOperator with error
            emailOperator.enviarMail(
                    new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT)).append(StringUtils.SPACE)
                            .append(dossierDB.getDossier().getCodigoST()).toString(),
                    message.toString().concat(StringUtils.LF)
                            .concat(sp.getProperty(NNSiniestrosMayoresApiConstants.CONTACT_IT)));

            // Send emailItSupport with error
            emailItSupport.enviarMail(
                    new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT)).append(StringUtils.SPACE)
                            .append(dossierDB.getDossier().getCodigoST()).toString(),
                    emailItSupport
                            .formatMensaje(message.toString().concat(StringUtils.LF),
                                    e.toString().concat(StringUtils.LF)
                                            .concat(NNSiniestrosMayoresApiConstants.API_RETURN_DATA))
                            .concat(StringUtils.LF).concat("no-content"));

            // save in NNApiForwarding table (error table)
            new DossierActions().saveInErrorTable(dossierDB.getDossier().getCodigoST(), dossierDB.getRequestNo(),
                    dossierDB.getClaimId(), null, NNSiniestrosMayoresApiConstants.REOPEN_FORWARDING,
                    reopen.toJson());
        } catch (SQLException | ClassNotFoundException e) {
            log.error(NNSiniestrosMayoresApiConstants.LOG_MSG_SQL_DOSSIER_TABLE_ERROR, e);

            StringBuilder message = new StringBuilder(
                    sp.getProperty(NNSiniestrosMayoresApiConstants.REOPEN_CLAIMS_FAILED)).append(StringUtils.LF)
                    .append(sp.getProperty(NNSiniestrosMayoresApiConstants.BD_CONNECTION_FAILED));

            // Send emailOperator with error
            emailOperator.enviarMail(
                    new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT)).append(StringUtils.SPACE)
                            .append(dossierDB.getDossier().getCodigoST()).toString(),
                    message.toString().concat(StringUtils.LF)
                            .concat(sp.getProperty(NNSiniestrosMayoresApiConstants.CONTACT_IT)));

            // Send emailItSupport with error
            emailItSupport.enviarMail(
                    new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT)).append(StringUtils.SPACE)
                            .append(dossierDB.getDossier().getCodigoST()).toString(),
                    emailItSupport
                            .formatMensaje(message.toString().concat(StringUtils.LF),
                                    e.toString()));

            // save in NNApiForwarding table (error table)
            new DossierActions().saveInErrorTable(dossierDB.getDossier().getCodigoST(), dossierDB.getRequestNo(),
                    dossierDB.getClaimId(), null, NNSiniestrosMayoresApiConstants.REOPEN_FORWARDING,
                    reopen.toJson());
        }

        return isOk;
    }

    /**
     * Modify Request
     * 
     * @return boolean
     */
    public boolean modifyRequestAction() {
        boolean isOk = false;
           log.info("Sending modify_request_action for codigosSt: ",
                    dossierDB.getDossier().getCodigoST());
        ContractModifyRequest contractModifyRequest = new ContractModifyRequest();

        Question question = new Question();
        question.setId("QREOPREA300200");
        question.setAnswer("NEW_DOCUMENTATION");

        contractModifyRequest.addQuestionsItem(question);

        // send notification to NN
        isOk = sendModifyRequest(contractModifyRequest);
        return isOk;
    }

    public void forwardingModifyRequestAction(NNApiForwardingObject nnApiForwardingObject) {
        Gson g = new Gson();
        ContractModifyRequest contractModifyRequest = null;

        try {
            contractModifyRequest = g.fromJson(nnApiForwardingObject.getForwardingObject(),
                    ContractModifyRequest.class);
        } catch (Exception e) {
            log.error(NNSiniestrosMayoresApiConstants.LOG_MSG_JSON_TRANSFORM_ERROR, e);
        }

        if (contractModifyRequest != null) {

            // send reject to NN
            sendModifyRequest(contractModifyRequest);
        } else {
            StringBuilder message = new StringBuilder(
                    sp.getProperty(NNSiniestrosMayoresApiConstants.MODIFY_REQUEST_FAILED))
                    .append(sp.getProperty(NNSiniestrosMayoresApiConstants.FORWARDING_STANDARD_ERROR))
                    .append(StringUtils.LF).append(NNSiniestrosMayoresApiConstants.FORWARDING_MODIFY_REQUEST_ERROR);

            emailItSupport.enviarMail(
                    new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT)).append(StringUtils.SPACE)
                            .append(dossierDB.getDossier().getCodigoST()).toString(),
                    emailItSupport.formatMensaje(message.toString(), ""));
        }
    }

    /**
     * Send Modified Request
     * 
     * @param contractModifyRequest
     * @return boolean
     */
    private boolean sendModifyRequest(ContractModifyRequest contractModifyRequest) {
        boolean isOk = false;
        String requetsNo = null;
        try {

            NNSeniorClaimsApi nnSeniorClaimsApi = new NNSeniorClaimsApi();
            
            // get current requestNo from dossier
            DossierDB dossierFromDb = dbUtils.getDossierById(dossierDB.getDossier().getCodigoST());  
            requetsNo = dossierFromDb.getRequestNo();

            // save in file the request
            new DossierActions().saveRequest(contractModifyRequest.toJson(), dossierDB.getDossier().getCodigoST(),
                    sp.getProperty(NNSiniestrosMayoresApiConstants.REOPEN_CLAIM_FILE_NAME),
                    sp.getProperty(NNSiniestrosMayoresApiConstants.URL_BASE_NN_SENIOR_CLAIMS)
                            .concat(NNSiniestrosMayoresApiConstants.POLICIES_ENDPOINT)
                            .concat(NNSiniestrosMayoresApiConstants.BAR).concat(dossierDB.getDossier().getNumPoliza())
                            .concat(NNSiniestrosMayoresApiConstants.CLAIMS_ENDPOINT)
                            .concat(NNSiniestrosMayoresApiConstants.BAR).concat(dossierDB.getClaimId())
                            .concat(NNSiniestrosMayoresApiConstants.BAR)
                            .concat(NNSiniestrosMayoresApiConstants.REQUESTS_ENDPOINT)
                            .concat(NNSiniestrosMayoresApiConstants.BAR).concat(requetsNo)
                            .concat(NNSiniestrosMayoresApiConstants.MODIFY_REQUEST_ENDPOINT));

                          
            ApiResponseModel<Void> reopenClaim = nnSeniorClaimsApi.modifyRequest(dossierDB.getDossier().getNumPoliza(),
                    Long.valueOf(dossierDB.getClaimId()), Integer.valueOf(requetsNo),
                    contractModifyRequest);

            // save in file the response
            new DossierActions().saveResponse(NNSiniestrosMayoresApiConstants.HTTP_RESPONSE_CODE
                    .concat(String.valueOf(reopenClaim.getStatusCode()))
                    .concat(NNSiniestrosMayoresApiConstants.BREAK_LINE)
                    .concat(NNSiniestrosMayoresApiConstants.HTTP_RESPONSE_BODY)
                    .concat("no-content")
                    .concat(NNSiniestrosMayoresApiConstants.BREAK_LINE)
                    .concat(NNSiniestrosMayoresApiConstants.HTTP_RESPONSE_HEADERS).concat(reopenClaim.getHeaders()),
                    dossierDB.getDossier().getCodigoST(),
                    sp.getProperty(NNSiniestrosMayoresApiConstants.REOPEN_CLAIM_FILE_NAME));

            // send mail
            emailOperator.enviarMail(
                    new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT)).append(StringUtils.SPACE)
                            .append(dossierDB.getDossier().getCodigoST()).toString(),
                    sp.getProperty(NNSiniestrosMayoresApiConstants.REOPEN_CLAIMS_SUCCESS));

            isOk = true;
        }catch (SQLException | ClassNotFoundException e){
                log.error("Error trying to get or insert dossier with id {} in the database: {}", dossierDB.getDossier().getCodigoST(), e);
        } catch (AccessTokenException e) {
            log.error(NNSiniestrosMayoresApiConstants.ACCESS_TOKEN_ERROR, e);

            StringBuilder message = new StringBuilder(
                    sp.getProperty(NNSiniestrosMayoresApiConstants.MODIFY_REQUEST_FAILED)).append(StringUtils.LF)
                    .append(sp.getProperty(NNSiniestrosMayoresApiConstants.TOKEN_NN_FAILED));

            // Send emailOperator with error
            emailOperator.enviarMail(
                    new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT)).append(StringUtils.SPACE)
                            .append(dossierDB.getDossier().getCodigoST()).toString(),
                    emailOperator.formatMensaje(message.toString().concat(StringUtils.LF)
                            .concat(sp.getProperty(NNSiniestrosMayoresApiConstants.CONTACT_IT)), null));

            // Send emailItSupport with error
            emailItSupport.enviarMail(
                    new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT)).append(StringUtils.SPACE)
                            .append(dossierDB.getDossier().getCodigoST()).toString(),
                    emailItSupport.formatMensaje(message.toString().concat(StringUtils.LF), e.toString()));
            // not NN api response yet
        } catch (ApiException e) {
            log.error(NNSiniestrosMayoresApiConstants.NATIONALE_NEDERLANDEN_API_ERROR, "claim",
                    dossierDB.getDossier().getCodigoST(), e);

            // save in file the response
            new DossierActions().saveResponse(e.toString(), dossierDB.getDossier().getCodigoST(),
                    sp.getProperty(NNSiniestrosMayoresApiConstants.MODIFY_REQUEST_FILE_NAME));

            if (e.getMessage().contains("java.net.SocketTimeoutException: timeout")) {
                StringBuilder message = new StringBuilder(
                        sp.getProperty(NNSiniestrosMayoresApiConstants.MODIFY_REQUEST_FAILED)).append(StringUtils.LF)
                        .append(sp.getProperty(NNSiniestrosMayoresApiConstants.API_TIME_OUT_FAILED));

                // Send emailOperator with error
                emailOperator.enviarMail(
                        new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT))
                                .append(StringUtils.SPACE).append(dossierDB.getDossier().getCodigoST()).toString(),
                        emailOperator.formatMensaje(message.toString(), null));

                // save in NNApiForwarding table (error table)
                new DossierActions().saveInErrorTable(dossierDB.getDossier().getCodigoST(), requetsNo,
                        dossierDB.getClaimId(), null, NNSiniestrosMayoresApiConstants.MODIFY_REQUEST_FORWARDING,
                        contractModifyRequest.toJson());

            } else {
                StringBuilder message = new StringBuilder(
                        sp.getProperty(NNSiniestrosMayoresApiConstants.MODIFY_REQUEST_FAILED)).append(StringUtils.LF)
                        .append(saveSpecificErrorAndReturnErrorMessage(e));

                // Send emailOperator with error
                emailOperator.enviarMail(
                        new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT))
                                .append(dossierDB.getDossier().getCodigoST()).toString(),
                        emailOperator.formatMensaje(
                                message.toString().concat(sp.getProperty(NNSiniestrosMayoresApiConstants.CONTACT_IT)),
                                null));

                // traces for IT Support
                String request = StringUtils.LF.concat("endpoint: ")
                        .concat(sp.getProperty(NNSiniestrosMayoresApiConstants.URL_BASE_NN_SENIOR_CLAIMS))
                        .concat(NNSiniestrosMayoresApiConstants.POLICIES_ENDPOINT)
                        .concat(NNSiniestrosMayoresApiConstants.BAR).concat(dossierDB.getDossier().getNumPoliza())
                        .concat(NNSiniestrosMayoresApiConstants.CLAIMS_ENDPOINT)
                        .concat(NNSiniestrosMayoresApiConstants.BAR).concat(dossierDB.getClaimId())
                        .concat(NNSiniestrosMayoresApiConstants.BAR)
                        .concat(NNSiniestrosMayoresApiConstants.REQUESTS_ENDPOINT)
                        .concat(NNSiniestrosMayoresApiConstants.BAR).concat(requetsNo)
                        .concat(NNSiniestrosMayoresApiConstants.MODIFY_REQUEST_ENDPOINT)
                        .concat(StringUtils.LF).concat("body: ")
                        .concat(StringUtils.LF).concat("no-content");

                // Send emailItSupport with error
                emailItSupport.enviarMail(
                        new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT))
                                .append(StringUtils.SPACE).append(dossierDB.getDossier().getCodigoST()).toString(),
                        emailItSupport.formatMensaje(message.toString().concat(StringUtils.LF), request, e.toString()));

                // save in NNApiForwarding table (error table)
                new DossierActions().saveInErrorTable(dossierDB.getDossier().getCodigoST(), requetsNo,
                        dossierDB.getClaimId(), null, NNSiniestrosMayoresApiConstants.MODIFY_REQUEST_FORWARDING,
                        contractModifyRequest.toJson());
            }
        } catch (NumberFormatException e) {
            log.error(NNSiniestrosMayoresApiConstants.LOG_MSG_NUMBER_EXCEPTION, e);

            StringBuilder message = new StringBuilder(
                    sp.getProperty(NNSiniestrosMayoresApiConstants.MODIFY_REQUEST_FAILED)).append(StringUtils.LF)
                    .append(sp.getProperty(NNSiniestrosMayoresApiConstants.GENERIC_ERROR));

            // Send emailOperator with error
            emailOperator.enviarMail(
                    new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT)).append(StringUtils.SPACE)
                            .append(dossierDB.getDossier().getCodigoST()).toString(),
                    message.toString().concat(StringUtils.LF)
                            .concat(sp.getProperty(NNSiniestrosMayoresApiConstants.CONTACT_IT)));

            // Send emailItSupport with error
            emailItSupport.enviarMail(
                    new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT)).append(StringUtils.SPACE)
                            .append(dossierDB.getDossier().getCodigoST()).toString(),
                    emailItSupport
                            .formatMensaje(message.toString().concat(StringUtils.LF),
                                    e.toString().concat(StringUtils.LF)
                                            .concat(NNSiniestrosMayoresApiConstants.API_RETURN_DATA))
                            .concat(StringUtils.LF).concat("no-content"));

            // save in NNApiForwarding table (error table)
            new DossierActions().saveInErrorTable(dossierDB.getDossier().getCodigoST(),requetsNo,
                    dossierDB.getClaimId(), null, NNSiniestrosMayoresApiConstants.MODIFY_REQUEST_FORWARDING,
                    contractModifyRequest.toJson());
        }

        return isOk;
    }

    /**
     * Process dossiers to close.
     * 
     * Method that processes the files that are sent to close NN
     */
    public boolean processDossiersToClose() {
        boolean isOk = false;

        // send notification to NN
        isOk = sendCloseClaim();

        return isOk;
    }

    /**
     * Forwarding close claim action.
     *
     * @param nnApiForwardingObject the nn api forwarding object
     */
    public void forwardingCloseClaimAction() {
        if (dossierDB.getClaimId() != null) {

            // send reject to NN
            sendCloseClaim();
        } else {
            StringBuilder message = new StringBuilder(
                    sp.getProperty(NNSiniestrosMayoresApiConstants.CLOSE_CLAIMS_FAILED))
                    .append(sp.getProperty(NNSiniestrosMayoresApiConstants.FORWARDING_STANDARD_ERROR))
                    .append(StringUtils.LF).append(NNSiniestrosMayoresApiConstants.FORWARDING_REJECTION_CLAIM_ERROR);

            emailItSupport.enviarMail(
                    new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT)).append(StringUtils.SPACE)
                            .append(dossierDB.getDossier().getCodigoST()).toString(),
                    emailItSupport.formatMensaje(message.toString(), ""));
        }
    } 

    /**
     * Send close claim.
     *
     * @param reopen the policy no
     * @return true, if successful
     */
    private boolean sendCloseClaim() {
        boolean isOk = false;
        try {

            NNSeniorClaimsApi nnSeniorClaimsApi = new NNSeniorClaimsApi();

            // save in file the request
            new DossierActions().saveRequest(null, dossierDB.getDossier().getCodigoST(),
                    sp.getProperty(NNSiniestrosMayoresApiConstants.CLOSE_CLAIM_FILE_NAME),
                    sp.getProperty(NNSiniestrosMayoresApiConstants.URL_BASE_NN_SENIOR_CLAIMS)
                            .concat(NNSiniestrosMayoresApiConstants.POLICIES_ENDPOINT)
                            .concat(NNSiniestrosMayoresApiConstants.BAR).concat(dossierDB.getDossier().getNumPoliza())
                            .concat(NNSiniestrosMayoresApiConstants.CLAIMS_ENDPOINT)
                            .concat(NNSiniestrosMayoresApiConstants.BAR).concat(dossierDB.getClaimId())
                            .concat(NNSiniestrosMayoresApiConstants.REQUESTS_ENDPOINT)
                            .concat(NNSiniestrosMayoresApiConstants.BAR).concat(dossierDB.getRequestNo())
                            .concat(NNSiniestrosMayoresApiConstants.CLOSE_ENDPOINT));

            ApiResponseModel<String> closeClaim = nnSeniorClaimsApi.closeClaim(
                    dossierDB.getDossier().getNumPoliza(),
                    Long.valueOf(dossierDB.getClaimId()), Integer.valueOf(dossierDB.getRequestNo()));

            // save in file the response
            new DossierActions().saveResponse(NNSiniestrosMayoresApiConstants.HTTP_RESPONSE_CODE
                    .concat(String.valueOf(closeClaim.getStatusCode()))
                    .concat(NNSiniestrosMayoresApiConstants.BREAK_LINE)
                    .concat(NNSiniestrosMayoresApiConstants.HTTP_RESPONSE_BODY)
                    .concat("no-content")
                    .concat(NNSiniestrosMayoresApiConstants.BREAK_LINE)
                    .concat(NNSiniestrosMayoresApiConstants.HTTP_RESPONSE_HEADERS).concat(closeClaim.getHeaders()),
                    dossierDB.getDossier().getCodigoST(),
                    sp.getProperty(NNSiniestrosMayoresApiConstants.CLOSE_CLAIM_FILE_NAME));

            // update database
            dbUtils.updateDossier(null, null, null, dossierDB.getDossier(), null, false,
                    null,
                    dossierDB.getDossier().getCodigoST());
            log.info(NNSiniestrosMayoresApiConstants.LOG_MSG_DOSSIER_HAS_BEEN_UPDATED,
                    dossierDB.getDossier().getCodigoST());

            // send mail
            emailOperator.enviarMail(
                    new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT)).append(StringUtils.SPACE)
                            .append(dossierDB.getDossier().getCodigoST()).toString(),
                    sp.getProperty(NNSiniestrosMayoresApiConstants.CLOSE_CLAIMS_SUCCESS));

            isOk = true;
        } catch (AccessTokenException e) {
            log.error(NNSiniestrosMayoresApiConstants.ACCESS_TOKEN_ERROR, e);

            StringBuilder message = new StringBuilder(
                    sp.getProperty(NNSiniestrosMayoresApiConstants.CLOSE_CLAIMS_FAILED)).append(StringUtils.LF)
                    .append(sp.getProperty(NNSiniestrosMayoresApiConstants.TOKEN_NN_FAILED));

            // Send emailOperator with error
            emailOperator.enviarMail(
                    new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT)).append(StringUtils.SPACE)
                            .append(dossierDB.getDossier().getCodigoST()).toString(),
                    emailOperator.formatMensaje(message.toString().concat(StringUtils.LF)
                            .concat(sp.getProperty(NNSiniestrosMayoresApiConstants.CONTACT_IT)), null));

            // Send emailItSupport with error
            emailItSupport.enviarMail(
                    new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT)).append(StringUtils.SPACE)
                            .append(dossierDB.getDossier().getCodigoST()).toString(),
                    emailItSupport.formatMensaje(message.toString().concat(StringUtils.LF), e.toString()));
            // not NN api response yet
        } catch (ApiException e) {
            log.error(NNSiniestrosMayoresApiConstants.NATIONALE_NEDERLANDEN_API_ERROR, "claim",
                    dossierDB.getDossier().getCodigoST(), e);

            // save in file the response
            new DossierActions().saveResponse(e.toString(), dossierDB.getDossier().getCodigoST(),
                    sp.getProperty(NNSiniestrosMayoresApiConstants.CLOSE_CLAIM_FILE_NAME));

            if (e.getMessage().contains("java.net.SocketTimeoutException: timeout")) {
                StringBuilder message = new StringBuilder(
                        sp.getProperty(NNSiniestrosMayoresApiConstants.CLOSE_CLAIMS_FAILED)).append(StringUtils.LF)
                        .append(sp.getProperty(NNSiniestrosMayoresApiConstants.API_TIME_OUT_FAILED));

                // Send emailOperator with error
                emailOperator.enviarMail(
                        new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT))
                                .append(StringUtils.SPACE).append(dossierDB.getDossier().getCodigoST()).toString(),
                        emailOperator.formatMensaje(message.toString(), null));

                // save in NNApiForwarding table (error table)
                new DossierActions().saveInErrorTable(dossierDB.getDossier().getCodigoST(), dossierDB.getRequestNo(),
                        dossierDB.getClaimId(), null, NNSiniestrosMayoresApiConstants.CLOSE_FORWARDING, null);

            } else {
                StringBuilder message = new StringBuilder(
                        sp.getProperty(NNSiniestrosMayoresApiConstants.CLOSE_CLAIMS_FAILED)).append(StringUtils.LF)
                        .append(saveSpecificErrorAndReturnErrorMessage(e));

                // Send emailOperator with error
                emailOperator.enviarMail(
                        new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT))
                                .append(dossierDB.getDossier().getCodigoST()).toString(),
                        emailOperator.formatMensaje(
                                message.toString().concat(sp.getProperty(NNSiniestrosMayoresApiConstants.CONTACT_IT)),
                                null));

                // traces for IT Support
                String request = StringUtils.LF.concat("endpoint: ")
                        .concat(sp.getProperty(NNSiniestrosMayoresApiConstants.URL_BASE_NN_SENIOR_CLAIMS))
                        .concat(NNSiniestrosMayoresApiConstants.POLICIES_ENDPOINT)
                        .concat(NNSiniestrosMayoresApiConstants.BAR).concat(dossierDB.getDossier().getNumPoliza())
                        .concat(NNSiniestrosMayoresApiConstants.CLAIMS_ENDPOINT)
                        .concat(NNSiniestrosMayoresApiConstants.BAR).concat(dossierDB.getClaimId())
                        .concat(NNSiniestrosMayoresApiConstants.REQUESTS_ENDPOINT)
                        .concat(NNSiniestrosMayoresApiConstants.BAR).concat(dossierDB.getRequestNo())
                        .concat(NNSiniestrosMayoresApiConstants.CLOSE_ENDPOINT)
                        .concat(StringUtils.LF).concat("body: ")
                        .concat(StringUtils.LF).concat("no-content");

                        

                // Send emailItSupport with error
                emailItSupport.enviarMail(
                        new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT))
                                .append(StringUtils.SPACE).append(dossierDB.getDossier().getCodigoST()).toString(),
                        emailItSupport.formatMensaje(message.toString().concat(StringUtils.LF), request, e.toString()));

                // save in NNApiForwarding table (error table)
                new DossierActions().saveInErrorTable(dossierDB.getDossier().getCodigoST(), dossierDB.getRequestNo(),
                        dossierDB.getClaimId(), null, NNSiniestrosMayoresApiConstants.CLOSE_FORWARDING,null);
            }
        } catch (NumberFormatException e) {
            log.error(NNSiniestrosMayoresApiConstants.LOG_MSG_NUMBER_EXCEPTION, e);

            StringBuilder message = new StringBuilder(
                    sp.getProperty(NNSiniestrosMayoresApiConstants.CLOSE_CLAIMS_FAILED)).append(StringUtils.LF)
                    .append(sp.getProperty(NNSiniestrosMayoresApiConstants.GENERIC_ERROR));

            // Send emailOperator with error
            emailOperator.enviarMail(
                    new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT)).append(StringUtils.SPACE)
                            .append(dossierDB.getDossier().getCodigoST()).toString(),
                    message.toString().concat(StringUtils.LF)
                            .concat(sp.getProperty(NNSiniestrosMayoresApiConstants.CONTACT_IT)));

            // Send emailItSupport with error
            emailItSupport.enviarMail(
                    new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT)).append(StringUtils.SPACE)
                            .append(dossierDB.getDossier().getCodigoST()).toString(),
                    emailItSupport
                            .formatMensaje(message.toString().concat(StringUtils.LF),
                                    e.toString().concat(StringUtils.LF)
                                            .concat(NNSiniestrosMayoresApiConstants.API_RETURN_DATA))
                            .concat(StringUtils.LF).concat("no-content"));

            // save in NNApiForwarding table (error table)
            new DossierActions().saveInErrorTable(dossierDB.getDossier().getCodigoST(), dossierDB.getRequestNo(),
                    dossierDB.getClaimId(), null, NNSiniestrosMayoresApiConstants.CLOSE_FORWARDING,null);
        } catch (SQLException | ClassNotFoundException e) {
            log.error(NNSiniestrosMayoresApiConstants.LOG_MSG_SQL_DOSSIER_TABLE_ERROR, e);

            StringBuilder message = new StringBuilder(
                    sp.getProperty(NNSiniestrosMayoresApiConstants.CLOSE_CLAIMS_FAILED)).append(StringUtils.LF)
                    .append(sp.getProperty(NNSiniestrosMayoresApiConstants.BD_CONNECTION_FAILED));

            // Send emailOperator with error
            emailOperator.enviarMail(
                    new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT)).append(StringUtils.SPACE)
                            .append(dossierDB.getDossier().getCodigoST()).toString(),
                    message.toString().concat(StringUtils.LF)
                            .concat(sp.getProperty(NNSiniestrosMayoresApiConstants.CONTACT_IT)));

            // Send emailItSupport with error
            emailItSupport.enviarMail(
                    new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT)).append(StringUtils.SPACE)
                            .append(dossierDB.getDossier().getCodigoST()).toString(),
                    emailItSupport
                            .formatMensaje(message.toString().concat(StringUtils.LF),
                                    e.toString()));

            // save in NNApiForwarding table (error table)
            new DossierActions().saveInErrorTable(dossierDB.getDossier().getCodigoST(), dossierDB.getRequestNo(),
                    dossierDB.getClaimId(), null, NNSiniestrosMayoresApiConstants.CLOSE_FORWARDING,null);
        }

        return isOk;
    }

    /**
     * Validte dossier.
     *
     * @param dossier the dossier
     * @return true, if successful
     */
    private boolean validateDossier(Expediente dossier) {
        boolean dossierValid = true;

        if (dossier.getCandidato().getNumeroDocumento() == null) {
            dossierValid = false;
            log.error(NNSiniestrosMayoresApiConstants.LOG_MSG_VALIDATE_DOSSIER_ERROR, "The dni of dossier ",
                    dossierDB.getDossier().getCodigoST());
            emailOperator.enviarMail(
                    new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT)).append(StringUtils.SPACE)
                            .append(dossierDB.getDossier().getCodigoST()).toString(),
                    emailOperator.formatMensaje(sp.getProperty(NNSiniestrosMayoresApiConstants.DOSSIER_WITHOUT_STCODE),
                            "", ""));
        }
        if (dossier.getListaSiniestros(0).getDescripcion() == null) {
            dossierValid = false;
            log.error(NNSiniestrosMayoresApiConstants.LOG_MSG_VALIDATE_DOSSIER_ERROR, "The description of dossier ",
                    dossierDB.getDossier().getCodigoST());
            emailOperator.enviarMail(
                    new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT)).append(StringUtils.SPACE)
                            .append(dossierDB.getDossier().getCodigoST()).toString(),
                    emailOperator.formatMensaje(
                            sp.getProperty(NNSiniestrosMayoresApiConstants.DOSSIER_WITHOUT_DESCRIPTION), "", ""));
        }

        try {
            if (dossierDB.getDossier().getListaSiniestros(0).getCodigoCie() == null
                    || dossierDB.getDossier().getListaSiniestros(0).getCodigoCie().getCodigoCie() == null) {
                dossierValid = false;
                log.error(NNSiniestrosMayoresApiConstants.LOG_MSG_VALIDATE_DOSSIER_ERROR, "The Cie code of dossier ",
                        dossierDB.getDossier().getCodigoST());
                emailOperator.enviarMail(
                        new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT))
                                .append(dossierDB.getDossier().getCodigoST()).toString(),
                        emailOperator.formatMensaje(
                                sp.getProperty(NNSiniestrosMayoresApiConstants.DOSSIER_WITHOUT_CIECODE), "", ""));
            }
        } catch (NullPointerException e) {
            dossierValid = false;
            log.error(NNSiniestrosMayoresApiConstants.LOG_MSG_VALIDATE_DOSSIER_ERROR, "The Cie code of dossier ",
                    dossierDB.getDossier().getCodigoST());
            emailOperator.enviarMail(
                    new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT)).append(StringUtils.SPACE)
                            .append(dossierDB.getDossier().getCodigoST()).toString(),
                    emailOperator.formatMensaje(sp.getProperty(NNSiniestrosMayoresApiConstants.DOSSIER_WITHOUT_CIECODE),
                            "", ""));

        }

        if (dossierDB.getDossier().getListaSiniestros(0).getFechaOcurrencia() == null) {
            dossierValid = false;
            log.error(NNSiniestrosMayoresApiConstants.LOG_MSG_VALIDATE_DOSSIER_ERROR, "The occurrence date of dossier ",
                    dossierDB.getDossier().getCodigoST());
            emailOperator.enviarMail(
                    new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT)).append(StringUtils.SPACE)
                            .append(dossierDB.getDossier().getCodigoST()).toString(),
                    emailOperator.formatMensaje(
                            sp.getProperty(NNSiniestrosMayoresApiConstants.DOSSIER_WITHOUT_OCCURRENCE_DATE), "", ""));

        }
        if (dossierDB.getDossier().getNumPoliza() == null) {
            dossierValid = false;
            log.error(NNSiniestrosMayoresApiConstants.LOG_MSG_VALIDATE_DOSSIER_ERROR, "The policy number of dossier ",
                    dossierDB.getDossier().getCodigoST());
            emailOperator.enviarMail(
                    new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT)).append(StringUtils.SPACE)
                            .append(dossierDB.getDossier().getCodigoST()).toString(),
                    emailOperator.formatMensaje(
                            sp.getProperty(NNSiniestrosMayoresApiConstants.DOSSIER_WITHOUT_POLICY_NUMBER), "", ""));

        }

        return dossierValid;
    }

    /**
     * Save specific error and return error message.
     *
     * @param e the e
     * @return the string
     */
    private String saveSpecificErrorAndReturnErrorMessage(ApiException e) {
        String emailMessage = null;

        if (e.getMessage().contains("Claim with the same number already exists!")) {
            emailMessage = sp.getProperty(NNSiniestrosMayoresApiConstants.CLAIM_DOSSIER_NOTIFICATED_PREVIOUSLY);
        } else if (e.getMessage().contains("The operation is not allowed due to unfulfilled eligibility checks")) {
            emailMessage = sp.getProperty(NNSiniestrosMayoresApiConstants.CLAIM_UNFULFILLED_ELIGIBILITY_CHECKS);
        } else if (e.getMessage().contains("There is already a claim for this policy on the same event date")) {
            emailMessage = sp.getProperty(NNSiniestrosMayoresApiConstants.CLAIM_SAME_EVENT_DATE);
        } else {
            emailMessage = sp.getProperty(NNSiniestrosMayoresApiConstants.APINN_ERROR);
        }
        return emailMessage;
    }
}
