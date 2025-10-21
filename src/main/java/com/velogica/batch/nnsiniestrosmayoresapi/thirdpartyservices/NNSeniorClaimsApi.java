package com.velogica.batch.nnsiniestrosmayoresapi.thirdpartyservices;

import java.io.IOException;
import java.util.List;

import com.velogica.batch.nnsiniestrosmayoresapi.config.SingletonProperties;
import com.velogica.batch.nnsiniestrosmayoresapi.exceptions.AccessTokenException;
import com.velogica.batch.nnsiniestrosmayoresapi.exceptions.JsonTransformException;
import com.velogica.batch.nnsiniestrosmayoresapi.exceptions.PropertiesException;
import com.velogica.batch.nnsiniestrosmayoresapi.models.ApiResponseModel;
import com.velogica.client.nn_senior_claims.ApiClient;
import com.velogica.client.nn_senior_claims.ApiException;
import com.velogica.client.nn_senior_claims.ApiResponse;
import com.velogica.client.nn_senior_claims.api.ClaimsApi;
import com.velogica.client.nn_senior_claims.api.DamageApi;
import com.velogica.client.nn_senior_claims.api.EvaluationsApi;
import com.velogica.client.nn_senior_claims.api.ExpensesApi;
import com.velogica.client.nn_senior_claims.api.IndemnityApi;
import com.velogica.client.nn_senior_claims.api.ParticipantsApi;
import com.velogica.client.nn_senior_claims.api.RequestApi;
import com.velogica.client.nn_senior_claims.model.AddExpensePayReportResponse;
import com.velogica.client.nn_senior_claims.model.AddIndemnityPayReportResponse;
import com.velogica.client.nn_senior_claims.model.AddParticipantsRequest;
import com.velogica.client.nn_senior_claims.model.AddParticipantsResponse;
import com.velogica.client.nn_senior_claims.model.ContractExpensePayReport;
import com.velogica.client.nn_senior_claims.model.ContractExpenses;
import com.velogica.client.nn_senior_claims.model.ContractModifyRequest;
import com.velogica.client.nn_senior_claims.model.ContractPayReportsIndemnity;
import com.velogica.client.nn_senior_claims.model.ContractRegisterClaimRequest;
import com.velogica.client.nn_senior_claims.model.ContractUpdateExpenses;
import com.velogica.client.nn_senior_claims.model.DamageModelRequest;
import com.velogica.client.nn_senior_claims.model.DataResponse;
import com.velogica.client.nn_senior_claims.model.DatosExp;
import com.velogica.client.nn_senior_claims.model.DeleteParticipantResponse;
import com.velogica.client.nn_senior_claims.model.EvaluationResponse;
import com.velogica.client.nn_senior_claims.model.RegisterClaimResponse;
import com.velogica.client.nn_senior_claims.model.RegisterEvaluationRequest;
import com.velogica.client.nn_senior_claims.model.RejectDamageModelRequest;
import com.velogica.client.nn_senior_claims.model.Reopen;
import com.velogica.client.nn_senior_claims.model.UpdateRejectStatusRequest;
import com.velogica.client.nn_senior_claims.model.UpdateStatusReopenResponse;

/**
 * The Class NNSeniorClaimsApi.
 */
public class NNSeniorClaimsApi {

    /** The Constant URL_BASE_NN_SENIOR_CLAIMS. */
    private static final String URL_BASE_NN_SENIOR_CLAIMS = "url_base_NNSeniorClaims";

    /** The Constant API_TIME_OUT_MS. */
    private static final String API_TIME_OUT_MS = "api_time_out_ms";

    /** The api client. */
    private ApiClient apiClient;

    /** The sp. */
    private SingletonProperties sp;

