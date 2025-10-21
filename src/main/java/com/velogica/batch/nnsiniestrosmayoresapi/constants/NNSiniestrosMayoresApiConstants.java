package com.velogica.batch.nnsiniestrosmayoresapi.constants;

/**
 * The Class NNSiniestrosMayoresApiConstants.
 */
public class NNSiniestrosMayoresApiConstants {

    /**
     * Instantiates a new NN siniestros mayores api constants.
     */
    private NNSiniestrosMayoresApiConstants() {
        // document why this constructor is empty
    }

    /** The Constant LOG_MARKER. */
    public static final String LOG_MARKER = "\n------------------------------------------\n";

    /** The Constant FINISH_METHOD. */
    public static final String FINISH_METHOD = "Time consumed: {} miliseconds.\n Finish method: {} \n------------------------------------------\n ";

    /** The Constant START_METHOD. */
    public static final String START_METHOD = "\n------------------------------------------\n Start method: {}";

    // ===============================//
    // Properties //
    // =============================//
    /** The Constant PROPERTY_PRODUCT_CODE. */
    public static final String PROPERTY_PRODUCT_CODE = "productCode";

    /** The Constant SQL_LITE_PATH. */
    public static final String PROPERTY_SQL_LITE_PATH = "SQLitePath";

    // ===============================//
    // Endpoints
    //
    // To simulate the endpoint for the request logs, these url's are not real
    // endpoints
    // ===============================//
    /** The Constant STATUS_ENDPOINT. */
    public static final String STATUS_ENDPOINT = "/status";

    /** The Constant STATUSCONFIRM_ENDPOINT. */
    public static final String STATUSCONFIRM_ENDPOINT = "/statusconfirm";

    /** The Constant REOPEN_ENDPOINT. */
    public static final String REOPEN_ENDPOINT = "/statusreopen";

    /** The Constant CLOSE_ENDPOINT. */
    public static final String CLOSE_ENDPOINT = "/statusclosed";

    /** The Constant OBJECTS_ENDPOINT. */
    public static final String OBJECTS_ENDPOINT = "/objects";

    /** The Constant PARTICIPANTS_ENDPOINT. */
    public static final String PARTICIPANTS_ENDPOINT = "/participants";

    /** The Constant REQUESTS_ENDPOINT. */
    public static final String REQUESTS_ENDPOINT = "/requests";

    /** The Constant CLAIMS_ENDPOINT. */
    public static final String CLAIMS_ENDPOINT = "/claims";

    /** The Constant POLICIES_ENDPOINT. */
    public static final String POLICIES_ENDPOINT = "/policies";

    /** The Constant EXPENSES_ENDPOINT. */
    public static final String EXPENSES_ENDPOINT = "/expenses";

    /** The Constant INDEMNITIES_ENDPOINT. */
    public static final String INDEMNITIES_ENDPOINT = "/indemnities";

    /** The Constant PAY_REPORTS_ENDPOINT. */
    public static final String PAY_REPORTS_ENDPOINT = "/payreports";

    /** The Constant EVALUATIONS_ENDPOINT. */
    public static final String EVALUATIONS_ENDPOINT = "/evaluations";

    /** The Constant MODIFY_REQUEST_ENDPOINT. */
    public static final String MODIFY_REQUEST_ENDPOINT = "/modifyrequest";

    /** The Constant MODIFY_REQUEST_ENDPOINT. */
    public static final String STATUSREJECT_ENDPOINT = "/statusreject";

    /** The Constant BAR. */
    public static final String BAR = "/";

    /** The Constant BREAK_LINE. */
    public static final String BREAK_LINE = "\n";

    // ===============================//
    // Dossier Actions
    // ===============================//
    /** The Constant INSERT_PARTICIPANT_ACTION. */
    public static final String INSERT_PARTICIPANT_ACTION = "INSERT_PARTICIPANT";

    /** The Constant INSERT_OBJECT_ACTION. */
    public static final String INSERT_OBJECT_ACTION = "INSERT_OBJECT";

    /** The Constant MODIFY_OBJECT_ACTION. */
    public static final String MODIFY_OBJECT_ACTION = "MODIFY_OBJECT";

    /** The Constant CANCEL_OBJECT_ACTION. */
    public static final String CANCEL_OBJECT_ACTION = "CANCEL_OBJECT";

