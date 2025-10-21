package com.velogica.batch.nnsiniestrosmayoresapi.businesslogic;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import com.velogica.batch.nnsiniestrosmayoresapi.config.SingletonProperties;
import com.velogica.batch.nnsiniestrosmayoresapi.constants.NNSiniestrosMayoresApiConstants;
import com.velogica.batch.nnsiniestrosmayoresapi.enums.TypeDossierAction;
import com.velogica.batch.nnsiniestrosmayoresapi.exceptions.ApiSeniorException;
import com.velogica.batch.nnsiniestrosmayoresapi.models.DossierDB;
import com.velogica.batch.nnsiniestrosmayoresapi.models.NNApiForwardingObject;
import com.velogica.batch.nnsiniestrosmayoresapi.thirdpartyservices.NNSeniorApi;
import com.velogica.batch.nnsiniestrosmayoresapi.utils.DataBaseUtils;
import com.velogica.batch.nnsiniestrosmayoresapi.utils.FileUtils;
import com.velogica.client.nn_senior.model.ThirdPartiesPolicyItemResponse;

import lombok.Setter;
import lombok.extern.slf4j.Slf4j;

/**
 * Sets the nn api data.
 */
@Setter

/** The Constant log. */
@Slf4j

/**
 * Dossier actions class
 * 
 * Class for processing dossier actions
 */
public class DossierActions {
    /** Table dossier retrieved from DB. */
    private DossierDB dossierDB;

    /** Actions to be implemented for the dossier. */
    private List<TypeDossierAction> actions;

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
     * Constructor.
     */
    public DossierActions() {

        try {
            dbUtils = new DataBaseUtils();
        } catch (Exception e) {
            log.error("Error loading database", e);
        }
        // load properties
        sp = SingletonProperties.getInstance();

        emailOperator = new NNSendEmails(sp.getProperty("port"), sp.getProperty("host"), sp.getProperty("from"),
                sp.getProperty("toOperator"), sp.getProperty("ccOperator"), sp.getProperty("user"),
                sp.getProperty("password"));

        emailItSupport = new NNSendEmails(sp.getProperty("port"), sp.getProperty("host"), sp.getProperty("from"),
                sp.getProperty("toItSupport"), sp.getProperty("ccItSupport"), sp.getProperty("user"),
                sp.getProperty("password"));
    }

    /**
     * Execute actions.
     */
    public void executeActions() {

        // It is checked that actions does not null or blank before continue with
        // business logic
        if (CollectionUtils.isNotEmpty(this.actions)) {
            // load NN api data
            nnApiData = getNNApiData();

            if (nnApiData != null) {
                for (TypeDossierAction typeDossierAction : this.actions) {
                    if (!executeAction(typeDossierAction)) {
                        return;
                    }
                }

            }
        }
    }

