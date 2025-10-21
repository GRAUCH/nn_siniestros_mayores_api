package com.velogica.batch.nnsiniestrosmayoresapi.businesslogic;

import java.sql.SQLException;
import java.time.LocalDate;

import org.apache.commons.lang3.StringUtils;

import com.google.gson.Gson;
import com.velogica.batch.nnsiniestrosmayoresapi.config.SingletonProperties;
import com.velogica.batch.nnsiniestrosmayoresapi.constants.NNSiniestrosMayoresApiConstants;
import com.velogica.batch.nnsiniestrosmayoresapi.exceptions.AccessTokenException;
import com.velogica.batch.nnsiniestrosmayoresapi.models.ApiResponseModel;
import com.velogica.batch.nnsiniestrosmayoresapi.models.DossierDB;
import com.velogica.batch.nnsiniestrosmayoresapi.models.NNApiForwardingObject;
import com.velogica.batch.nnsiniestrosmayoresapi.thirdpartyservices.NNSeniorClaimsApi;
import com.velogica.batch.nnsiniestrosmayoresapi.utils.DataBaseUtils;
import com.velogica.client.nn_senior.model.ParticipantsData;
import com.velogica.client.nn_senior.model.ThirdPartiesPolicyItemResponse;
import com.velogica.client.nn_senior_claims.ApiException;
import com.velogica.client.nn_senior_claims.model.EvaluationResponse;
import com.velogica.client.nn_senior_claims.model.RegisterEvaluationRequest;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@AllArgsConstructor
@Slf4j
public class EvaluationProcess {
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

	/** The nn api data. */
	private ThirdPartiesPolicyItemResponse nnApiData;