    /** The Constant INITIAL_REJECTION_ACTION. */
    public static final String INITIAL_REJECTION_ACTION = "INITIAL_REJECTION";

    /** The Constant MODIFICATION_ACTION. */
    public static final String MODIFICATION_ACTION = "MODIFICATION";

    /** The Constant NOTIFICATION_ACTION. */
    public static final String NOTIFICATION_ACTION = "NOTIFICATION";

    /** The Constant INITIAL_ACCEPTANCE_ACTION. */
    public static final String INITIAL_ACCEPTANCE_ACTION = "INITIAL_ACCEPTANCE";

    /** The Constant INSERT_EXPENSES_ACTION. */
    public static final String INSERT_EXPENSES_ACTION = "INSERT_EXPENSES_ACTION";

    // ===============================//
    // File Names
    // ===============================//
    /** The Constant NOTIFIED_CLAIM_FILE_NAME. */
    public static final String NOTIFIED_CLAIM_FILE_NAME = "notifiedClaim";

    /** The Constant ACCEPTANCE_CLAIM_FILE_NAME. */
    public static final String ACCEPTANCE_CLAIM_FILE_NAME = "acceptanceClaim";

    /** The Constant REJECT_CLAIM_FILE_NAME. */
    public static final String REJECT_CLAIM_FILE_NAME = "rejectClaim";

    /** The Constant REOPEN_CLAIM_FILE_NAME. */
    public static final String REOPEN_CLAIM_FILE_NAME = "reopenClaim";
    
    /** The Constant CLOSE_CLAIM_FILE_NAME. */
    public static final String CLOSE_CLAIM_FILE_NAME = "closeClaim";

    /** The Constant MODIFY_REQUEST_FILE_NAME. */
    public static final String MODIFY_REQUEST_FILE_NAME = "modifyRequest";

    /** The Constant INSERT_OBJECT_FILE_NAME. */
    public static final String INSERT_OBJECT_FILE_NAME = "insertObject";

    /** The Constant REJECT_OBJECT_FILE_NAME. */
    public static final String REJECT_OBJECT_FILE_NAME = "rejectObject";

    /** The Constant INSERT_PARTICIPANTE_FILE_NAME. */
    public static final String INSERT_PARTICIPANTE_FILE_NAME = "insertParticipant";

    /** The Constant INSERT_EXPENSE_FILE_NAME. */
    public static final String INSERT_EXPENSE_RESERVE_FILE_NAME = "insertExpenseReserve";

    /** The Constant INSERT_EXPENSE_PAYMENT_FILE_NAME. */
    public static final String INSERT_EXPENSE_PAYMENT_FILE_NAME = "insertExpensePayment";

    /** The Constant INSERT_EXPENSE_INDEMNITY_FILE_NAME. */
    public static final String INSERT_EXPENSE_INDEMNITY_FILE_NAME = "insertExpenseIndemnity";

    /** The Constant EVALUATION_ACCEPTANCE_FILE_NAME. */
    public static final String EVALUATION_ACCEPTANCE_FILE_NAME = "evaluationAcceptance";

    /** The Constant NN_API_DATA_FILE_NAME. */
    public static final String NN_API_DATA_FILE_NAME = "nnApiData";

    // ===============================//
    // NN API Messages //
    // ===============================//
    /** The Constant HTTP_RESPONSE_HEADERS. */
    public static final String HTTP_RESPONSE_HEADERS = "HTTP response headers: ";

    /** The Constant HTTP_RESPONSE_BODY. */
    public static final String HTTP_RESPONSE_BODY = "HTTP response body: ";

    /** The Constant HTTP_RESPONSE_CODE. */
    public static final String HTTP_RESPONSE_CODE = "HTTP response code: ";

    /** The Constant URL_BASE_NN_SENNIOR. */
    public static final String URL_BASE_NN_SENNIOR = "url_base_NNSennior";

    /** The Constant URL_BASE_NN_SENIOR_CLAIMS. */
    public static final String URL_BASE_NN_SENIOR_CLAIMS = "url_base_NNSeniorClaims";

    /** The Constant NATIONALE_NEDERLANDEN_API_ERROR. */
    public static final String NATIONALE_NEDERLANDEN_API_ERROR = "Error when trying to send the {} data of the dossier with codeST {} to Nationale Nederlanden the api response was : {}";