    /**
     * Execute actions.
     *
     * @param nnApiForwardingObject the nn api forwarding object
     */
    public void executeActions(NNApiForwardingObject nnApiForwardingObject) {
        dossierDB = nnApiForwardingObject.getDossierDB();

        switch (nnApiForwardingObject.getAction()) {
            case NNSiniestrosMayoresApiConstants.NOTIFICATION_FORWARDING:
                // Register claim
                new ClaimProcess(dossierDB, sp, dbUtils, emailOperator, emailItSupport, nnApiData)
                        .forwardingNotificationClaimAction(nnApiForwardingObject);
                break;
            case NNSiniestrosMayoresApiConstants.INITIAL_ACCEPTANCE_FORWARDING:
                // acceptance claim
                new ClaimProcess(dossierDB, sp, dbUtils, emailOperator, emailItSupport, nnApiData)
                        .forwardingAcceptClaimAction(nnApiForwardingObject);
                break;

            case NNSiniestrosMayoresApiConstants.INITIAL_REJECTION_FORWARDING:
                // Rejection claim
                new ClaimProcess(dossierDB, sp, dbUtils, emailOperator, emailItSupport, nnApiData)
                        .forwardingRejectionClaimAction(nnApiForwardingObject);
                break;

            case NNSiniestrosMayoresApiConstants.REOPEN_FORWARDING:
                // Reopen claim
                new ClaimProcess(dossierDB, sp, dbUtils, emailOperator, emailItSupport, nnApiData)
                        .forwardingReopenClaimAction(nnApiForwardingObject);
                break;

            case NNSiniestrosMayoresApiConstants.MODIFY_REQUEST_FORWARDING:
                // modify request
                new ClaimProcess(dossierDB, sp, dbUtils, emailOperator, emailItSupport, nnApiData)
                        .forwardingModifyRequestAction(nnApiForwardingObject);
                break;

            case NNSiniestrosMayoresApiConstants.INSERT_OBJECT_FORWARDING:
                // Insert object
                new ObjectProcess(dossierDB, sp, dbUtils, emailOperator, emailItSupport, nnApiData)
                        .forwardingInsertObjectAction(nnApiForwardingObject, false);
                break;
            case NNSiniestrosMayoresApiConstants.INSERT_OBJECT_DUMMY_FORWARDING:
                // Insert object
                new ObjectProcess(dossierDB, sp, dbUtils, emailOperator, emailItSupport, nnApiData)
                        .forwardingInsertObjectAction(nnApiForwardingObject, true);
                break;

            case NNSiniestrosMayoresApiConstants.MODIFY_OBJECT_FORWARDING:
                // Modify object
                new ObjectProcess(dossierDB, sp, dbUtils, emailOperator, emailItSupport, nnApiData)
                        .forwardingModifyObjectAction(nnApiForwardingObject);
                break;

            case NNSiniestrosMayoresApiConstants.INSERT_PARTICIPANT_FORWARDING:
                // Insert participant
                new ParticipantProcess(dossierDB, sp, dbUtils, emailOperator, emailItSupport, nnApiData)
                        .forwardingInsertParticipantAction(nnApiForwardingObject);
                break;

            case NNSiniestrosMayoresApiConstants.CANCEL_OBJECT_FORWARDING:
                // Cancel object action
                new ObjectProcess(dossierDB, sp, dbUtils, emailOperator, emailItSupport, nnApiData)
                        .forwardingCancelObject(nnApiForwardingObject);
                break;

            case NNSiniestrosMayoresApiConstants.EVALUATION_ACCEPTANCE_FORWARDING:
                // evaluation claim action
                new EvaluationProcess(dossierDB, sp, dbUtils, emailOperator, emailItSupport, nnApiData)
                        .forwardingEvaluationAcceptanceAction(nnApiForwardingObject);
                break;
            case NNSiniestrosMayoresApiConstants.CLOSE_FORWARDING:
                new ClaimProcess(dossierDB, sp, dbUtils, emailOperator, emailItSupport, nnApiData)
                    .forwardingCloseClaimAction();
            default:
                break;
        }

    }

