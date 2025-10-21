package com.velogica.batch.nnsiniestrosmayoresapi.businesslogic;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import com.scortelemed.servicios.TipoTelefono;
import com.velogica.batch.nnsiniestrosmayoresapi.config.SingletonProperties;
import com.velogica.batch.nnsiniestrosmayoresapi.constants.NNSiniestrosMayoresApiConstants;
import com.velogica.batch.nnsiniestrosmayoresapi.exceptions.AccessTokenException;
import com.velogica.batch.nnsiniestrosmayoresapi.models.ApiResponseModel;
import com.velogica.batch.nnsiniestrosmayoresapi.models.DossierDB;
import com.velogica.batch.nnsiniestrosmayoresapi.models.NNApiForwardingObject;
import com.velogica.batch.nnsiniestrosmayoresapi.thirdpartyservices.NNSeniorClaimsApi;
import com.velogica.batch.nnsiniestrosmayoresapi.utils.DataBaseUtils;
import com.velogica.client.nn_senior.model.ThirdPartiesPolicyItemResponse;
import com.velogica.client.nn_senior_claims.ApiException;
import com.velogica.client.nn_senior_claims.model.AddParticipantsRequest;
import com.velogica.client.nn_senior_claims.model.AddParticipantsResponse;
import com.velogica.client.nn_senior_claims.model.AddressModel;
import com.velogica.client.nn_senior_claims.model.ContactModel;
import com.velogica.client.nn_senior_claims.model.ParticipantModel;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/** The Constant log. */
@Slf4j

/**
 * Instantiates a new participant process.
 *
 * @param dossierDB      the dossier DB
 * @param sp             the sp
 * @param dbUtils        the db utils
 * @param emailOperator  the email operator
 * @param emailItSupport the email it support
 * @param nnApiData      the nn api data
 */
@AllArgsConstructor

public class ParticipantProcess {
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
	 * Insert participant action.
	 * 
	 * This method fills in the participant's data and calls the method that will
	 * add the participant to the National Nederlanded api.
	 * 
	 * This method can insert standard participants, which are participants that can
	 * be obtained from the National Nederlanded api, or special participants that
	 * cannot be obtained from the National Nederlanded api (at the moment there is
	 * only one special participant, which is Newco Telemed). We use a boolean
	 * variable to check if it is a standard or special participant.
	 *
	 * @param isSpecialParticipant the is special participant
	 * @return true, if successful
	 */
	public boolean insertParticipantAction(boolean isSpecialParticipant) {

		AddParticipantsRequest participantsRequest = null;

		List<ParticipantModel> lsParticipantModels = new ArrayList<>();

		// is checked to see if he/she/ is a special participant
		if (isSpecialParticipant) {
			// Newco Telemed participant
			lsParticipantModels.add(fillNewcoTelemedParticipant());
		} else {
			ParticipantModel participantTmp = fillStandardParticipant();
			// The error message is sent in the fillStandardParticipant method
			if (participantTmp != null) {
				lsParticipantModels.add(participantTmp);
			}
		}

		// To check that the list of participants is not empty and is not null
		if (!CollectionUtils.isEmpty(lsParticipantModels)) {
			participantsRequest = new AddParticipantsRequest();
			participantsRequest.setParticipants(lsParticipantModels);
			// send participant to NN
			sendParticipant(participantsRequest);
		}

		// If the insert participant action has failed, the system must continue with
		// other actions, so an error never occurs.
		return true;
	}