    /**
     * Instantiates a new NN senior claims api.
     * 
     * @throws AccessTokenException
     *
     * @throws PropertiesException  the properties exception
     * @throws IOException          Signals that an I/O exception has occurred.
     */
    public NNSeniorClaimsApi() throws AccessTokenException {
        sp = SingletonProperties.getInstance();

        apiClient = new ApiClient();

        apiClient.addDefaultHeader("Ocp-Apim-Subscription-Key", sp.getProperty("subscription_key"));

        apiClient.addDefaultHeader("SubscriptionKey", sp.getProperty("subscription_key"));

        apiClient.addDefaultHeader("Authorization", "Bearer ".concat(new NNAuthorizationTokenApi().getAccesToken()));

        apiClient.addDefaultHeader("Accept", "*/*");

        // set timeout time in milliseconds 60000
        // set timeout from properties file
        apiClient.setReadTimeout(Integer.valueOf(sp.getProperty(API_TIME_OUT_MS)));

        // Set base url
        apiClient.setBasePath(sp.getProperty(URL_BASE_NN_SENIOR_CLAIMS));
    }

    /**
     * New claim.
     *
     * @param policyNo                     the policy no
     * @param contractRegisterClaimRequest the contract register claim request
     * @return the api response model
     * @throws JsonTransformException the json transform exception
     * @throws ApiException           the api exception
     */
    public ApiResponseModel<RegisterClaimResponse> newClaim(String policyNo,
            ContractRegisterClaimRequest contractRegisterClaimRequest) throws JsonTransformException, ApiException {

        ApiResponseModel<RegisterClaimResponse> apiResponseModel = new ApiResponseModel<>();

        ClaimsApi claimsApi = new ClaimsApi(apiClient);

        ApiResponse<RegisterClaimResponse> registerClaimResponse = null;

        try {
            registerClaimResponse = claimsApi.claimsV1RegisterClaimPOSTWithHttpInfo(policyNo,
                    contractRegisterClaimRequest);
            apiResponseModel.setStatusCode(registerClaimResponse.getStatusCode());
            apiResponseModel.setBody(RegisterClaimResponse.fromJson(registerClaimResponse.getData().toJson()));
            apiResponseModel.setHeaders(registerClaimResponse.getHeaders().toString());
        } catch (ApiException e) {
            throw new ApiException(e);
        } catch (IOException e) {
            throw new JsonTransformException(e);
        }

        return apiResponseModel;

    }

    /**
     * Acceptance claim.
     *
     * @param policyNo  the policy no
     * @param claimId   the claim id
     * @param requestNo the request no
     * @return the api response model
     * @throws ApiException the api exception
     */
    public ApiResponseModel<Void> acceptanceClaim(String policyNo, Long claimId, Integer requestNo)
            throws ApiException {

        ApiResponseModel<Void> apiResponseModel = new ApiResponseModel<>();

        RequestApi requestsApi = new RequestApi(this.apiClient);

        ApiResponse<Void> acceptanceClaimClaimResponse = null;

        try {
            acceptanceClaimClaimResponse = requestsApi.requestsV1SetConfirmStatusPATCHWithHttpInfo(policyNo, claimId,
                    requestNo);
            apiResponseModel.setStatusCode(acceptanceClaimClaimResponse.getStatusCode());
            apiResponseModel.setHeaders(acceptanceClaimClaimResponse.getHeaders().toString());
        } catch (ApiException e) {
            throw new ApiException(e);
        }

        return apiResponseModel;

    }

    /**
     * Reject claim.
     *
     * @param policyNo                   the policy no
     * @param claimId                    the claim id
     * @param contractRejectClaimRequest the contract reject claim request
     * @return the api response model
     * @throws ApiException the api exception
     */
    public ApiResponseModel<String> rejectClaim(String policyNo, Long claimId, Integer requestNo,
            UpdateRejectStatusRequest updateRejectStatusRequest) throws ApiException {

        ApiResponseModel<String> apiResponseModel = new ApiResponseModel<>();

        RequestApi requestApi = new RequestApi(apiClient);

        ApiResponse<Void> rejectClaimResponse = null;

        try {
            rejectClaimResponse = requestApi.requestsV1SetRejectStatusPATCHWithHttpInfo(policyNo, claimId, requestNo,
                    updateRejectStatusRequest);
        } catch (ApiException e) {
            throw new ApiException(e);
        }

        apiResponseModel.setStatusCode(rejectClaimResponse.getStatusCode());
        apiResponseModel.setBody("no-content");
        apiResponseModel.setHeaders(rejectClaimResponse.getHeaders().toString());

        return apiResponseModel;
    }