    // ===============================//
    // Email Messages
    // ===============================//
    /** The Constant SUBJECT. */
    public static final String SUBJECT = "subject";

    /** The Constant SUBJECT_REJECT_CLAIM. */
    public static final String SUBJECT_REJECT_CLAIM = "subjectRejectClaim";

    public static final String SUBJECT_PAYMENTS_NOT_PROCESED = "subjectPaymentsNotProcessed";

    public static final String SUBJECT_PAYMENTS_UPDATE_CRM = "subjectPaymentsUpdateCrm";

    public static final String SUBJECT_INDEMNITIES_NOT_PROCESED = "subjectIndemnitiesNotProcessed";

    public static final String SUBJECT_INDEMNITIES_UPDATE_CRM = "subjectIndemnitiesUpdateCrm";

    public static final String SUBJECT_UNEXPECTED_ERROR = "subjectUnexpectedError";

    public static final String SUBJECT_HIBERNATED_APPLICATION = "subjectHibernatedApplication";

    /** The Constant NOTIFIED_CLAIMS_SUCCESS. */
    public static final String NOTIFIED_CLAIMS_SUCCESS = "notifiedClaimsSuccess";

    /** The Constant ACCEPTANCE_CLAIMS_SUCCESS. */
    public static final String ACCEPTANCE_CLAIMS_SUCCESS = "acceptanceClaimsSuccess";

    /** The Constant REJECT_CLAIMS_SUCCESS. */
    public static final String REJECT_CLAIMS_SUCCESS = "rejectClaimsSuccess";

    /** The Constant REOPEN_CLAIMS_SUCCESS. */
    public static final String REOPEN_CLAIMS_SUCCESS = "reopenClaimsSuccess";

    /** The Constant CLOSE_CLAIMS_SUCCESS. */
    public static final String CLOSE_CLAIMS_SUCCESS = "closeClaimsSuccess";

    /** The Constant EMAIL_MSG_INSERT_OBJECT. */
    public static final String INSERT_OBJECT_SUCCESS = "insertObjectSuccess";

    /** The Constant REJECT_OBJECT_SUCCESS. */
    public static final String REJECT_OBJECT_SUCCESS = "rejectObjectSuccess";

    /** The Constant EMAIL_MSG_REJECT_OBJECT. */
    public static final String MODIFIED_OBJECT_SUCCESS = "modifiedObjectSuccess";

    /** The Constant INSERT_PARTICIPANT_SUCCESS. */
    public static final String INSERT_PARTICIPANT_SUCCESS = "insertParticipantSuccess";

    /** The Constant INSERT_EXPENSE_SUCCESS. */
    public static final String INSERT_EXPENSE_RESERVE_SUCCESS = "insertExpenseReserveSuccess";

    /** The Constant INSERT_EXPENSE_PAYMENT_SUCCESS. */
    public static final String INSERT_EXPENSE_PAYMENT_SUCCESS = "insertExpensePaymentSuccess";

    /** The Constant INSERT_EXPENSE_INDEMNITY_SUCCESS. */
    public static final String INSERT_EXPENSE_INDEMNITY_SUCCESS = "insertExpenseIndemnitySuccess";

    /** The Constant EVALUATION_ACCEPTANCE_SUCCESS. */
    public static final String EVALUATION_ACCEPTANCE_SUCCESS = "evaluationAcceptanceSuccess";

    /** The Constant NOTIFIED_CLAIMS_FAILED. */
    public static final String NOTIFIED_CLAIMS_FAILED = "notifiedClaimsFailed";

    /** The Constant ACCEPTANCE_CLAIMS_FAILED. */
    public static final String ACCEPTANCE_CLAIMS_FAILED = "acceptanceClaimsFailed";

    /** The Constant REJECT_CLAIMS_FAILED. */
    public static final String REJECT_CLAIMS_FAILED = "rejectClaimsFailed";

    /** The Constant REOPEN_CLAIMS_FAILED. */
    public static final String REOPEN_CLAIMS_FAILED = "reopenClaimsFailed";
    
    /** The Constant CLOSE_CLAIMS_FAILED. */
    public static final String CLOSE_CLAIMS_FAILED = "closeClaimsFailed";

    /** The Constant MODIFY_REQUEST_FAILED. */
    public static final String MODIFY_REQUEST_FAILED = "modifyRequestFailed";