    /**
     * Execute action.
     *
     * @param typeDossierAction the type dossier action
     * @return true, if successful
     */
    private boolean executeAction(TypeDossierAction typeDossierAction) {
        boolean isOk = true;
        switch (typeDossierAction) {
            case NOTIFICATION:
                // Register claim
                isOk = new ClaimProcess(dossierDB, sp, dbUtils, emailOperator, emailItSupport, nnApiData)
                        .notificationClaimAction();
                break;

            case INITIAL_ACCEPTANCE:
                // acceptance claim
                isOk = new ClaimProcess(dossierDB, sp, dbUtils, emailOperator, emailItSupport, nnApiData)
                        .acceptClaimAction();
                break;

            case INSERT_OBJECT:
                // Insert object
                log.info(
                    NNSiniestrosMayoresApiConstants.INSERT_OBJECT_ACTION + " sent to NN for codigo ST {}", dossierDB.getDossier().getCodigoST());
                isOk = new ObjectProcess(dossierDB, sp, dbUtils, emailOperator, emailItSupport, nnApiData)
                        .insertObjectAction(false);
                break;

            case MODIFY_OBJECT:
                // Modify object
                new ObjectProcess(dossierDB, sp, dbUtils, emailOperator, emailItSupport, nnApiData)
                        .modifyObjectAction();
                break;

            case INSERT_DUMMY_OBJECT:
                // Insert dummy object
                isOk = new ObjectProcess(dossierDB, sp, dbUtils, emailOperator, emailItSupport, nnApiData)
                        .insertObjectAction(true);
                break;

            case INSERT_PARTICIPANT:
                // Insert participant
                isOk = new ParticipantProcess(dossierDB, sp, dbUtils, emailOperator, emailItSupport, nnApiData)
                        .insertParticipantAction(false);
                break;

            case INSERT_NEWCO_PARTICIPANT:
                isOk = new ParticipantProcess(dossierDB, sp, dbUtils, emailOperator, emailItSupport, nnApiData)
                        .insertParticipantAction(true);
                break;

            case INSERT_EXPENSE_RESERVE:
                // Insert Reserve
                isOk = new ExpenseProcess(dossierDB, sp, dbUtils, emailOperator, emailItSupport)
                        .insertReservationsInBD();
                break;

            case INSERT_EXPENSE_PAYMENT:
                // Insert newco Payment
                isOk = new ExpenseProcess(dossierDB, sp, dbUtils, emailOperator, emailItSupport).insertPaymentsInBD();

                // Insert Indemnity
                isOk = new IndemnityProcess(dossierDB, sp, dbUtils, emailOperator, emailItSupport)
                        .insertIndemnitiesInBD();

                break;

            case EVALUATION_ACCEPTANCE:
                // We check that the compensation payment is added in Microsoft Dynamics crm.
                if (!CollectionUtils.sizeIsEmpty(dossierDB.getDossier().getListaSiniestros()[0].getPagos())) {
                    // evaluation acceptance
                    isOk = new EvaluationProcess(dossierDB, sp, dbUtils, emailOperator, emailItSupport, nnApiData)
                            .evaluationAcceptanceAction();
                } else {
                    log.error(
                            "Error when trying to accept the file with stCode {}, because the compensation payment has not been added in Microsoft Dynamics crm.",
                            dossierDB.getDossier().getCodigoST());

                    StringBuilder msg = new StringBuilder(
                            sp.getProperty(NNSiniestrosMayoresApiConstants.EVALUATION_ACCEPTANCE_FAILED))
                            .append(sp.getProperty(
                                    NNSiniestrosMayoresApiConstants.EVALUATION_ACCEPTANCE_FAILED_PAYMENT_INDMNITY_NOT_ADDED));

                    // Send emailItSupport with error
                    emailOperator.enviarMail(
                            new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT))
                                    .append(StringUtils.SPACE)
                                    .append(dossierDB != null ? dossierDB.getDossier().getCodigoST() : "N/A")
                                    .toString(),
                            msg.toString());
                }

                break;