    /**
     * Reopen claim
     * 
     * @param policyNo  the policy no
     * @param claimId   the claim id
     * @param requestNo the request no
     * @param reopen    the reopen
     * @return the ApiResponseModel<UpdateStatusReopenResponse>
     * @throws ApiException
     * @throws IOException
     */
    public ApiResponseModel<UpdateStatusReopenResponse> reopenClaim(String policyNo, Long claimId,
            Integer requestNo, Reopen reopen) throws ApiException, IOException {

        ApiResponseModel<UpdateStatusReopenResponse> apiResponseModel = new ApiResponseModel<>();

        RequestApi requestApi = new RequestApi(apiClient);

        ApiResponse<UpdateStatusReopenResponse> reopenClaimResponse = null;

        try {
            reopenClaimResponse = requestApi.seniorClaimsV1StatusReopenPATCHWithHttpInfo(policyNo, claimId, requestNo,
                    reopen);
            apiResponseModel.setStatusCode(reopenClaimResponse.getStatusCode());
            apiResponseModel.setBody(UpdateStatusReopenResponse.fromJson(reopenClaimResponse.getData().toJson()));
            apiResponseModel.setHeaders(reopenClaimResponse.getHeaders().toString());
        } catch (ApiException e) {
            throw new ApiException(e);
        }
        return apiResponseModel;
    }

    /**
     * Close claim
     * 
     * @param policyNo  the policy no
     * @param claimId   the claim id
     * @param requestNo the request no
     * @return the ApiResponseModel<String>
     * @throws ApiException
     */
    public ApiResponseModel<String> closeClaim(String policyNo, Long claimId, Integer requestNo) throws ApiException {

        ApiResponseModel<String> apiResponseModel = new ApiResponseModel<>();

        RequestApi requestApi = new RequestApi(apiClient);

        ApiResponse<Void> closeClaimResponse = null;

        try {
            closeClaimResponse = requestApi.requestV2StatusClosedPATCHWithHttpInfo(policyNo, claimId, requestNo);
        } catch (ApiException e) {
            throw new ApiException(e);
        }

        apiResponseModel.setStatusCode(closeClaimResponse.getStatusCode());
        apiResponseModel.setBody("no-content");
        apiResponseModel.setHeaders(closeClaimResponse.getHeaders().toString());

        return apiResponseModel;
    }

    /**
     * Insert object.
     *
     * @param policyNo    the policy no
     * @param claimId     the claim id
     * @param damageModel the damage model
     * @return the api response model
     * @throws ApiException           the api exception
     * @throws JsonTransformException the json transform exception
     */
    public ApiResponseModel<DataResponse> insertObject(String policyNo, Long claimId, DamageModelRequest damageModel)
            throws ApiException, JsonTransformException {

        ApiResponseModel<DataResponse> apiResponseModel = new ApiResponseModel<>();

        DamageApi damagesApi = new DamageApi(apiClient);

        ApiResponse<DataResponse> damageResponse;
        try {
            damageResponse = damagesApi.damageV1AddDamageObjectPOSTWithHttpInfo(policyNo, claimId, damageModel);
            apiResponseModel.setStatusCode(damageResponse.getStatusCode());
            apiResponseModel.setBody(DataResponse.fromJson(damageResponse.getData().toJson()));
            apiResponseModel.setHeaders(damageResponse.getHeaders().toString());
        } catch (ApiException e) {
            throw new ApiException(e);
        } catch (IOException e) {
            throw new JsonTransformException(e);
        }

        return apiResponseModel;

    }