	/**
	 * Acceptance evaluation action.
	 *
	 * @return true, if successful
	 */
	public boolean evaluationAcceptanceAction() {

		RegisterEvaluationRequest registerEvaluationRequest = new RegisterEvaluationRequest();
		registerEvaluationRequest.setRequestNo(Integer.parseInt(dossierDB.getRequestNo()));
		registerEvaluationRequest.setClaimObjectSeq(Long.parseLong(dossierDB.getDamageSeq()));
		registerEvaluationRequest.setDate(LocalDate.now().toString());
		registerEvaluationRequest.setEvaluationType("PROVIDER");

		String nnManId = null;

		if (nnApiData.getParticipants() != null) {
			nnManId = nnApiData.getParticipants().stream()
					.filter(participant -> participant.getPersonalData().getIdentificationNumber()
							.equals(dossierDB.getDossier().getCandidato().getNumeroDocumento()))
					.findFirst().orElse(new ParticipantsData()).getManId();
		}

		if (nnManId != null) {
			registerEvaluationRequest.setManId(Long.parseLong(nnManId));

			registerEvaluationRequest
					.sum((double) dossierDB.getNewScale());
			
			sendEvaluationAcceptance(registerEvaluationRequest);
		} else {
			log.error("Error in the claim acceptance process: {}", registerEvaluationRequest.toJson());

			// Send emailOperator with error
			emailOperator.enviarMail(
					new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT)).append(StringUtils.SPACE)
							.append(dossierDB.getDossier().getCodigoST()).toString(),
					sp.getProperty(NNSiniestrosMayoresApiConstants.EVALUATION_ACCEPTANCE_FAILED) + StringUtils.LF + sp
							.getProperty(NNSiniestrosMayoresApiConstants.EVALUATION_ACCEPTANCE_FAILED_DNI_NOT_FOUND));	
		}

		return true;
	}

	/**
	 * Forwarding evaluation acceptance action.
	 *
	 * @param nnApiForwardingObject the nn api forwarding object
	 */
	public void forwardingEvaluationAcceptanceAction(NNApiForwardingObject nnApiForwardingObject) {
		Gson g = new Gson();
		RegisterEvaluationRequest registerEvaluationRequest = null;

		try {
			registerEvaluationRequest = g.fromJson(nnApiForwardingObject.getForwardingObject(),
					RegisterEvaluationRequest.class);
		} catch (Exception e) {
			log.error(NNSiniestrosMayoresApiConstants.LOG_MSG_JSON_TRANSFORM_ERROR, e);
		}

		if (registerEvaluationRequest != null) {
			// send objects to NN
			boolean isOk = sendEvaluationAcceptance(registerEvaluationRequest);

			if (isOk) {
				// we delete the register of error table
				new DossierActions().deleteInErrorTable(nnApiForwardingObject.getStCode());

			}
		} else {
			log.error(
					"The system cannot get the evaluation acceptance data (associated to the dossier with the ST code {}) to send to National Nederlanded",
					dossierDB.getDossier().getCodigoST());

			StringBuilder message = new StringBuilder(
					sp.getProperty(NNSiniestrosMayoresApiConstants.NOTIFIED_CLAIMS_FAILED))
					.append(sp.getProperty(NNSiniestrosMayoresApiConstants.FORWARDING_STANDARD_ERROR))
					.append(StringUtils.LF).append(NNSiniestrosMayoresApiConstants.FORWARDING_EVALUATION_PROCESS_ERROR);

			emailItSupport
					.enviarMail(
							new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT))
									.append(StringUtils.SPACE).append(dossierDB.getDossier().getCodigoST()).toString(),
							message.toString());

		}

	}

	/**
	 * Send evaluation acceptance.
	 *
	 * @param registerEvaluationRequest the register evaluation request
	 * @return true, if successful
	 */
	private boolean sendEvaluationAcceptance(RegisterEvaluationRequest registerEvaluationRequest) {
		boolean isOk = false;
		ApiResponseModel<EvaluationResponse> apiResponseModel = null;
		try {

			NNSeniorClaimsApi nnSeniorClaimsApi = new NNSeniorClaimsApi();

			// save in file the request
			new DossierActions().saveRequest(registerEvaluationRequest.toJson(), dossierDB.getDossier().getCodigoST(),
					sp.getProperty(NNSiniestrosMayoresApiConstants.EVALUATION_ACCEPTANCE_FILE_NAME),
					sp.getProperty(NNSiniestrosMayoresApiConstants.URL_BASE_NN_SENIOR_CLAIMS)
							.concat(NNSiniestrosMayoresApiConstants.POLICIES_ENDPOINT)
							.concat(NNSiniestrosMayoresApiConstants.BAR).concat(dossierDB.getDossier().getNumPoliza())
							.concat(NNSiniestrosMayoresApiConstants.CLAIMS_ENDPOINT)
							.concat(NNSiniestrosMayoresApiConstants.BAR).concat(dossierDB.getClaimId())
							.concat(NNSiniestrosMayoresApiConstants.EVALUATIONS_ENDPOINT));

			apiResponseModel = nnSeniorClaimsApi.registerEvaluation(dossierDB.getDossier().getNumPoliza(),
					Long.parseLong(dossierDB.getClaimId()), registerEvaluationRequest);

			// save in file the response
			new DossierActions().saveResponse(NNSiniestrosMayoresApiConstants.HTTP_RESPONSE_CODE
					.concat(String.valueOf(apiResponseModel.getStatusCode()))
					.concat(NNSiniestrosMayoresApiConstants.BREAK_LINE)
					.concat(NNSiniestrosMayoresApiConstants.HTTP_RESPONSE_BODY)
					.concat(apiResponseModel.getBody().toJson()).concat(NNSiniestrosMayoresApiConstants.BREAK_LINE)
					.concat(NNSiniestrosMayoresApiConstants.HTTP_RESPONSE_HEADERS)
					.concat(apiResponseModel.getHeaders()), dossierDB.getDossier().getCodigoST(),
					sp.getProperty(NNSiniestrosMayoresApiConstants.EVALUATION_ACCEPTANCE_FILE_NAME));

			// save in data base
			dbUtils.updateDossier(null, null, null, dossierDB.getDossier(), apiResponseModel.getBody().getInspectNum(),
					null, null, dossierDB.getDossier().getCodigoST());
			log.info(NNSiniestrosMayoresApiConstants.LOG_MSG_EVALUATION_NUM_HAS_BEEN_UPDATED,
					dossierDB.getDossier().getCodigoST());

			// it is not necessary to update dossierDb

			// send mail
			emailOperator.enviarMail(
					new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT)).append(StringUtils.SPACE)
							.append(dossierDB.getDossier().getCodigoST()).toString(),
					sp.getProperty(NNSiniestrosMayoresApiConstants.EVALUATION_ACCEPTANCE_SUCCESS));

			isOk = true;
		} catch (AccessTokenException e) {
			log.error(NNSiniestrosMayoresApiConstants.ACCESS_TOKEN_ERROR, e);

			StringBuilder message = new StringBuilder(
					sp.getProperty(NNSiniestrosMayoresApiConstants.EVALUATION_ACCEPTANCE_FAILED)).append(StringUtils.LF)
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
			log.error(NNSiniestrosMayoresApiConstants.NATIONALE_NEDERLANDEN_API_ERROR,
					dossierDB.getDossier().getCodigoST(), e);

			// save in file the response
			new DossierActions().saveResponse(e.toString(), dossierDB.getDossier().getCodigoST(),
					sp.getProperty(NNSiniestrosMayoresApiConstants.EVALUATION_ACCEPTANCE_FILE_NAME));

			if (e.getMessage().contains("java.net.SocketTimeoutException: timeout")) {
				StringBuilder message = new StringBuilder(
						sp.getProperty(NNSiniestrosMayoresApiConstants.EVALUATION_ACCEPTANCE_FAILED))
						.append(StringUtils.LF)
						.append(sp.getProperty(NNSiniestrosMayoresApiConstants.API_TIME_OUT_FAILED));

				// Send emailOperator with error
				emailOperator.enviarMail(
						new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT))
								.append(StringUtils.SPACE).append(dossierDB.getDossier().getCodigoST()).toString(),
						emailOperator.formatMensaje(message.toString(), null));

				// save in NNApiForwarding table (error table)
				new DossierActions().saveInErrorTable(dossierDB.getDossier().getCodigoST(), dossierDB.getRequestNo(),
						dossierDB.getClaimId(), dossierDB.getDamageSeq(),
						NNSiniestrosMayoresApiConstants.EVALUATION_ACCEPTANCE_FORWARDING,
						registerEvaluationRequest.toJson());
			} else {
				StringBuilder message = new StringBuilder(
						sp.getProperty(NNSiniestrosMayoresApiConstants.EVALUATION_ACCEPTANCE_FAILED))
						.append(StringUtils.LF)
						.append(sp.getProperty(NNSiniestrosMayoresApiConstants.APINN_ERROR));

				// Send emailOperator with error
				emailOperator.enviarMail(
						new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT))
								.append(StringUtils.SPACE).append(dossierDB.getDossier().getCodigoST()).toString(),
						message.toString().concat(StringUtils.LF).concat(sp.getProperty(NNSiniestrosMayoresApiConstants.CONTACT_IT)));

				// traces for IT Support
				String request = StringUtils.LF.concat("endpoint: ")
						.concat(NNSiniestrosMayoresApiConstants.POLICIES_ENDPOINT)
						.concat(NNSiniestrosMayoresApiConstants.BAR).concat(dossierDB.getDossier().getNumPoliza())
						.concat(NNSiniestrosMayoresApiConstants.CLAIMS_ENDPOINT)
						.concat(NNSiniestrosMayoresApiConstants.BAR).concat(dossierDB.getClaimId())
						.concat(NNSiniestrosMayoresApiConstants.EVALUATIONS_ENDPOINT).concat(StringUtils.LF)
						.concat("body: ").concat(StringUtils.LF)
						.concat(apiResponseModel != null ? apiResponseModel.getBody().toJson() : "null");

				// Send emailItSupport with error
				emailItSupport.enviarMail(
						new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT))
								.append(StringUtils.SPACE).append(dossierDB.getDossier().getCodigoST()).toString(),
						emailItSupport.formatMensaje(message.toString().concat(StringUtils.LF), request, e.toString()));

				// save in NNApiForwarding table (error table)
				new DossierActions().saveInErrorTable(dossierDB.getDossier().getCodigoST(), dossierDB.getRequestNo(),
						dossierDB.getClaimId(), dossierDB.getDamageSeq(),
						NNSiniestrosMayoresApiConstants.EVALUATION_ACCEPTANCE_FORWARDING,
						registerEvaluationRequest.toJson());
			}
		} catch (ClassNotFoundException | SQLException e) {
			log.error(NNSiniestrosMayoresApiConstants.LOG_MSG_SQL_DOSSIER_TABLE_ERROR, e);

			StringBuilder message = new StringBuilder(
					sp.getProperty(NNSiniestrosMayoresApiConstants.EVALUATION_ACCEPTANCE_FAILED)).append(StringUtils.LF)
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
			new DossierActions().saveInErrorTable(dossierDB.getDossier().getCodigoST(), dossierDB.getRequestNo(),
					dossierDB.getClaimId(), dossierDB.getDamageSeq(),
					NNSiniestrosMayoresApiConstants.EVALUATION_ACCEPTANCE_FORWARDING,
					registerEvaluationRequest.toJson());
		}
		return isOk;
	}
}