            case DELETE_DOSSIER_DB:
                // Delete the dossier in DB
                try {
                    dbUtils.deleteDossier(dossierDB.getDossier().getCodigoST());
                } catch (SQLException | ClassNotFoundException e) {
                    log.error(
                            "Error while try delete dossier with st code: ".concat(dossierDB.getDossier().getCodigoST())
                                    .concat("in the database."));
                    isOk = false;
                }
                log.info(NNSiniestrosMayoresApiConstants.LOG_MSG_DOSSIER_HAS_BEEN_CLOSED,
                        dossierDB.getDossier().getCodigoST());
                break;
            case MARK_TO_REJECTION:
                // Since payment is a slow process, and the file cannot be rejected before the
                // fee has been paid, the dossier is marked as rejected to send to NN when
                // payment has been made.
                try {
                    dbUtils.updateDossier(null, null, null, null, null, true, null,
                            dossierDB.getDossier().getCodigoST());
                } catch (ClassNotFoundException | SQLException e) {
                    log.error(
                            "Error while the dossier with stCode {} could not be marked to be sent as rejected to NN: {}",
                            dossierDB.getDossier().getCodigoST(), e);

                    // Send emailItSupport with error
                    emailItSupport.enviarMail(
                            new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT))
                                    .append(StringUtils.SPACE)
                                    .append(dossierDB != null ? dossierDB.getDossier().getCodigoST() : "N/A")
                                    .toString(),
                            emailItSupport
                                    .formatMensaje(new StringBuilder(
                                            NNSiniestrosMayoresApiConstants.REJECT_CLAIMS_FAILED)
                                            .append(StringUtils.SPACE)
                                            .append(sp.getProperty(
                                                    NNSiniestrosMayoresApiConstants.CLAIM_REJECTED_CAN_NOT_MARK_TO_REJECT))
                                            .toString(), e.toString()));

                    isOk = false;
                }
                break;

            case MARK_TO_REJECTION_FAIL:
                // Since payment is a slow process, and the file cannot be rejected before the
                // fee has been paid, the dossier is marked as rejected to send to NN when
                // payment has been made.
                emailOperator.enviarMail(
                        new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT))
                                .append(StringUtils.SPACE)
                                .append(dossierDB != null ? dossierDB.getDossier().getCodigoST() : "N/A").toString(),
                        new StringBuilder(NNSiniestrosMayoresApiConstants.REJECT_CLAIMS_FAILED)
                                .append(StringUtils.SPACE)
                                .append(sp.getProperty(NNSiniestrosMayoresApiConstants.CLAIM_REJECTED_RESERVE_NOT_PAY))
                                .toString());
                break;

            case REOPEN:
                log.info(
                    NNSiniestrosMayoresApiConstants.REOPEN_FORWARDING + " sent to NN for codigo ST {}", dossierDB.getDossier().getCodigoST());
                isOk = new ClaimProcess(dossierDB, sp, dbUtils, emailOperator, emailItSupport, nnApiData)
                        .processDossiersToReopen();

                if (isOk) {
                    isOk = new ClaimProcess(dossierDB, sp, dbUtils, emailOperator, emailItSupport, nnApiData)
                            .modifyRequestAction();
                }
                break;
            case CLOSE:
                isOk = new ClaimProcess(dossierDB, sp, dbUtils, emailOperator, emailItSupport, nnApiData)
                    .processDossiersToClose();
                break;

            default:
                break;
        }
        return isOk;
    }

    /**
     * Gets the NN api data.
     *
     * @return the NN api data
     */
    private ThirdPartiesPolicyItemResponse getNNApiData() {

        ThirdPartiesPolicyItemResponse thirdPartiesPolicyItemResponse = null;
        NNSeniorApi nnSeniorApi = null;
        try {
            nnSeniorApi = new NNSeniorApi();

            thirdPartiesPolicyItemResponse = new ThirdPartiesPolicyItemResponse();

            // save in file the request
            saveRequest(null, dossierDB.getDossier().getCodigoST(),
                    NNSiniestrosMayoresApiConstants.NN_API_DATA_FILE_NAME,
                    sp.getProperty(NNSiniestrosMayoresApiConstants.URL_BASE_NN_SENNIOR)
                            .concat(NNSiniestrosMayoresApiConstants.POLICIES_ENDPOINT)
                            .concat(NNSiniestrosMayoresApiConstants.BAR).concat(dossierDB.getDossier().getNumPoliza()));

            thirdPartiesPolicyItemResponse = nnSeniorApi.getPolicybyPolicyNo(dossierDB.getDossier().getNumPoliza());

            // save in file the response
            saveResponse(thirdPartiesPolicyItemResponse.toString(), dossierDB.getDossier().getCodigoST(),
                    "getNNapiData");

        } catch (ApiSeniorException e) {
            StringBuilder sb = new StringBuilder(
                    NNSiniestrosMayoresApiConstants.LOG_MSG_NATIONAL_NEDERLANDED_SENIOR_API_ERROR)
                    .append(dossierDB.getDossier().getNumPoliza()).append(StringUtils.SPACE)
                    .append(NNSiniestrosMayoresApiConstants.LOG_MSG_METHOD_GET_NN_API_DATA_ERROR)
                    .append(NNSiniestrosMayoresApiConstants.BREAK_LINE);

            log.error(sb.toString(), e.toString());
        } catch (IOException e) {
            log.error("error when trying to load properties: {}", e);
        }

        return thirdPartiesPolicyItemResponse;
    }

    /**
     * Adds the action.
     *
     * @param action the action
     */
    public void addAction(TypeDossierAction action) {
        if (this.actions == null) {
            this.actions = new ArrayList<>();
        }
        this.actions.add(action);
    }

    /**
     * Adds the actions.
     *
     * @param actions the actions
     */
    public void addActions(List<TypeDossierAction> actions) {
        if (this.actions == null) {
            this.actions = new ArrayList<>();
        }
        if (actions != null) {
            this.actions.addAll(actions);
        }
    }

    /**
     * Save request.
     *
     * @param body      the body
     * @param stCode    the st code
     * @param operation the operation
     * @param endpoint  the endpoint
     */
    public void saveRequest(String body, String stCode, String operation, String endpoint) {

        if (sp.getProperty(NNSiniestrosMayoresApiConstants.SHOW_REQUEST_PROPERTY)
                .equals(NNSiniestrosMayoresApiConstants.YES_VALUE)) {
            if (body == null || body.equals("") || body.equals(" ")) {
                body = "The request hasn't body";
            }

            String fileName = FileUtils.getFileName(sp.getProperty("request_path"), stCode,
                    operation.concat("_request"));
            String stringToSave = "request: ".concat(endpoint).concat(NNSiniestrosMayoresApiConstants.BREAK_LINE)
                    .concat("body: ").concat(body);
            FileUtils.saveStringInFile(stringToSave, fileName.concat(".txt"));
        }
    }

    /**
     * Save response.
     *
     * @param response  the response
     * @param stCode    the st code
     * @param operation the operation
     */
    public void saveResponse(String response, String stCode, String operation) {
        if (sp.getProperty(NNSiniestrosMayoresApiConstants.SHOW_REQUEST_PROPERTY)
                .equals(NNSiniestrosMayoresApiConstants.YES_VALUE)) {
            String fileName = FileUtils.getFileName(sp.getProperty("request_path"), stCode,
                    operation.concat("_response"));
            FileUtils.saveStringInFile(response, fileName.concat(".json"));
        }
    }

    /**
     * Save in error table.
     *
     * @param stCode                the st code
     * @param requestNo             the request no
     * @param claimId               the claim id
     * @param damageSeq             the damage seq
     * @param action                the action
     * @param nnApiForwardingObject the nn api forwarding object
     */
    public void saveInErrorTable(String stCode, String requestNo, String claimId, String damageSeq, String action,
            String nnApiForwardingObject) {

        LocalDateTime localDateTime = LocalDateTime.now();
        ZonedDateTime zdt = ZonedDateTime.of(localDateTime, ZoneId.systemDefault());
        long id = zdt.toInstant().toEpochMilli();

        try {

            short retriesNumber = dbUtils.getRetriesNumberByStCode(stCode);
            retriesNumber = (short) (retriesNumber + 1);

            // first delete, if it exists, a previous record in the error table of the
            // dossier to be saved, and then save it.
            // Note: if the record does not exist, the query tries to delete but does not
            // delete any record, the other option is to do a select and then if it exists
            // delete it, it is more readable, but in this case we do it this way because it
            // is more efficient.
            deleteInErrorTable(stCode);

            dbUtils.insertNNApiForwarding(id, stCode, requestNo, claimId, damageSeq, action, nnApiForwardingObject,
                    retriesNumber);
        } catch (SQLException | ClassNotFoundException e) {
            log.error("Error while to try an execute  insert operation in nn_api_forwarding table: ", e);
        }

    }

    public void saveInErrorTable(String stCode, String requestNo, String claimId, String damageSeq, String action,
            String nnApiForwardingObject, short retriesNumber) {

        LocalDateTime localDateTime = LocalDateTime.now();
        ZonedDateTime zdt = ZonedDateTime.of(localDateTime, ZoneId.systemDefault());
        long id = zdt.toInstant().toEpochMilli();

        try {
            // first delete, if it exists, a previous record in the error table of the
            // dossier to be saved, and then save it.
            // Note: if the record does not exist, the query tries to delete but does not
            // delete any record, the other option is to do a select and then if it exists
            // delete it, it is more readable, but in this case we do it this way because it
            // is more efficient.
            deleteInErrorTable(stCode);

            dbUtils.insertNNApiForwarding(id, stCode, requestNo, claimId, damageSeq, action, nnApiForwardingObject,
                    retriesNumber);
        } catch (SQLException | ClassNotFoundException e) {
            log.error("Error while to try an execute  insert operation in nn_api_forwarding table: ", e);
        }

    }

    /**
     * Delete in error table.
     *
     * @param stCode the st code
     */
    public void deleteInErrorTable(String stCode) {
        // delete in NNApiForwarding table (error table)
        try {
            dbUtils.deleteNNApiForwardingBySTCode(stCode);
        } catch (SQLException | ClassNotFoundException e) {
            log.error("Error while to try an execute  delete operation in nn_api_forwarding table: ", e);
        }

    }
}