    /**
     * Reject object.
     *
     * @param policyNo                 the policy no
     * @param claimId                  the claim id
     * @param claimObjSeq              the claim obj seq
     * @param rejectDamageModelRequest the reject damage model request
     * @return the api response model
     * @throws ApiException the api exception
     */
    public ApiResponseModel<Void> rejectObject(String policyNo, Long claimId, Long claimObjSeq,
            RejectDamageModelRequest rejectDamageModelRequest) throws ApiException {

        ApiResponseModel<Void> apiResponseModel = new ApiResponseModel<>();

        DamageApi damagesApi = new DamageApi(apiClient);

        ApiResponse<DataResponse> damageResponse;
        try {
            damageResponse = damagesApi.damageV1RejectDamageObjectPATCHWithHttpInfo(policyNo, claimId, claimObjSeq,
                    rejectDamageModelRequest);
            apiResponseModel.setStatusCode(damageResponse.getStatusCode());
            apiResponseModel.setHeaders(damageResponse.getHeaders().toString());
        } catch (ApiException e) {
            throw new ApiException(e);
        }

        return apiResponseModel;
    }

    /**
     * Insert participant.
     *
     * @param policyNo            the policy no
     * @param claimId             the claim id
     * @param requestNo           the request no
     * @param participantsRequest the participants request
     * @return the api response model
     * @throws ApiException the api exception
     */
    public ApiResponseModel<List<AddParticipantsResponse>> insertParticipant(String policyNo, Long claimId,
            Integer requestNo, AddParticipantsRequest participantsRequest) throws ApiException {

        ApiResponseModel<List<AddParticipantsResponse>> apiResponseModel = new ApiResponseModel<>();

        ParticipantsApi participantsApi = new ParticipantsApi(apiClient);

        ApiResponse<List<AddParticipantsResponse>> participantResponse = null;
        try {
            participantResponse = participantsApi.participantsV1AddParticipantsOnRegisteredClaimPOSTWithHttpInfo(
                    policyNo, claimId, requestNo, participantsRequest);
        } catch (ApiException e) {
            throw new ApiException(e);
        }
        apiResponseModel.setStatusCode(participantResponse.getStatusCode());
        apiResponseModel.setBody(participantResponse.getData());
        apiResponseModel.setHeaders(participantResponse.getHeaders().toString());
        return apiResponseModel;
    }

    /**
     * Delete participant.
     *
     * @param policyNo      the policy no
     * @param claimId       the claim id
     * @param participantId the participant id
     * @return the api response model
     * @throws ApiException the api exception
     */
    public ApiResponseModel<DeleteParticipantResponse> deleteParticipant(String policyNo, Long claimId,
            Long participantId) throws ApiException {
        ApiResponseModel<DeleteParticipantResponse> apiResponseModel = new ApiResponseModel<>();

        ParticipantsApi participantsApi = new ParticipantsApi(apiClient);

        ApiResponse<DeleteParticipantResponse> participantResponseDelete = null;

        try {
            participantResponseDelete = participantsApi
                    .participantsV1DeleteParticipantFromRegisteredClaimDELETEWithHttpInfo(policyNo, claimId,
                            participantId);
        } catch (ApiException e) {
            throw new ApiException(e);
        }
        apiResponseModel.setStatusCode(participantResponseDelete.getStatusCode());
        apiResponseModel.setBody(participantResponseDelete.getData());
        apiResponseModel.setHeaders(participantResponseDelete.getHeaders().toString());
        return apiResponseModel;
    }