    /** The Constant CLAIM__NOTIFIED_ALREADY. */
    public static final String CLAIM_NOTIFIED_ALREADY = "claimAlreadyNotified";

    /** The Constant CLAIM_ALREADY_PROCESS. */
    public static final String CLAIM_ALREADY_ACCEPTED = "claimAlreadyAccepted";

    /** The Constant CLAIM_ALREADY_REJECTED. */
    public static final String CLAIM_ALREADY_REJECTED = "claimAlreadyRejected";

    /** The Constant CLAIM_REJECTED_RESERVR_NOT_PAY. */
    public static final String CLAIM_REJECTED_RESERVE_NOT_PAY = "claimRejectedReserveNotPay";

    /** The Constant CLAIM_REJECTED_STATUS_REASON_NOT_FOUND. */
    public static final String CLAIM_REJECTED_STATUS_REASON_NOT_FOUND = "claimRejectedStatusReasonNotFound";

    /** The Constant CLAIM_REJECTED_CAN_NOT_MARK_TO_REJECT. */
    public static final String CLAIM_REJECTED_CAN_NOT_MARK_TO_REJECT = "claimRejectedCanNotMarkToReject";

    public static final String CLAIM_REJECTED_REASON_OTHER_NOT_POLICY_DURATION = "claimRejectedReasonOtherNotPolicyDuration";

    /** The Constant CLAIM_REOPEN_NOT_EXIST_CAUSE. */
    public static final String CLAIM_REOPEN_NOT_EXIST_CAUSE = "ClaimReopenNotExistCause";

    /** The Constant INSERT_OBJECT_FAILED. */
    public static final String INSERT_OBJECT_FAILED = "insertObjectFailed";

    /** The Constant MODIFIED_OBJECT_FAILED. */
    public static final String MODIFIED_OBJECT_FAILED = "modifiedObjectFailed";

    public static final String INSERTORUPDATE_OBJECT_UPDATE_CRM_FAILED = "insertOrUpdateObjectUpdateCrmFailed";

    /** The Constant REJECT_OBJECT_FAILED. */
    public static final String REJECT_OBJECT_FAILED = "rejectObjectFailed";

    /** The Constant INSERT_PARTICIPANT_FAILED. */
    public static final String INSERT_PARTICIPANT_FAILED = "insertParticipantFailed";

    /** The Constant INSERT_PARTICIPANT_FAILED_WITHOUT_IBAN. */
    public static final String INSERT_PARTICIPANT_FAILED_WITHOUT_IBAN = "insertParticipantFailedWithoutIban";

    /** The Constant INSERT_PARTICIPANT_FAILED_BECAUSE_PARTICIPANT_LESS_18_OLD. */
    public static final String INSERT_PARTICIPANT_FAILED_BECAUSE_PARTICIPANT_LESS_18_OLD = "insertParticipantFailedBecauseParticipantLess18Old";

    /** The Constant INSERT_EXPENSE_FAILED. */
    public static final String INSERT_EXPENSE_RESERVE_FAILED = "insertExpenseReserveFailed";

    /** The Constant INSERT_EXPENSE_PAYMENT_FAILED. */
    public static final String INSERT_EXPENSE_PAYMENT_FAILED = "insertExpensePaymentFailed";

    /** The Constant INSERT_EXPENSE_INDEMNITY_FAILED. */
    public static final String INSERT_EXPENSE_INDEMNITY_FAILED = "insertExpenseIndemnityFailed";

    /** The Constant EVALUATION_ACCEPTANCE_FAILED. */
    public static final String EVALUATION_ACCEPTANCE_FAILED = "evaluationAcceptanceFailed";

    /** The Constant EVALUATION_ACCEPTANCE_FAILED_DNI_NOT_FOUND. */
    public static final String EVALUATION_ACCEPTANCE_FAILED_DNI_NOT_FOUND = "evaluationAcceptanceFailedDniNotFound";

    /** The Constant EVALUATION_ACCEPTANCE_FAILED_PAYMENT_INDMNITY_NOT_ADDED. */
    public static final String EVALUATION_ACCEPTANCE_FAILED_PAYMENT_INDMNITY_NOT_ADDED = "evaluationAcceptanceFailedPaymentIndemnityNotAdded";