	/**
	 * Fill standard participant.
	 *
	 * @return the participant model
	 */
	private ParticipantModel fillStandardParticipant() {
		//It was checked that the IBAN is not null.
		if (dossierDB.getDossier().getCandidato().getIban() == null) {
			log.error("Error: this participant hasn't got IBAN");

			// Send emailOperator with error
			emailOperator.enviarMail(
					new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT)).append(StringUtils.SPACE)
							.append(dossierDB.getDossier().getCodigoST()).toString(),
					sp.getProperty(NNSiniestrosMayoresApiConstants.INSERT_PARTICIPANT_FAILED_WITHOUT_IBAN));
			return null;
		}

		//It was checked that the participant was more than 18 years old. 
		//As when registering a participant for the first time the actuarial age comes hardcoded as over 18 years old, this attribute cannot be used.
		LocalDate birthDate = LocalDate.parse(dossierDB.getDossier().getCandidato().getFechaNacimiento(), 
			DateTimeFormatter.ofPattern("yyyy/MM/dd")); 
			
		int age = (int) ChronoUnit.YEARS.between(birthDate, LocalDate.now());

		if (age < 18) {
			// Send emailOperator with error
			emailOperator.enviarMail(
					new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT)).append(StringUtils.SPACE)
							.append(dossierDB.getDossier().getCodigoST()).toString(),
					sp.getProperty(NNSiniestrosMayoresApiConstants.INSERT_PARTICIPANT_FAILED_BECAUSE_PARTICIPANT_LESS_18_OLD));
			return null;	
		}

		// Address
		AddressModel addressModel = new AddressModel();
		addressModel.setStreetName(dossierDB.getDossier().getCandidato().getDireccion() != null
				? dossierDB.getDossier().getCandidato().getDireccion()
				: null);

		addressModel.setZipCode(dossierDB.getDossier().getCandidato().getCodigoPostal() != null
				? dossierDB.getDossier().getCandidato().getCodigoPostal()
				: null);
		addressModel.setLocality(dossierDB.getDossier().getCandidato().getLocalidad() != null
				? dossierDB.getDossier().getCandidato().getLocalidad()
				: null);
		addressModel.setProvince(dossierDB.getDossier().getCandidato().getProvincia() != null
				? dossierDB.getDossier().getCandidato().getProvincia()
				: null);

		// contact
		ContactModel contactModel = new ContactModel();
		if (dossierDB.getDossier().getCandidato().getTipoTelefono1().equals(TipoTelefono.FIJO)) {
			contactModel.setType("HOME");
		} else if (dossierDB.getDossier().getCandidato().getTipoTelefono1().equals(TipoTelefono.MOVIL)) {
			contactModel.setType("MOBILE");
		}

		contactModel.setDetails(dossierDB.getDossier().getCandidato().getTelefono1() != null
				? dossierDB.getDossier().getCandidato().getTelefono1()
				: null);

		// Particcipant
		ParticipantModel participantModel = new ParticipantModel();

		/*
		 * We code 1 because the National Nederlanded Api in this attribute wait an enum
		 * with the following values: 1 - Physical 2 - Legal
		 * 
		 * But in our system the beneficiary is always a physical person, a physical
		 * person, but there is no enum in Nantional Nederlanded Api because it is a int
		 * instead of Enum.
		 */
		participantModel.setPhysicalOrLegalPerson(1);

		participantModel.setBirthDate(dossierDB.getDossier().getCandidato().getFechaNacimiento()
				.replace(NNSiniestrosMayoresApiConstants.BAR, "-"));

		/*
		 * We coded BENEFICIAR because the National Nederlanded Api in this attribute
		 * expects an enum with the following values: LAWYER - Lawyer BENEFICIAR -
		 * Beneficiary ESTIMATOR - Estimator MEDEXP - Medical Expert PROCUR - Procurator
		 * COURT - Court DETECTIVE - Detective MEDSERV - Service Medical SUPPLIER -
		 * Supplier
		 * 
		 * But in our system the role is always a beneficiary, but there is no enum in
		 * Nantional Nederlanded Api because it is a string instead of Enum
		 */
		participantModel.setRole("BENEFICIAR");

		participantModel.setName(dossierDB.getDossier().getCandidato().getNombre());
		participantModel.setSurname1(dossierDB.getDossier().getCandidato().getApellidos());
		participantModel.setNifCif(dossierDB.getDossier().getCandidato().getInterviniente());

		participantModel.setAddress(addressModel);
		participantModel.setContacts(Arrays.asList(contactModel));
		// not mandatory, but does not apply to this system or is not defined.
		participantModel.setObservations("N/A");
		participantModel.setBankAccount(dossierDB.getDossier().getCandidato().getIban());

		return participantModel;
	}

	/**
	 * Fill newco telemed participant.
	 *
	 * @return the participant model
	 */
	private ParticipantModel fillNewcoTelemedParticipant() {
		ParticipantModel participantModel = new ParticipantModel();

		participantModel.setPhysicalOrLegalPerson(Integer.parseInt(sp.getProperty("physicalOrLegalPerson")));
		participantModel.setRole(sp.getProperty("role").trim());
		participantModel.setName(sp.getProperty("name").trim());
		participantModel.setSurname1(sp.getProperty("surname").trim());
		participantModel.setNifCif(sp.getProperty("nifCif").trim());
		participantModel.setBankAccount(sp.getProperty("bankAccount").trim());

		return participantModel;
	}

	/**
	 * Forwarding insert participant action.
	 *
	 * @param nnApiForwardingObject the nn api forwarding object
	 */
	public void forwardingInsertParticipantAction(NNApiForwardingObject nnApiForwardingObject) {
		AddParticipantsRequest participantsRequest = null;

		try {
			participantsRequest = AddParticipantsRequest.fromJson(nnApiForwardingObject.getForwardingObject());
		} catch (Exception e) {
			log.error(NNSiniestrosMayoresApiConstants.LOG_MSG_JSON_TRANSFORM_ERROR, e);
		}

		if (participantsRequest != null) {

			// send participants to NN
			if (sendParticipant(participantsRequest)) {

				// because if the participant has been inserted, the system has to send the
				// acceptance request to the National Nederlanded api in order for National
				// Nederlanded to finish accepting the claim.
				new ClaimProcess(dossierDB, sp, dbUtils, emailOperator, emailItSupport, nnApiData).acceptClaimAction();

				// we delete the register of error table
				new DossierActions().deleteInErrorTable(nnApiForwardingObject.getStCode());
			}

			// we delete the register of error table
			new DossierActions().deleteInErrorTable(nnApiForwardingObject.getStCode());
		} else {
			log.error(
					"The program cannot get the data to send to National Nederlanded, so we will have to send the dossier with stCode {} by hand.",
					dossierDB.getDossier().getCodigoST());
		}
	}

	/**
	 * Send participant.
	 *
	 * @param participantsRequest the participants request
	 * @return true, if successful
	 */
	private boolean sendParticipant(AddParticipantsRequest participantsRequest) {

		boolean isOk = false;
		ApiResponseModel<List<AddParticipantsResponse>> participantsResponse = null;
		try {
			NNSeniorClaimsApi nnSeniorClaimsApi = new NNSeniorClaimsApi();

			// save in file the request
			new DossierActions().saveRequest(participantsRequest.toJson(), dossierDB.getDossier().getCodigoST(),
					sp.getProperty(NNSiniestrosMayoresApiConstants.INSERT_PARTICIPANTE_FILE_NAME),
					sp.getProperty(NNSiniestrosMayoresApiConstants.URL_BASE_NN_SENIOR_CLAIMS)
							.concat(NNSiniestrosMayoresApiConstants.POLICIES_ENDPOINT)
							.concat(NNSiniestrosMayoresApiConstants.BAR).concat(dossierDB.getDossier().getNumPoliza())
							.concat(NNSiniestrosMayoresApiConstants.CLAIMS_ENDPOINT)
							.concat(NNSiniestrosMayoresApiConstants.BAR).concat(dossierDB.getClaimId())
							.concat(NNSiniestrosMayoresApiConstants.REQUESTS_ENDPOINT)
							.concat(NNSiniestrosMayoresApiConstants.BAR).concat(dossierDB.getRequestNo())
							.concat(NNSiniestrosMayoresApiConstants.PARTICIPANTS_ENDPOINT));

			participantsResponse = nnSeniorClaimsApi.insertParticipant(dossierDB.getDossier().getNumPoliza(),
					Long.valueOf(dossierDB.getClaimId()), Integer.valueOf(dossierDB.getRequestNo()),
					participantsRequest);

			// save in file the response
			new DossierActions().saveResponse(
					NNSiniestrosMayoresApiConstants.HTTP_RESPONSE_CODE
							.concat(String.valueOf(participantsResponse.getStatusCode()))
							.concat(NNSiniestrosMayoresApiConstants.BREAK_LINE)
							.concat(NNSiniestrosMayoresApiConstants.HTTP_RESPONSE_BODY)
							.concat(participantsResponse.getBody().toString())
							.concat(NNSiniestrosMayoresApiConstants.BREAK_LINE)
							.concat(NNSiniestrosMayoresApiConstants.HTTP_RESPONSE_HEADERS)
							.concat(participantsResponse.getHeaders()),
					dossierDB.getDossier().getCodigoST(),
					sp.getProperty(NNSiniestrosMayoresApiConstants.INSERT_PARTICIPANTE_FILE_NAME));

			// save in data base
			dbUtils.insertParticipant(dossierDB.getClaimId(), participantsResponse.getBody().get(0).getManId(),
					participantsResponse.getBody().get(0).getParticipantId(),
					participantsResponse.getBody().get(0).getParticipantNifCif());

			// send mail
			emailOperator.enviarMail(
					new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT)).append(StringUtils.SPACE)
							.append(dossierDB.getDossier().getCodigoST()).toString(),
					new StringBuilder(NNSiniestrosMayoresApiConstants.INSERT_PARTICIPANT_SUCCESS).toString());

			isOk = true;
		} catch (AccessTokenException e) {
			log.error(NNSiniestrosMayoresApiConstants.ACCESS_TOKEN_ERROR, e);

			// Send emailOperator with error
			emailOperator.enviarMail(
					new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT)).append(StringUtils.SPACE)
							.append(dossierDB.getDossier().getCodigoST()).toString(),
					new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.INSERT_PARTICIPANT_FAILED))
							.toString());

			StringBuilder message = new StringBuilder(
					sp.getProperty(NNSiniestrosMayoresApiConstants.INSERT_PARTICIPANT_FAILED)).append(StringUtils.LF)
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
			log.error(NNSiniestrosMayoresApiConstants.NATIONALE_NEDERLANDEN_API_ERROR, "participant",
					dossierDB.getDossier().getCodigoST(), e);

			// save in file the response
			new DossierActions().saveResponse(e.toString(), dossierDB.getDossier().getCodigoST(),
					sp.getProperty(NNSiniestrosMayoresApiConstants.INSERT_PARTICIPANTE_FILE_NAME));

			if (e.getMessage().contains("java.net.SocketTimeoutException: timeout")) {
				StringBuilder message = new StringBuilder(
						sp.getProperty(NNSiniestrosMayoresApiConstants.INSERT_PARTICIPANT_FAILED))
						.append(StringUtils.LF)
						.append(sp.getProperty(NNSiniestrosMayoresApiConstants.API_TIME_OUT_FAILED));

				// Send emailOperator with error
				emailOperator.enviarMail(
						new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT))
								.append(StringUtils.SPACE).append(dossierDB.getDossier().getCodigoST()).toString(),
						message.toString());
				
				// save in NNApiForwarding table (error table)
				new DossierActions().saveInErrorTable(dossierDB.getDossier().getCodigoST(), dossierDB.getRequestNo(),
						dossierDB.getClaimId(), dossierDB.getDamageSeq(),
						NNSiniestrosMayoresApiConstants.INSERT_PARTICIPANT_FORWARDING, participantsRequest.toJson());
			} else {
				StringBuilder message = new StringBuilder(
						sp.getProperty(NNSiniestrosMayoresApiConstants.INSERT_PARTICIPANT_FAILED))
						.append(StringUtils.LF)
						.append(sp.getProperty(NNSiniestrosMayoresApiConstants.APINN_ERROR));

				// Send emailOperator with error
				emailOperator.enviarMail(
						new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT))
								.append(StringUtils.SPACE).append(dossierDB.getDossier().getCodigoST()).toString(),
						message.toString().concat(StringUtils.LF).concat(sp.getProperty(NNSiniestrosMayoresApiConstants.CONTACT_IT)));

				// traces for IT Support
				String request = StringUtils.LF.concat("endpoint: ")
						.concat(sp.getProperty(NNSiniestrosMayoresApiConstants.URL_BASE_NN_SENIOR_CLAIMS))
						.concat(NNSiniestrosMayoresApiConstants.POLICIES_ENDPOINT)
						.concat(NNSiniestrosMayoresApiConstants.BAR).concat(dossierDB.getDossier().getNumPoliza())
						.concat(NNSiniestrosMayoresApiConstants.CLAIMS_ENDPOINT)
						.concat(NNSiniestrosMayoresApiConstants.BAR).concat(dossierDB.getClaimId())
						.concat(NNSiniestrosMayoresApiConstants.REQUESTS_ENDPOINT)
						.concat(NNSiniestrosMayoresApiConstants.BAR).concat(dossierDB.getRequestNo())
						.concat(NNSiniestrosMayoresApiConstants.PARTICIPANTS_ENDPOINT).concat(StringUtils.LF)
						.concat("body: ").concat(StringUtils.LF).concat(participantsRequest.toJson());

				// Send emailItSupport with error
				emailItSupport.enviarMail(
						new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT))
								.append(StringUtils.SPACE).append(dossierDB.getDossier().getCodigoST()).toString(),
						emailItSupport.formatMensaje(message.toString().concat(StringUtils.LF), request, e.toString()));

				// save in NNApiForwarding table (error table)
				new DossierActions().saveInErrorTable(dossierDB.getDossier().getCodigoST(), dossierDB.getRequestNo(),
						dossierDB.getClaimId(), dossierDB.getDamageSeq(),
						NNSiniestrosMayoresApiConstants.INSERT_PARTICIPANT_FORWARDING, participantsRequest.toJson());
			}
		} catch (SQLException | ClassNotFoundException e) {
			log.error(NNSiniestrosMayoresApiConstants.LOG_MSG_INSERT_PARTICIPANT_ERROR, e);

			StringBuilder message = new StringBuilder(
					sp.getProperty(NNSiniestrosMayoresApiConstants.INSERT_PARTICIPANT_FAILED)).append(StringUtils.LF)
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
							.concat(StringUtils.LF).concat(participantsResponse.getBody().get(0).toJson()));

			// save in NNApiForwarding table (error table)
			new DossierActions().saveInErrorTable(dossierDB.getDossier().getCodigoST(), null, null, null,
					NNSiniestrosMayoresApiConstants.INSERT_PARTICIPANT_FORWARDING, participantsRequest.toJson());
		}

		return isOk;
	}

}