    /**
     * Register evaluation.
     *
     * @param policyNo                  the policy no
     * @param claimId                   the claim id
     * @param registerEvaluationRequest the register evaluation request
     * @return the api response model
     * @throws ApiException the api exception
     */
    public ApiResponseModel<EvaluationResponse> registerEvaluation(String policyNo, Long claimId,
            RegisterEvaluationRequest registerEvaluationRequest) throws ApiException {
        ApiResponseModel<EvaluationResponse> apiResponseModel = new ApiResponseModel<>();

        EvaluationsApi evaluationsApi = new EvaluationsApi(apiClient);
        ApiResponse<EvaluationResponse> evaluationResponse = null;
        try {
            evaluationResponse = evaluationsApi.evaluationsV1RegisterClaimEvaluationPOSTWithHttpInfo(policyNo, claimId,
                    registerEvaluationRequest);
        } catch (ApiException e) {
            throw new ApiException(e);
        }
        apiResponseModel.setStatusCode(evaluationResponse.getStatusCode());
        apiResponseModel.setBody(evaluationResponse.getData());
        apiResponseModel.setHeaders(evaluationResponse.getHeaders().toString());
        return apiResponseModel;
    }

    /**
     * Insert expense reserve.
     *
     * @param policyNo       the policy no
     * @param claimId        the claim id
     * @param insertContract the insert contract
     * @return the api response model
     * @throws ApiException the api exception
     */
    public ApiResponseModel<DatosExp> insertExpenseReserve(String policyNo, Long claimId,
            ContractExpenses insertContract) throws ApiException {
        ApiResponseModel<DatosExp> apiResponseModel = new ApiResponseModel<>();

        ExpensesApi expensesApi = new ExpensesApi(apiClient);
        ApiResponse<DatosExp> expenseResponse = null;
        try {
            expenseResponse = expensesApi.expensesV1ExpensesPOSTWithHttpInfo(policyNo, claimId, insertContract);
        } catch (ApiException e) {
            throw new ApiException(e);
        }
        apiResponseModel.setStatusCode(expenseResponse.getStatusCode());
        apiResponseModel.setBody(expenseResponse.getData());
        apiResponseModel.setHeaders(expenseResponse.getHeaders().toString());
        return apiResponseModel;
    }

    /**
     * Update expense.
     *
     * @param policyNo       the policy no
     * @param claimId        the claim id
     * @param updateContract the update contract
     * @return the api response model
     * @throws ApiException the api exception
     */
    public ApiResponseModel<DatosExp> updateExpenseReserve(String policyNo, Long claimId,
            ContractUpdateExpenses updateContract) throws ApiException {
        ApiResponseModel<DatosExp> apiResponseModel = new ApiResponseModel<>();

        ExpensesApi expensesApi = new ExpensesApi(apiClient);
        ApiResponse<DatosExp> expenseResponse = null;
        try {
            expenseResponse = expensesApi.expensesV1UpdateExpensesPUTWithHttpInfo(policyNo, claimId, updateContract);
        } catch (ApiException e) {
            throw new ApiException(e);
        }
        apiResponseModel.setStatusCode(expenseResponse.getStatusCode());
        apiResponseModel.setBody(expenseResponse.getData());
        apiResponseModel.setHeaders(expenseResponse.getHeaders().toString());
        return apiResponseModel;
    }

    /**
     * Delete expense.
     *
     * @param policyNo        the policy no
     * @param claimId         the claim id
     * @param claimExpenseSeq the claim expense seq
     * @return the api response model
     * @throws ApiException the api exception
     */
    public ApiResponseModel<DatosExp> deleteExpenseReserve(String policyNo, Long claimId, Integer claimExpenseSeq)
            throws ApiException {
        ApiResponseModel<DatosExp> apiResponseModel = new ApiResponseModel<>();

        ExpensesApi expensesApi = new ExpensesApi(apiClient);
        ApiResponse<Void> expenseResponse = null;
        try {
            expenseResponse = expensesApi.expensesV1DeleteExpenseDELETEWithHttpInfo(policyNo, claimId, claimExpenseSeq);
        } catch (ApiException e) {
            throw new ApiException(e);
        }
        apiResponseModel.setStatusCode(expenseResponse.getStatusCode());
        apiResponseModel.setHeaders(expenseResponse.getHeaders().toString());
        return apiResponseModel;
    }