    /** The Constant PARTICIPANT_BENEFICIARY_NOT_EXIST. */
    public static final String PARTICIPANT_BENEFICIARY_NOT_EXIST = "notExistParticipantBeneficiary";

    /** The Constant DOSSIER_WITHOUT_STCODE. */
    public static final String DOSSIER_WITHOUT_STCODE = "dossierWithoutstCode";

    /** The Constant DOSSIER_WITHOUT_DESCRIPTION. */
    public static final String DOSSIER_WITHOUT_DESCRIPTION = "dossierWithoutDescription";

    /** The Constant DOSSIER_WITHOUT_CIECODE. */
    public static final String DOSSIER_WITHOUT_CIECODE = "dossierWithoutCieCode";

    /** The Constant DOSSIER_WITHOUT_OCURRENCE_DATE. */
    public static final String DOSSIER_WITHOUT_OCCURRENCE_DATE = "dossierWithoutOccurrenceDate";

    /** The Constant DOSSIER_WITHOUT_POLICY_NUMBER. */
    public static final String DOSSIER_WITHOUT_POLICY_NUMBER = "dossierWithoutPolicyNumber";

    /** The Constant INSERT_OBJECT_WITHOUT_PROVISION. */
    public static final String INSERT_OBJECT_WITHOUT_PROVISION = "insertObjectWithoutProvision";

    /** The Constant MODIFY_OBJECT_WITHOUT_PROVISION. */
    public static final String MODIFY_OBJECT_WITHOUT_PROVISION = "modifyObjectWithoutProvision";

    /** The Constant INSERTORMODIFY_OBJECT_UPDATE_CRM. */
    public static final String INSERTORMODIFY_OBJECT_UPDATE_CRM = "insertOrModifyObjectUpdateCrm";

    /** The Constant AUTOMATIC_FORWARDING_EXCEEDED. */
    public static final String AUTOMATIC_FORWARDING_EXCEEDED = "automaticForwardingExceeded";

    /** The Constant INSERT_EXPENSE_API_TIME_OUT_FAILED. */
    public static final String API_TIME_OUT_FAILED = "apiTimeOutFailed";

    /** The Constant TOKEN_NN_FAILED. */
    public static final String TOKEN_NN_FAILED = "tokenNNFailed";

    /** The Constant BD_CONNECTION_FAILED. */
    public static final String BD_CONNECTION_FAILED = "bdConnectionFailed";

    /** The Constant API_RETURN_DATA. */
    public static final String API_RETURN_DATA = "apiReturnData";

    /** The Constant UNKNOW_APPLICATION_ERROR. */
    public static final String UNKNOW_APPLICATION_ERROR = "unknowApplicationError";

    /** The Constant JSON_TRANSFORM_ERROR. */
    public static final String JSON_TRANSFORM_ERROR = "jsonTransformError";

    /** The Constant JSON_TO_TRANSFORM. */
    public static final String JSON_TO_TRANSFORM = "jsonToTransform";

    /** The Constant CRM_CONNECTION_FAILED. */
    public static final String CRM_CONNECTION_FAILED = "crmConnectionFailed";

    /** The Constant DOSSIER_TO_UPDATE. */
    public static final String DOSSIER_TO_UPDATE = "dossierToUpdate";

    /** The Constant CLAIM_DOSSIER_NOTIFICATED_PREVIOUSLY. */
    public static final String CLAIM_DOSSIER_NOTIFICATED_PREVIOUSLY = "claimDossierNotificatedPreviously";

    /** The Constant CLAIM_UNFULFILLED_ELIGIBILITY_CHECKS. */
    public static final String CLAIM_UNFULFILLED_ELIGIBILITY_CHECKS = "claimUnfulfilledEligibilityChecks";

    /** The Constant CLAIM_SAME_EVENT_DATE. */
    public static final String CLAIM_SAME_EVENT_DATE = "claimSameEventDate";

    /** The Constant NOT_FOUNDED_REJECTION_CLAIMS. */
    public static final String NOT_FOUNDED_REJECTION_CLAIMS = "notFoundedRejectionClaims";

    /** The Constant OBJECT_SAME_EVENT_DATE. */
    public static final String OBJECT_SAME_EVENT_DATE = "objectSameEventDate";

    /** The Constant EXPENSE_CURRENT_CLAIM_STATE. */
    public static final String EXPENSE_CURRENT_CLAIM_STATE = "expenseCurrentClaimState";

