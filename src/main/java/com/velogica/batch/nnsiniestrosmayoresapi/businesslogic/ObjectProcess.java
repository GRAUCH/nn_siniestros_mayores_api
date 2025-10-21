package com.velogica.batch.nnsiniestrosmayoresapi.businesslogic;

import java.io.IOException;
import java.sql.SQLException;

import javax.xml.rpc.ServiceException;

import org.apache.commons.lang3.StringUtils;

import com.google.gson.Gson;
import com.scortelemed.servicios.Provision;
import com.scortelemed.servicios.TipoProvision;
import com.velogica.batch.nnsiniestrosmayoresapi.config.SingletonProperties;
import com.velogica.batch.nnsiniestrosmayoresapi.constants.NNSiniestrosMayoresApiConstants;
import com.velogica.batch.nnsiniestrosmayoresapi.exceptions.AccessTokenException;
import com.velogica.batch.nnsiniestrosmayoresapi.exceptions.JsonTransformException;
import com.velogica.batch.nnsiniestrosmayoresapi.models.ApiResponseModel;
import com.velogica.batch.nnsiniestrosmayoresapi.models.DossierDB;
import com.velogica.batch.nnsiniestrosmayoresapi.models.NNApiForwardingObject;
import com.velogica.batch.nnsiniestrosmayoresapi.thirdpartyservices.FrontalApi;
import com.velogica.batch.nnsiniestrosmayoresapi.thirdpartyservices.NNSeniorClaimsApi;
import com.velogica.batch.nnsiniestrosmayoresapi.translate.NN2StAndSt2NN;
import com.velogica.batch.nnsiniestrosmayoresapi.utils.DataBaseUtils;
import com.velogica.batch.nnsiniestrosmayoresapi.utils.GSONConverted;
import com.velogica.client.nn_senior.model.ThirdPartiesPolicyItemResponse;
import com.velogica.client.nn_senior_claims.ApiException;
import com.velogica.client.nn_senior_claims.model.DamageModelRequest;
import com.velogica.client.nn_senior_claims.model.DataResponse;
import com.velogica.client.nn_senior_claims.model.RejectDamageModelRequest;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/** The Constant log. */
@Slf4j

/**
 * Instantiates a new object process.
 *
 * @param dossierDB      the dossier DB
 * @param sp             the sp
 * @param dbUtils        the db utils
 * @param emailOperator  the email operator
 * @param emailItSupport the email it support
 * @param nnApiData      the nn api data
 */