    /**
     * Insert expense pay reports.
     *
     * @param policyNo                 the policy no
     * @param claimId                  the claim id
     * @param contractExpensePayReport the contract expense pay report
     * @return the api response model
     * @throws ApiException the api exception
     */
    public ApiResponseModel<AddExpensePayReportResponse> insertExpensePayReports(String policyNo, Long claimId,
            ContractExpensePayReport contractExpensePayReport) throws ApiException {
        ApiResponseModel<AddExpensePayReportResponse> apiResponseModel = new ApiResponseModel<>();

        ExpensesApi expensesApi = new ExpensesApi(apiClient);
        ApiResponse<AddExpensePayReportResponse> expensePayReportResponse = null;
        try {
            expensePayReportResponse = expensesApi.expensesV2AddExpensesPayReportsPOSTWithHttpInfo(policyNo, claimId,
                    contractExpensePayReport);
        } catch (ApiException e) {
            throw new ApiException(e);
        }
        apiResponseModel.setStatusCode(expensePayReportResponse.getStatusCode());
        apiResponseModel.setBody(expensePayReportResponse.getData());
        apiResponseModel.setHeaders(expensePayReportResponse.getHeaders().toString());
        return apiResponseModel;
    }

    /**
     * Insert indemnity.
     *
     * @param policyNo                    the policy no
     * @param claimId                     the claim id
     * @param contractPayReportsIndemnity the contract pay reports indemnity
     * @return the api response model
     * @throws ApiException the api exception
     */
    public ApiResponseModel<AddIndemnityPayReportResponse> insertIndemnity(String policyNo, Long claimId,
            ContractPayReportsIndemnity contractPayReportsIndemnity) throws ApiException {
        ApiResponseModel<AddIndemnityPayReportResponse> apiResponseModel = new ApiResponseModel<>();

        IndemnityApi expensesApi = new IndemnityApi(apiClient);
        ApiResponse<AddIndemnityPayReportResponse> indemnityPayReportResponse = null;
        try {
            indemnityPayReportResponse = expensesApi.indemnityV2AddIndemnitiesPayReportsPOSTWithHttpInfo(policyNo,
                    claimId, contractPayReportsIndemnity);
        } catch (ApiException e) {
            throw new ApiException(e);
        }
        apiResponseModel.setStatusCode(indemnityPayReportResponse.getStatusCode());
        apiResponseModel.setBody(indemnityPayReportResponse.getData());
        apiResponseModel.setHeaders(indemnityPayReportResponse.getHeaders().toString());
        return apiResponseModel;
    }

    /**
     * Modify request
     * 
     * @param policyNo
     * @param claimId
     * @param requestNo
     * @param contractModifyRequest
     * @return ApiResponseModel<Void>
     * @throws ApiException
     */
    public ApiResponseModel<Void> modifyRequest(String policyNo, Long claimId, Integer requestNo,
            ContractModifyRequest contractModifyRequest)
            throws ApiException {

        ApiResponseModel<Void> apiResponseModel = new ApiResponseModel<>();

        RequestApi requestsApi = new RequestApi(this.apiClient);

        ApiResponse<Void> modifyRequestResponseResponse = null;

        try {
            modifyRequestResponseResponse = requestsApi.seniorClaimsV1ModifyRequestPUTWithHttpInfo(policyNo, claimId,
                    requestNo, contractModifyRequest);
            apiResponseModel.setStatusCode(modifyRequestResponseResponse.getStatusCode());
            apiResponseModel.setHeaders(modifyRequestResponseResponse.getHeaders().toString());
        } catch (ApiException e) {
            throw new ApiException(e);
        }

        return apiResponseModel;

    }
}