    /** The Constant EXPENSE_TWICE_ONE_OBJECT. */
    public static final String EXPENSE_TWICE_ONE_OBJECT = "expenseTwiceOneObject";

    /** The Constant CLAIM_NOT_NOTIFY_YET. */
    public static final String CLAIM_NOT_NOTIFY_YET = "claimNotNotifyYet";

    /** The Constant OBJECT_NOT_ADD_YET. */
    public static final String OBJECT_NOT_ADD_YET = "objectNotAddYet";

    /** The Constant PAYMENT_NOT_PROCCESSED_NN_CANCELED. */
    public static final String PAYMENT_NOT_PROCCESSED_NN_CANCELED = "paymentNotProccessedNNCanceled";

    /** The Constant PAYMENT_NOT_PROCCESSED_NN_UNRECOVERED. */
    public static final String PAYMENT_NOT_PROCCESSED_NN_UNRECOVERED = "paymentNotProccessedNNUnrecovered";

    /** The Constant PAYMENT_NOT_PROCCESSED_NN_DOSSIER_NOT_FOUND. */
    public static final String PAYMENT_NOT_PROCCESSED_NN_DOSSIER_NOT_FOUND = "paymentNotProccessedNNDossierNotFound";

    /** The Constant PAYMENT_NOT_PROCCESSED_NN_NOT_UPDATE. */
    public static final String PAYMENT_NOT_PROCCESSED_NN_NOT_UPDATE = "paymentNotProccessedNNNotUpdate";

    /** The Constant PAYMENT_NOT_PROCCESSED_NN_UNKNOW_ERROR. */
    public static final String PAYMENT_NOT_PROCCESSED_NN_UNKNOW_ERROR = "paymentNotProccessedNNUnknowError";

    /** The Constant PAYMENT_PROCCESSED_NN_ACCEPTED_OR_CANCELED. */
    public static final String PAYMENT_PROCCESSED_NN_ACCEPTED_OR_CANCELED = "paymentProccessedNNAceptedOrCanceled";

    public static final String PAYMENT_PROCCESSED_NN_NOT_IBAN_PARTICIPANT = "paymentProccessedNNNotIbanParticipant";

    /** The Constant INDEMNITY_NOT_PROCCESSED_NN_CANCELED. */
    public static final String INDEMNITY_NOT_PROCCESSED_NN_CANCELED = "indemnityNotProccessedNNCanceled";

    /** The Constant INDEMNITY_PROCCESSED_NN_ACCEPTED_OR_CANCELED. */
    public static final String INDEMNITY_PROCCESSED_NN_ACCEPTED_OR_CANCELED = "indemnityProccessedNNAceptedOrCanceled";

    /** The Constant INDEMNITY_NOT_PROCCESSED_NN_UNRECOVERED. */
    public static final String INDEMNITY_NOT_PROCCESSED_NN_UNRECOVERED = "IndemnityNotProccessedNNUnrecovered";

    /** The Constant INDEMNITY_NOT_PROCCESSED_NN_DOSSIER_NOT_FOUND. */
    public static final String INDEMNITY_NOT_PROCCESSED_NN_DOSSIER_NOT_FOUND = "IndemnityNotProccessedNNDossierNotFound";

    /** The Constant INDEMNITY_NOT_PROCCESSED_NN_NOT_UPDATE. */
    public static final String INDEMNITY_NOT_PROCCESSED_NN_NOT_UPDATE = "IndemnityProccessedNNNotUpdate";

    /** The Constant INDEMNITY_NOT_PROCCESSED_NN_UNKNOW_ERROR. */
    public static final String INDEMNITY_NOT_PROCCESSED_NN_UNKNOW_ERROR = "IndemnityNotProccessedNNUnknowError";

    /** The Constant FORWARDING_STANDARD_ERROR. */
    public static final String FORWARDING_STANDARD_ERROR = "forwardingStandardError";

    /** The Constant FORWARDING_NOTIFICATION_CLAIM_ERROR. */
    public static final String FORWARDING_NOTIFICATION_CLAIM_ERROR = "forwardingNotificationClaimError";

    /** The Constant FORWARDING_ACCEPT_CLAIM_ERROR. */
    public static final String FORWARDING_ACCEPT_CLAIM_ERROR = "forwardingAcceptClaimError";