@AllArgsConstructor
public class ObjectProcess {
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
	 * Insert object action.
	 *
	 * @param isDummyObject the is dummy object
	 * @return true, if successful
	 */
	public boolean insertObjectAction(boolean isDummyObject) {
		boolean isOk = false;
		 log.info("Sending insert_object_action for codigosSt: ",
                    dossierDB.getDossier().getCodigoST());
		if (dossierDB.getClaimId() != null) {
			DamageModelRequest damageModel = null;
			if (isDummyObject) {
				/**
				 * If isDummyObject is true, it means that the application will be rejected
				 * before being accepted by National Nederlanded. And for an application to be
				 * rejected it must first have an object, be accepted by National Nederlanded
				 * and make a payment. Therefore, the system must create a fictitious object to
				 * be able to perform the other steps
				 */
				damageModel = createDummyDamageModelRequest();

			} else {
				damageModel = createDamageModelRequest();
			}

			if (damageModel != null) {
				isOk = sendInsertOrUpdateObject(Long.valueOf(dossierDB.getClaimId()), damageModel, false);

			}
			// The else flow has been controlled within the createDamageModelRequest method.

		} else {
			log.error("Error when trying to add an object, because the dossier with ST code {} does not have claim id.",
					dossierDB.getDossier().getCodigoST());

			// Send emailOperator with error
			emailOperator.enviarMail(
					new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT)).append(StringUtils.SPACE)
							.append(dossierDB.getDossier().getCodigoST()).toString(),
					sp.getProperty(NNSiniestrosMayoresApiConstants.INSERT_OBJECT_FAILED)
							.concat(sp.getProperty(NNSiniestrosMayoresApiConstants.CLAIM_NOT_NOTIFY_YET)));
		}

		return isOk;

	}

	/**
	 * Creates the damage model request.
	 *
	 * @return the damage model request
	 */
	private DamageModelRequest createDamageModelRequest() {
		DamageModelRequest damageModel = null;
		NN2StAndSt2NN nn2StAndSt2NN = new NN2StAndSt2NN();

		// First we check that
		// dossierDB.getDossier().getListaSiniestros(0).getProvisiones() is a non-null
		// object
		// to avoid the null pointer exception (because if this object is null it means
		// that the user has not
		// added provisions in the crm and it is mandatory for the user to add
		// provisions in the crm ).
		if (dossierDB.getDossier().getListaSiniestros(0).getProvisiones() != null
				&& dossierDB.getDossier().getListaSiniestros(0).getProvisiones().length > 0 && getReserva() != null) {
			damageModel = new DamageModelRequest();
			damageModel.setRequestNo(Integer.valueOf(dossierDB.getRequestNo()));
			damageModel.setInjuryCausedBy(
					Integer.valueOf(dossierDB.getDossier().getListaSiniestros(0).getCodigoCie().getCodigoCie()));
			damageModel.setInitialReserve(0.0);
			damageModel.coverCode(
					nn2StAndSt2NN.getScale(dossierDB.getDossier().getListaSiniestros(0).getCodigoCie().getCodigoCie())
							.getCoverType());
			damageModel.setRiskType(
					nn2StAndSt2NN.getScale(dossierDB.getDossier().getListaSiniestros(0).getCodigoCie().getCodigoCie())
							.getRiskType());
		} else {
			log.error("Error when trying to add an object, because because the user did not add any provision.",
					dossierDB.getDossier().getCodigoST());

			// Send emailOperator with error
			emailOperator.enviarMail(
					new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT)).append(StringUtils.SPACE)
							.append(dossierDB.getDossier().getCodigoST()).toString(),
					sp.getProperty(NNSiniestrosMayoresApiConstants.INSERT_OBJECT_WITHOUT_PROVISION));
		}
		return damageModel;

	}

	/**
	 * Creates the dummy damage model request.
	 * 
	 * This method creates a dummy object, it is necessary to create a dummy object
	 * when the user wants to reject a claim and had only made the notification.
	 * Because the claim had not yet been accepted by National Nederlanded therefore
	 * 
	 * there is no object associated with the claim. And if you want to close the
	 * claim it is mandatory to make a payment, and to make a payment the claim has
	 * to have an associated object. In these cases this method is used to create a
	 * dummy object
	 *
	 * @return the damage model request
	 */
	private DamageModelRequest createDummyDamageModelRequest() {
		DamageModelRequest damageModel = null;
		NN2StAndSt2NN nn2StAndSt2NN = new NN2StAndSt2NN();

		damageModel = new DamageModelRequest();
		damageModel.setRequestNo(Integer.valueOf(dossierDB.getRequestNo()));
		damageModel.setInjuryCausedBy(Integer.valueOf(nn2StAndSt2NN.getScale("123").getEvenCode()));
		damageModel.setInitialReserve(0.0);
		damageModel.coverCode(nn2StAndSt2NN.getScale("123").getCoverType());
		damageModel.setRiskType(nn2StAndSt2NN.getScale("123").getRiskType());
		return damageModel;

	}

	/**
	 * Forwarding insert object action.
	 *
	 * @param nnApiForwardingObject the nn api forwarding object
	 */
	public void forwardingInsertObjectAction(NNApiForwardingObject nnApiForwardingObject, boolean isDummy) {
		// DamageModelRequest damageModel = javaObjectTojson(nnApiForwardingObject);
		DamageModelRequest damageModel = GSONConverted.fromJson(nnApiForwardingObject.getForwardingObject(), DamageModelRequest.class, false, null);

		if (damageModel != null) {
			// send objects to NN
			boolean isOk = sendInsertOrUpdateObject(Long.valueOf(dossierDB.getClaimId()), damageModel, false);

			if (isOk) {
				// we delete the register of error table
				new DossierActions().deleteInErrorTable(nnApiForwardingObject.getStCode());
				new ClaimProcess(dossierDB, sp, dbUtils, emailOperator, emailItSupport, nnApiData).acceptClaimAction();
				new ParticipantProcess(dossierDB, sp, dbUtils, emailOperator, emailItSupport, nnApiData)
						.insertParticipantAction(true);

			}
		} else {
			log.error(
					"The system cannot get the object data (associated to the dossier with the ST code {}) to send to National Nederlanded, so we will have to send a new object to National Nederlanded.",
					dossierDB.getDossier().getCodigoST());

			if (isDummy) {
				// This is a dummy object that is created in the application, so it does not
				// need a special action.
				insertObjectAction(true);
			} else {
				StringBuilder message = new StringBuilder(
						sp.getProperty(NNSiniestrosMayoresApiConstants.NOTIFIED_CLAIMS_FAILED))
						.append(sp.getProperty(NNSiniestrosMayoresApiConstants.FORWARDING_STANDARD_ERROR))
						.append(StringUtils.LF).append(NNSiniestrosMayoresApiConstants.FORWARDING_INSERT_OBJECT_ERROR);

				emailItSupport.enviarMail(
						new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT))
								.append(StringUtils.SPACE).append(dossierDB.getDossier().getCodigoST()).toString(),
						message.toString());

				insertObjectAction(false);
			}
		}
	}

	/**
	 * Send object action.
	 *
	 * @param claimId     the claim id
	 * @param damageModel the damage model
	 * @param isModified  the is modified
	 * @return true, if successful
	 */
	private boolean sendInsertOrUpdateObject(long claimId, DamageModelRequest damageModel, boolean isModified) {
		boolean isOk = false;
		String damageSequence = dossierDB.getDamageSeq();
		String bodyMailmsg = null;
		ApiResponseModel<DataResponse> damageResponse = null;
		Provision provisionToUpdated = null;

		try {
			NNSeniorClaimsApi nnSeniorClaimsApi = new NNSeniorClaimsApi();

			// save in file the request
			new DossierActions().saveRequest(damageModel.toJson(), dossierDB.getDossier().getCodigoST(),
					sp.getProperty(NNSiniestrosMayoresApiConstants.INSERT_OBJECT_FILE_NAME),
					sp.getProperty(NNSiniestrosMayoresApiConstants.URL_BASE_NN_SENIOR_CLAIMS)
							.concat(NNSiniestrosMayoresApiConstants.POLICIES_ENDPOINT)
							.concat(NNSiniestrosMayoresApiConstants.BAR).concat(dossierDB.getDossier().getNumPoliza())
							.concat(NNSiniestrosMayoresApiConstants.CLAIMS_ENDPOINT)
							.concat(NNSiniestrosMayoresApiConstants.BAR).concat(dossierDB.getClaimId())
							.concat(NNSiniestrosMayoresApiConstants.OBJECTS_ENDPOINT));

			damageResponse = nnSeniorClaimsApi.insertObject(dossierDB.getDossier().getNumPoliza(), claimId,
					damageModel);

			// save in file the response
			new DossierActions().saveResponse(NNSiniestrosMayoresApiConstants.HTTP_RESPONSE_CODE
					.concat(String.valueOf(damageResponse.getStatusCode()))
					.concat(NNSiniestrosMayoresApiConstants.BREAK_LINE)
					.concat(NNSiniestrosMayoresApiConstants.HTTP_RESPONSE_BODY)
					.concat(damageResponse.getBody().toJson()).concat(NNSiniestrosMayoresApiConstants.BREAK_LINE)
					.concat(NNSiniestrosMayoresApiConstants.HTTP_RESPONSE_HEADERS).concat(damageResponse.getHeaders()),
					dossierDB.getDossier().getCodigoST(),
					sp.getProperty(NNSiniestrosMayoresApiConstants.INSERT_OBJECT_FILE_NAME));

			// To check if the request sent to National Nederlanded is a modification or an
			// insertion.
			if (isModified) {
				bodyMailmsg = sp.getProperty(NNSiniestrosMayoresApiConstants.MODIFIED_OBJECT_SUCCESS);
			} else {
				bodyMailmsg = sp.getProperty(NNSiniestrosMayoresApiConstants.INSERT_OBJECT_SUCCESS);
			}


			//update the initial reserve of the Newco telemed provision with the initial reserve of the Nationale Nederlanded provision.
			provisionToUpdated = getReserva();
			
			if (provisionToUpdated != null) {
				provisionToUpdated.setImporte(String.valueOf(damageResponse.getBody().getInitialReserveCalculated()));
				//update crm provision
				new FrontalApi(sp.getProperty("pass"), sp.getProperty("domain"), sp.getProperty("Ou"),
							sp.getProperty("user_crm")).updateCrmProvision(dossierDB.getDossier().getListaSiniestros(0),provisionToUpdated);	
			}

			// update db. It only updates the dossierjson and newScale, if the provision is of type damage otherwise not (this means provisionToUpdated != null).
			dbUtils.updateDossier(null, null, damageResponse.getBody().getClaimObjSeq(), provisionToUpdated != null ? dossierDB.getDossier() : null, null, null, provisionToUpdated != null ? Double.valueOf(provisionToUpdated.getImporte()) : null,
					dossierDB.getDossier().getCodigoST());
			log.info(NNSiniestrosMayoresApiConstants.LOG_MSG_DAMAGE_SEQ_HAS_BEEN_UPDATED,
					dossierDB.getDossier().getCodigoST());


			// update dossierDb to send by email
			// dossierDB.setDamageSeq(damageResponse.getBody().getClaimObjSeq().toString());

			// Send emailOperator
			emailOperator.enviarMail(
					new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT)).append(StringUtils.SPACE)
							.append(dossierDB.getDossier().getCodigoST()).toString(),
					new StringBuilder(bodyMailmsg).toString());

			isOk = true;
		} catch (AccessTokenException e) {
			log.error(NNSiniestrosMayoresApiConstants.ACCESS_TOKEN_ERROR, e);

			if (isModified) {
				bodyMailmsg = NNSiniestrosMayoresApiConstants.MODIFIED_OBJECT_FAILED;
			} else {
				bodyMailmsg = NNSiniestrosMayoresApiConstants.INSERT_OBJECT_FAILED;
			}

			StringBuilder message = new StringBuilder(sp.getProperty(bodyMailmsg)).append(StringUtils.LF)
					.append(sp.getProperty(NNSiniestrosMayoresApiConstants.TOKEN_NN_FAILED));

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
					emailItSupport.formatMensaje(message.toString().concat(StringUtils.LF), e.toString()));

			// not NN api response yet
		} catch (ApiException e) {
			log.error(NNSiniestrosMayoresApiConstants.NATIONALE_NEDERLANDEN_API_ERROR, "object",
					dossierDB.getDossier().getCodigoST(), e);

			// save in file the response
			new DossierActions().saveResponse(e.toString(), dossierDB.getDossier().getCodigoST(),
					sp.getProperty(NNSiniestrosMayoresApiConstants.INSERT_OBJECT_FILE_NAME));

			String action = null;
			if (isModified) {
				bodyMailmsg = NNSiniestrosMayoresApiConstants.MODIFIED_OBJECT_FAILED;
				action = NNSiniestrosMayoresApiConstants.MODIFY_OBJECT_FORWARDING;
			} else {
				bodyMailmsg = NNSiniestrosMayoresApiConstants.INSERT_OBJECT_FAILED;
				action = NNSiniestrosMayoresApiConstants.INSERT_OBJECT_FORWARDING;
			}

			if (e.getMessage().contains("java.net.SocketTimeoutException: timeout")) {
				StringBuilder message = new StringBuilder(sp.getProperty(bodyMailmsg)).append(StringUtils.LF)
						.append(sp.getProperty(NNSiniestrosMayoresApiConstants.API_TIME_OUT_FAILED));

				// Send emailOperator with error
				emailOperator.enviarMail(
						new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT))
								.append(StringUtils.SPACE).append(dossierDB.getDossier().getCodigoST()).toString(),
						message.toString());
				
				// save in NNApiForwarding table (error table)
				new DossierActions().saveInErrorTable(dossierDB.getDossier().getCodigoST(), dossierDB.getRequestNo(),
						dossierDB.getClaimId(), damageSequence, action, damageModel.toJson());

			} else {
				StringBuilder message = new StringBuilder(sp.getProperty(bodyMailmsg)).append(StringUtils.LF)
						.append(saveSpecificErrorAndReturnErrorMessage(e));

				// Send emailOperator with error
				emailOperator.enviarMail(
						new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT))
								.append(StringUtils.SPACE).append(dossierDB.getDossier().getCodigoST()).toString(),
						message.toString().concat(sp.getProperty(NNSiniestrosMayoresApiConstants.CONTACT_IT)));

				// traces for IT Support
				String request = StringUtils.LF.concat("endpoint: ")
						.concat(sp.getProperty(NNSiniestrosMayoresApiConstants.URL_BASE_NN_SENIOR_CLAIMS))
						.concat(NNSiniestrosMayoresApiConstants.POLICIES_ENDPOINT)
						.concat(NNSiniestrosMayoresApiConstants.BAR).concat(dossierDB.getDossier().getNumPoliza())
						.concat(NNSiniestrosMayoresApiConstants.CLAIMS_ENDPOINT)
						.concat(NNSiniestrosMayoresApiConstants.BAR).concat(dossierDB.getClaimId())
						.concat(NNSiniestrosMayoresApiConstants.OBJECTS_ENDPOINT).concat(StringUtils.LF)
						.concat("body: ").concat(StringUtils.LF)
						.concat(damageResponse != null ? damageResponse.getBody().toJson() : "null");

				// Send emailItSupport with error
				emailItSupport.enviarMail(
						new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT))
								.append(StringUtils.SPACE).append(dossierDB.getDossier().getCodigoST()).toString(),
						emailItSupport.formatMensaje(message.toString().concat(StringUtils.LF), request, e.toString()));

				// save in NNApiForwarding table (error table)
				new DossierActions().saveInErrorTable(dossierDB.getDossier().getCodigoST(), dossierDB.getRequestNo(),
						dossierDB.getClaimId(), damageSequence, action, damageModel.toJson());
			}
		} catch (JsonTransformException e) {
			log.error(new StringBuilder("The dossier with code").append(dossierDB.getDossier().getCodigoST()).append(
					"has given error when trying to transform the json to object, for this reason it cannot be saved in the forwarding table to automatically forward it to Nederlanded National ,we must forward the dossier by hand.")
					.append(StringUtils.LF).append(e.toString()).toString());

			if (isModified) {
				bodyMailmsg = NNSiniestrosMayoresApiConstants.MODIFIED_OBJECT_FAILED;
			} else {
				bodyMailmsg = NNSiniestrosMayoresApiConstants.INSERT_OBJECT_FAILED;
			}

			StringBuilder message = new StringBuilder(sp.getProperty(bodyMailmsg)).append(StringUtils.LF)
					.append(sp.getProperty(NNSiniestrosMayoresApiConstants.JSON_TRANSFORM_ERROR));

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
											.concat(NNSiniestrosMayoresApiConstants.JSON_TO_TRANSFORM))
							.concat(StringUtils.LF)
							.concat(damageResponse != null ? damageResponse.getBody().toJson() : "null"));

		} catch (SQLException | ClassNotFoundException e) {
			log.error(NNSiniestrosMayoresApiConstants.LOG_MSG_SQL_DOSSIER_TABLE_ERROR, e);

			String action = null;
			if (isModified) {
				bodyMailmsg = NNSiniestrosMayoresApiConstants.MODIFIED_OBJECT_FAILED;
				action = NNSiniestrosMayoresApiConstants.MODIFY_OBJECT_FORWARDING;
			} else {
				bodyMailmsg = NNSiniestrosMayoresApiConstants.INSERT_OBJECT_FAILED;
				action = NNSiniestrosMayoresApiConstants.INSERT_OBJECT_FORWARDING;
			}

			StringBuilder message = new StringBuilder(sp.getProperty(bodyMailmsg)).append(StringUtils.LF)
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
							.concat(StringUtils.LF).concat(damageResponse.getBody().toJson()));

			// save in NNApiForwarding table (error table)
			new DossierActions().saveInErrorTable(dossierDB.getDossier().getCodigoST(), dossierDB.getRequestNo(),
					dossierDB.getClaimId(), damageSequence, action, damageModel.toJson());		
		} catch (ServiceException | IOException e) {
			log.error("Error when trying to update the import of provision with id provision {} in Microsoft Dynamic: {}", provisionToUpdated.getIdProvision(),
					e);
			
			if (isModified) {
				bodyMailmsg = NNSiniestrosMayoresApiConstants.MODIFIED_OBJECT_FAILED;
			} else {
				bodyMailmsg = NNSiniestrosMayoresApiConstants.INSERT_OBJECT_FAILED;
			}


			StringBuilder message = new StringBuilder(sp.getProperty(bodyMailmsg)).append(StringUtils.LF)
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
					emailItSupport
							.formatMensaje(message.toString().concat(StringUtils.LF),
									e.toString().concat(StringUtils.LF)));
			
			// save in NNApiForwarding table (error table)
			provisionToUpdated.setImporte(String.valueOf(damageModel.getInitialReserve()));
			new DossierActions().saveInErrorTable(dossierDB.getDossier().getCodigoST(), dossierDB.getRequestNo(),
			dossierDB.getClaimId(), damageSequence, NNSiniestrosMayoresApiConstants.CRM_PROVISION_UPDATE_FORWARDING, GSONConverted.toJSONString(provisionToUpdated, Provision.class, null));	

		}

		return isOk;

	}


	public void forwardingUpdateCrmProvision(NNApiForwardingObject nnApiForwardingObject) {
		//DamageModelRequest damageModel = javaObjectTojson(nnApiForwardingObject,DamageModelRequest.class);
		Provision provisionToUpdated = GSONConverted.fromJson(nnApiForwardingObject.getForwardingObject(), Provision.class, true, null);

		if (provisionToUpdated != null) {

			// Provision provisionToUpdated = null;
			// for (Provision provision : dossierDB.getDossier().getListaSiniestros(0).getProvisiones()) {
			// 	if (provision.getIdProvision().equals(crmProvisionLastDate.getIdProvision())) {
			// 		provision.setImporte(String.valueOf(crmProvisionLastDate.getImporte()));
			// 		provisionToUpdated = provision;
			// 	}
			// }
			
			
			try {
				//update crm provision
				new FrontalApi(sp.getProperty("pass"), sp.getProperty("domain"), sp.getProperty("Ou"),
							sp.getProperty("user_crm")).updateCrmProvision(dossierDB.getDossier().getListaSiniestros(0), provisionToUpdated);
				
				// we delete the register of error table
				new DossierActions().deleteInErrorTable(nnApiForwardingObject.getStCode());
			} catch (ServiceException | IOException e) {
				log.error("Error when trying to update the import of provision with id provision {} in Microsoft Dynamic: {}", provisionToUpdated.getIdProvision(),
					e);
			
					StringBuilder message = new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.INSERTORUPDATE_OBJECT_UPDATE_CRM_FAILED))
					.append(StringUtils.LF)
					.append(sp.getProperty(NNSiniestrosMayoresApiConstants.CRM_CONNECTION_FAILED));

					

					// Send emailOperator with error
					emailOperator.enviarMail(
							new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT)).append(StringUtils.SPACE)
									.append(dossierDB.getDossier().getCodigoST()).toString(),
							emailOperator.formatMensaje(message.toString().concat(StringUtils.LF)
									.concat(sp.getProperty(NNSiniestrosMayoresApiConstants.CONTACT_IT)), e.toString()));

				//we check if try resend five times 
				if (nnApiForwardingObject.getRetriesNumber() >=5 ) {
					// Send emailItSupport with error
					emailItSupport.enviarMail(
						new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT))
						.append(StringUtils.SPACE)
						.append(dossierDB.getDossier().getCodigoST()).toString(),
						emailItSupport
								.formatMensaje(
									message.toString()
										.concat(StringUtils.LF)										
										.concat(NNSiniestrosMayoresApiConstants.INSERTORMODIFY_OBJECT_UPDATE_CRM)
										.replace("[valor]", provisionToUpdated.getImporte())
										.replace("[idProvision]", provisionToUpdated.getIdProvision()),
									e.toString().concat(StringUtils.LF)
								)
					);
					
					// we delete the register of error table
					new DossierActions().deleteInErrorTable(nnApiForwardingObject.getStCode());

				}
			}
			// we delete the register of error table
			new DossierActions().deleteInErrorTable(nnApiForwardingObject.getStCode());

		} else {
			// log.error(
			// 		"The system cannot get provision",
			// 		dossierDB.getDossier().getCodigoST());

			//TODO Si se llega a este punto significa que no se pudo guardar bien la provisin para actualizar el crm con el importe de NN
			// pero tenemos en el dossier el valor que hacemos:
			// - no hacemos nada
			// - enviamos un mennsaje a soporte indicando que lo tienen en el dossier
			// - intentamos actualizar desde el dossier

			// Nota: no deberia pasar por aqui
		}
	}

	/**
	 * Modify object action.
	 * 
	 * There aren't any endpoint to modify object in NN Senior Claims api,
	 * therefore, the modify object action will be reject object and then insert
	 * object
	 *
	 * @return true, if successful
	 */
	public boolean modifyObjectAction() {
		boolean isOk = false;
		if (dossierDB.getClaimId() != null && dossierDB.getDamageSeq() != null) {
			DamageModelRequest damageModel = createDamageModelRequest();
			String damageSequence = dossierDB.getDamageSeq();

			if (damageModel != null) {

				// If insert object endpoint worked, reject object endpoint will be call
				if (sendInsertOrUpdateObject(Long.valueOf(dossierDB.getClaimId()), damageModel, true) && !damageSequence.equals("0")) {

					RejectDamageModelRequest rejectDamageModelRequest = new RejectDamageModelRequest();

					rejectDamageModelRequest.setRefuseCode(1);

					/*
					 * If the object rejection endpoint has worked, send an emailOperator to the
					 * user indicating that the object has been modified.
					 */
					isOk = sendRejectObject(rejectDamageModelRequest, damageSequence);

				}
			} else {
				log.error("Error when trying to modify an object, because the dossier has no supply in crm",
						dossierDB.getDossier().getCodigoST());

				// Send emailOperator with error
				emailOperator.enviarMail(
						new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT))
								.append(StringUtils.SPACE).append(dossierDB.getDossier().getCodigoST()).toString(),
						sp.getProperty(NNSiniestrosMayoresApiConstants.MODIFY_OBJECT_WITHOUT_PROVISION));
			}
		} else {
			// log
			log.error(
					"The system cannot modify the object because the claim identifier or the damage sequence, associated to the dossier with the ST code {}, is null or both.",
					dossierDB.getDossier().getCodigoST());

			// Send emailOperator with error
			emailOperator.enviarMail(
					new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT)).append(StringUtils.SPACE)
							.append(dossierDB.getDossier().getCodigoST()).toString(),
					new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.MODIFIED_OBJECT_FAILED)
							.concat(StringUtils.LF)
							.concat(sp.getProperty(NNSiniestrosMayoresApiConstants.OBJECT_NOT_ADD_YET))).toString());

			// Send emailItSupport with error
			StringBuilder message = new StringBuilder(
					sp.getProperty(NNSiniestrosMayoresApiConstants.MODIFIED_OBJECT_FAILED)).append(StringUtils.LF)
					.append(sp.getProperty(NNSiniestrosMayoresApiConstants.OBJECT_NOT_ADD_YET));
			emailItSupport.enviarMail(
					new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT)).append(StringUtils.SPACE)
							.append(dossierDB.getDossier().getCodigoST()).toString(),
					emailItSupport.formatMensaje(message.toString().concat(StringUtils.LF),
							"Este error no debería haber ocurrido porque esta fallando al intentar actualizar un objeto que o esta a nulo el id del objeto o esta a nulo el id del siniestro, con lo cual no tiene sentido, revisar la calse:ObjectProcess, metodo: modifyObjectAction"));
		}

		return isOk;
	}

	/**
	 * Forwarding modify object action.
	 *
	 * @param nnApiForwardingObject the nn api forwarding object
	 */
	public void forwardingModifyObjectAction(NNApiForwardingObject nnApiForwardingObject) {
		// DamageModelRequest damageModel = javaObjectTojson(nnApiForwardingObject);
		DamageModelRequest damageModel = GSONConverted.fromJson(nnApiForwardingObject.getForwardingObject(), DamageModelRequest.class, false, null);

		if (damageModel != null) {
			// send insert to NN
			if (sendInsertOrUpdateObject(Long.valueOf(dossierDB.getClaimId()), damageModel, true)) {

				// if the insert object works fine, first we delete the record from the
				// forwarding table
				new DossierActions().deleteInErrorTable(nnApiForwardingObject.getStCode());

				RejectDamageModelRequest rejectDamageModelRequest = new RejectDamageModelRequest();

				rejectDamageModelRequest.setRefuseCode(1);

				// send reject to NN
				sendRejectObject(rejectDamageModelRequest, nnApiForwardingObject.getDamageSequence());

			}

		} else {
			log.error(
					"The system cannot obtain the object data (associated to the dossier with the ST code {}) to send it to National Nederlanded, so we will have to send a new object to modify the previous object to National Nederlanded",
					dossierDB.getDossier().getCodigoST());

			StringBuilder message = new StringBuilder(
					sp.getProperty(NNSiniestrosMayoresApiConstants.NOTIFIED_CLAIMS_FAILED))
					.append(sp.getProperty(NNSiniestrosMayoresApiConstants.FORWARDING_STANDARD_ERROR))
					.append(StringUtils.LF).append(NNSiniestrosMayoresApiConstants.FORWARDING_MODIFY_OBJECT_ERROR);

			emailItSupport.enviarMail(
					new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT)).append(StringUtils.SPACE)
							.append(dossierDB.getDossier().getCodigoST()).toString(),
					message.toString());
		}
	}

	/**
	 * Forwarding cancel object.
	 *
	 * @param nnApiForwardingObject the nn api forwarding object
	 */
	public void forwardingCancelObject(NNApiForwardingObject nnApiForwardingObject) {
		Gson g = new Gson();
		RejectDamageModelRequest rejectDamageModelRequest = null;

		try {
			rejectDamageModelRequest = g.fromJson(nnApiForwardingObject.getForwardingObject(),
					RejectDamageModelRequest.class);
		} catch (Exception e) {
			log.error(NNSiniestrosMayoresApiConstants.LOG_MSG_JSON_TRANSFORM_ERROR, e);
		}

		if (rejectDamageModelRequest != null) {
			// send objects to NN
			if (sendRejectObject(rejectDamageModelRequest, nnApiForwardingObject.getDamageSequence())) {
				// we delete the register of error table
				new DossierActions().deleteInErrorTable(nnApiForwardingObject.getStCode());
			}

		} else {
			log.error(
					"The system cannot obtain the data to cancel object (associated to the dossier with the ST code {}) to send it to National Nederlanded, so we can't  cancel the object.",
					dossierDB.getDossier().getCodigoST());

			StringBuilder message = new StringBuilder(
					sp.getProperty(NNSiniestrosMayoresApiConstants.NOTIFIED_CLAIMS_FAILED))
					.append(sp.getProperty(NNSiniestrosMayoresApiConstants.FORWARDING_STANDARD_ERROR))
					.append(StringUtils.LF).append(NNSiniestrosMayoresApiConstants.FORWARDING_CANCEL_OBJECT_ERROR);

			emailItSupport.enviarMail(
					new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT)).append(StringUtils.SPACE)
							.append(dossierDB.getDossier().getCodigoST()).toString(),
					message.toString());
		}

	}

	/**
	 * Send reject object.
	 *
	 * @param rejectDamageModelRequest the reject damage model request
	 * @param damageSequence           the damage sequence
	 * @return true, if successful
	 */
	private boolean sendRejectObject(RejectDamageModelRequest rejectDamageModelRequest, String damageSequence) {
		boolean isOk = false;
		ApiResponseModel<Void> damageResponse = null;
		try {
			NNSeniorClaimsApi nnSeniorClaimsApi = new NNSeniorClaimsApi();

			// save in file the request
			new DossierActions().saveRequest(rejectDamageModelRequest.toJson(), dossierDB.getDossier().getCodigoST(),
					sp.getProperty(NNSiniestrosMayoresApiConstants.REJECT_OBJECT_FILE_NAME),
					sp.getProperty(NNSiniestrosMayoresApiConstants.URL_BASE_NN_SENIOR_CLAIMS)
							.concat(NNSiniestrosMayoresApiConstants.POLICIES_ENDPOINT)
							.concat(NNSiniestrosMayoresApiConstants.BAR).concat(dossierDB.getDossier().getNumPoliza())
							.concat(NNSiniestrosMayoresApiConstants.CLAIMS_ENDPOINT)
							.concat(NNSiniestrosMayoresApiConstants.BAR).concat(dossierDB.getClaimId())
							.concat(NNSiniestrosMayoresApiConstants.OBJECTS_ENDPOINT)
							.concat(NNSiniestrosMayoresApiConstants.BAR).concat(damageSequence)
							.concat(NNSiniestrosMayoresApiConstants.STATUS_ENDPOINT));

			damageResponse = nnSeniorClaimsApi.rejectObject(dossierDB.getDossier().getNumPoliza(),
					Long.valueOf(dossierDB.getClaimId()), Long.valueOf(damageSequence), rejectDamageModelRequest);

			// save in file the response
			new DossierActions().saveResponse(NNSiniestrosMayoresApiConstants.HTTP_RESPONSE_CODE
					.concat(String.valueOf(damageResponse.getStatusCode()))
					.concat(NNSiniestrosMayoresApiConstants.BREAK_LINE)
					.concat(NNSiniestrosMayoresApiConstants.HTTP_RESPONSE_BODY).concat("no-content")
					.concat(NNSiniestrosMayoresApiConstants.BREAK_LINE)
					.concat(NNSiniestrosMayoresApiConstants.HTTP_RESPONSE_HEADERS).concat(damageResponse.getHeaders()),
					dossierDB.getDossier().getCodigoST(),
					sp.getProperty(NNSiniestrosMayoresApiConstants.REJECT_OBJECT_FILE_NAME));

			// save in data base
			dbUtils.updateDossier(null, null, null, dossierDB.getDossier(), null, null, null,
					dossierDB.getDossier().getCodigoST());
			log.info(NNSiniestrosMayoresApiConstants.LOG_MSG_DAMAGE_SEQ_HAS_BEEN_UPDATED,
					dossierDB.getDossier().getCodigoST());

			// it is not necessary to update dossierDb

			// Send emailOperator
			emailOperator.enviarMail(
					new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT)).append(StringUtils.SPACE)
							.append(dossierDB.getDossier().getCodigoST()).toString(),
					new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.REJECT_OBJECT_SUCCESS))
							.toString());

			isOk = true;
		} catch (AccessTokenException e) {
			log.error(NNSiniestrosMayoresApiConstants.ACCESS_TOKEN_ERROR, e);

			StringBuilder message = new StringBuilder(
					sp.getProperty(NNSiniestrosMayoresApiConstants.REJECT_OBJECT_FAILED)).append(StringUtils.LF)
					.append(sp.getProperty(NNSiniestrosMayoresApiConstants.TOKEN_NN_FAILED));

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
					emailItSupport.formatMensaje(message.toString().concat(StringUtils.LF), e.toString()));

			// not NN api response yet
		} catch (ApiException e) {
			log.error(NNSiniestrosMayoresApiConstants.NATIONALE_NEDERLANDEN_API_ERROR, "object",
					dossierDB.getDossier().getCodigoST(), e);

			// save in file the response
			new DossierActions().saveResponse(e.toString(), dossierDB.getDossier().getCodigoST(),
					sp.getProperty(NNSiniestrosMayoresApiConstants.REJECT_OBJECT_FILE_NAME));

			if (e.getMessage().contains("java.net.SocketTimeoutException: timeout")) {
				StringBuilder message = new StringBuilder(
						sp.getProperty(NNSiniestrosMayoresApiConstants.REJECT_OBJECT_FAILED)).append(StringUtils.LF)
						.append(sp.getProperty(NNSiniestrosMayoresApiConstants.API_TIME_OUT_FAILED));

				// Send emailOperator with error
				emailOperator.enviarMail(
						new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT))
								.append(StringUtils.SPACE).append(dossierDB.getDossier().getCodigoST()).toString(),
						emailOperator.formatMensaje(message.toString(), null));
				
			    // save in NNApiForwarding table (error table)
				new DossierActions().saveInErrorTable(dossierDB.getDossier().getCodigoST(), dossierDB.getRequestNo(),
				dossierDB.getClaimId(), damageSequence,
				NNSiniestrosMayoresApiConstants.CANCEL_OBJECT_FORWARDING, rejectDamageModelRequest.toJson());
			} else {
				StringBuilder message = new StringBuilder(
						sp.getProperty(NNSiniestrosMayoresApiConstants.REJECT_OBJECT_FAILED))
						.append(StringUtils.LF)
						.append(sp.getProperty(NNSiniestrosMayoresApiConstants.APINN_ERROR));

				// Send emailOperator with error
				emailOperator.enviarMail(
						new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT))
								.append(StringUtils.SPACE).append(dossierDB.getDossier().getCodigoST()).toString(),
						message.append(StringUtils.LF).append(NNSiniestrosMayoresApiConstants.CONTACT_IT).toString());

				// traces for IT Support
				String request = StringUtils.LF.concat("endpoint: ")
						.concat(sp.getProperty(NNSiniestrosMayoresApiConstants.URL_BASE_NN_SENIOR_CLAIMS))
						.concat(NNSiniestrosMayoresApiConstants.POLICIES_ENDPOINT)
						.concat(NNSiniestrosMayoresApiConstants.BAR).concat(dossierDB.getDossier().getNumPoliza())
						.concat(NNSiniestrosMayoresApiConstants.CLAIMS_ENDPOINT)
						.concat(NNSiniestrosMayoresApiConstants.BAR).concat(dossierDB.getClaimId())
						.concat(NNSiniestrosMayoresApiConstants.OBJECTS_ENDPOINT)
						.concat(NNSiniestrosMayoresApiConstants.BAR).concat(damageSequence)
						.concat(NNSiniestrosMayoresApiConstants.STATUS_ENDPOINT).concat(StringUtils.LF).concat("body: ")
						.concat(StringUtils.LF).concat(rejectDamageModelRequest.toJson());
				
				// Send emailItSupport with error
				emailItSupport.enviarMail(
						new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT))
								.append(StringUtils.SPACE).append(dossierDB.getDossier().getCodigoST()).toString(),
						emailItSupport.formatMensaje(message.toString().concat(StringUtils.LF), request, e.toString()));
				
				// save in NNApiForwarding table (error table)
				new DossierActions().saveInErrorTable(dossierDB.getDossier().getCodigoST(), dossierDB.getRequestNo(),
				dossierDB.getClaimId(), damageSequence,
				NNSiniestrosMayoresApiConstants.CANCEL_OBJECT_FORWARDING, rejectDamageModelRequest.toJson());
			}

		} catch (SQLException | ClassNotFoundException e) {
			log.error(NNSiniestrosMayoresApiConstants.LOG_MSG_SQL_DOSSIER_TABLE_ERROR, e);

			// Send emailOperator with error
			emailOperator.enviarMail(
					new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT)).append(StringUtils.SPACE)
							.append(dossierDB.getDossier().getCodigoST()).toString(),
					new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.REJECT_OBJECT_FAILED)).toString());

			StringBuilder message = new StringBuilder(
					sp.getProperty(NNSiniestrosMayoresApiConstants.REJECT_OBJECT_FAILED)).append(StringUtils.LF)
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
									e.toString().concat(StringUtils.LF)
											.concat(NNSiniestrosMayoresApiConstants.API_RETURN_DATA))
							.concat(StringUtils.LF).concat("no-content"));

			// save in NNApiForwarding table (error table)
			new DossierActions().saveInErrorTable(dossierDB.getDossier().getCodigoST(), dossierDB.getRequestNo(),
					dossierDB.getClaimId(), damageSequence, NNSiniestrosMayoresApiConstants.CANCEL_OBJECT_FORWARDING,
					rejectDamageModelRequest.toJson());
		}

		return isOk;

	}

	/**
	 * Gets the reserva. 
	 * 
	 * Get the last reservation (Provision).
	 *
	 * @return the reserva
	 */
	private Provision getReserva() {
		Provision provisionReturned = null;
		String lastDate = "";
		if (dossierDB.getDossier().getListaSiniestros(0).getProvisiones().length > 0) {
			for (int i = 0; i < dossierDB.getDossier().getListaSiniestros(0).getProvisiones().length; i++) {
				Provision provision = dossierDB.getDossier().getListaSiniestros(0).getProvisiones(i);
				if (TipoProvision.RESERVA_SINIESTRO.equals(provision.getTipoProvision())) {
					if ("".equals(lastDate) || provision.getFechaProvision().compareTo(lastDate) > 0) {
						provisionReturned = provision;
						lastDate = provision.getFechaProvision();
					}
				}
			}
		}
		return provisionReturned;
	}

	
	/** 
	 * Save specific error and return error message
	 * @param e
	 * @return String
	 */
	private String saveSpecificErrorAndReturnErrorMessage(ApiException e) {
		String emailMessage = null;

		if (e.getMessage().contains("There is already a claim for this policy on the same event date")) {
			emailMessage = sp.getProperty(NNSiniestrosMayoresApiConstants.OBJECT_SAME_EVENT_DATE);

		}else {
			emailMessage = sp.getProperty(NNSiniestrosMayoresApiConstants.APINN_ERROR);
		}

		return emailMessage;
	}

}