    /** The Constant FORWARDING_REJECTION_CLAIM_ERROR. */
    public static final String FORWARDING_REJECTION_CLAIM_ERROR = "forwardingRejectionClaimError";

    /** The Constant FORWARDING_REJECTION_CLAIM_ERROR. */
    public static final String FORWARDING_MODIFY_REQUEST_ERROR = "forwardingModifyRequestError";

    /** The Constant FORWARDING_EVALUATION_PROCESS_ERROR. */
    public static final String FORWARDING_EVALUATION_PROCESS_ERROR = "forwardingEvaluationProcessError";

    /** The Constant FORWARDING_INSERT_OBJECT_ERROR. */
    public static final String FORWARDING_INSERT_OBJECT_ERROR = "forwardingInsertObjectError";

    /** The Constant FORWARDING_MODIFY_OBJECT_ERROR. */
    public static final String FORWARDING_MODIFY_OBJECT_ERROR = "forwardingModifyObjectError";

    /** The Constant FORWARDING_CANCEL_OBJECT_ERROR. */
    public static final String FORWARDING_CANCEL_OBJECT_ERROR = "forwardingCancelObjectError";

    /** The Constant FORWARDING_INSERT_PARTICIPANT_ERROR. */
    public static final String FORWARDING_INSERT_PARTICIPANT_ERROR = "forwardingInsertParticipantError";

    /** The Constant CONTACT_IT. */
    public static final String CONTACT_IT = "contactIT";

    /** The Constant HIBERNATED_APPLICATION. */
    public static final String HIBERNATED_APPLICATION = "hibernatedApplication";

    /** The Constant APINN_ERROR. */
    public static final String APINN_ERROR = "apiNNError";

    /** The Constant GENERIC_ERROR. */
    public static final String GENERIC_ERROR = "genericError";

    // ===============================//
    // Messages
    // ===============================//

    /** The Constant LOG_MSG_DOSSIER_HAS_BEEN_UPDATED. */
    public static final String LOG_MSG_DOSSIER_HAS_BEEN_UPDATED = "Dossier with ST code {} has been updated in DB.";

    /** The Constant LOG_MSG_DAMAGE_SEQ_HAS_BEEN_UPDATED. */
    public static final String LOG_MSG_DAMAGE_SEQ_HAS_BEEN_UPDATED = "The damage sequence of the dossier with ST code {} has been updated in BD.";

    /** The Constant LOG_MSG_DOSSIER_HAS_BEEN_UPDATED_CRM. */
    public static final String LOG_MSG_DOSSIER_HAS_BEEN_UPDATED_CRM = "Dossier with ST code {} has been updated in CrmDynamics.";

    /** The Constant LOG_MSG_DOSSIER_HAS_BEEN_CLOSED. */
    public static final String LOG_MSG_DOSSIER_HAS_BEEN_CLOSED = "Dossier with ST code {} has been closed, so it will be delete from Data Base";

    /** The Constant LOG_MSG_INSERT_PARTICIPANT. */
    public static final String LOG_MSG_INSERT_PARTICIPANT = "Correct insertion of the participant";

    /** The Constant LOG_MSG_INSERT_EXPENSE. */
    public static final String LOG_MSG_INSERT_EXPENSE_RESERVE = "Correct insertion of the reserve";

    /** The Constant LOG_MSG_INSERT_EXPENSE_PAYMENT. */
    public static final String LOG_MSG_INSERT_EXPENSE_PAYMENT = "Correct insertion of the payment";

    /** The Constant LOG_MSG_INSERT_EXPENSE_INDEMNITY. */
    public static final String LOG_MSG_INSERT_EXPENSE_INDEMNITY = "Correct insertion of the indemnity";

    /** The Constant LOG_MSG_ERROR_VALIDATE_DOSSIER. */
    public static final String LOG_MSG_VALIDATE_DOSSIER_ERROR = "{} {} can't be null";

    /** The Constant LOG_MSG_SQL_ERROR_DOSSIER_TABLE. */
    public static final String LOG_MSG_SQL_DOSSIER_TABLE_ERROR = "Error while to try an execute  update operation in dossiers table: ";

    /** The Constant APPLICATION_PROPERTIES_ERROR. */
    public static final String LOG_MSG_APPLICATION_PROPERTIES_ERROR = "Error while load the application properties";

    /** The Constant JSON_TRANSFORM_ERROR. */
    public static final String LOG_MSG_JSON_TRANSFORM_ERROR = "Error while transform the json string to java object: ";

    /** The Constant LOG_MSG_IO_ERROR. */
    public static final String ACCESS_TOKEN_ERROR = "Error obtaining access token: ";

    /** The Constant LOG_MSG_ERROR_METHOD_GET_NN_API_DATA. */
    public static final String LOG_MSG_METHOD_GET_NN_API_DATA_ERROR = "in method getNNApiData: ";

    /** The Constant LOG_MSG_ERROR_NATIONAL_NEDERLANDED_SENIOR_API. */
    public static final String LOG_MSG_NATIONAL_NEDERLANDED_SENIOR_API_ERROR = "Error trying to get response from National Nederlanded Senior's api of policy ";

    /** The Constant LOG_MSG_INSERT_PARTICIPANT_ERROR. */
    public static final String LOG_MSG_INSERT_PARTICIPANT_ERROR = "Error when trying to insert a participant in the database";

    /** The Constant UNEXPECTED_ERROR. */
    public static final String UNEXPECTED_ERROR = "Error no esperado. Revisar los logs ";

    /** The Constant LOG_MSG_DAMAGE_SEQ_HAS_BEEN_UPDATED. */
    public static final String LOG_MSG_EVALUATION_NUM_HAS_BEEN_UPDATED = "The evaluation num of the dossier with ST code {} has been updated in BD.";

    /** The Constant LOG_MSG_NUMBER_EXCEPTION. */
    public static final String LOG_MSG_NUMBER_EXCEPTION = "Error while trying to convert the variable to integer: {}";

    // ===============================//
    // Debug requests
    // ===============================//
    /** The Constant SHOW_REQUEST. */
    public static final String SHOW_REQUEST_PROPERTY = "show_request";

    /** The Constant YES. */
    public static final String YES_VALUE = "yes";

    // ===============================//
    // Forwarding Actions
    // ===============================//
    /** The Constant INSERT_PARTICIPANT_ACTION. */
    public static final String INSERT_PARTICIPANT_FORWARDING = "INSERT_PARTICIPANT";

    /** The Constant INSERT_OBJECT_ACTION. */
    public static final String INSERT_OBJECT_FORWARDING = "INSERT_OBJECT";

    /** The Constant INSERT_OBJECT_DUMMY_FORWARDING. */
    public static final String INSERT_OBJECT_DUMMY_FORWARDING = "INSERT_OBJECT_DUMMY";

    /** The Constant MODIFY_OBJECT_ACTION. */
    public static final String MODIFY_OBJECT_FORWARDING = "MODIFY_OBJECT";

    /** The Constant CANCEL_OBJECT_ACTION. */
    public static final String CANCEL_OBJECT_FORWARDING = "CANCEL_OBJECT";

    /** The Constant INITIAL_REJECTION_FORWARDING. */
    public static final String INITIAL_REJECTION_FORWARDING = "INITIAL_REJECTION";

    /** The Constant REOPEN_FORWARDING. */
    public static final String REOPEN_FORWARDING = "INITIAL_REOPEN";

    /** The Constant CLOSE_FORWARDING. */
    public static final String CLOSE_FORWARDING = "CLOSE_REOPEN";

    /** The Constant MODIFY_REQUEST_FORWARDING. */
    public static final String MODIFY_REQUEST_FORWARDING = "INITIAL_MODIFY_REQUEST";

    /** The Constant NOTIFICATION_ACTION. */
    public static final String NOTIFICATION_FORWARDING = "NOTIFICATION";

    /** The Constant INITIAL_ACCEPTANCE_ACTION. */
    public static final String INITIAL_ACCEPTANCE_FORWARDING = "INITIAL_ACCEPTANCE";

    /** The Constant EVALUATION_ACCEPTANCE_FORWARDING. */
    public static final String EVALUATION_ACCEPTANCE_FORWARDING = "EVALUATION_ACCEPTANCE";

    /** The Constant CRM_PROVISION_UPDATE_FORWARDING. */
    public static final String CRM_PROVISION_UPDATE_FORWARDING = "CRM_PROVISION_UPDATE_FORWARDING";

}
