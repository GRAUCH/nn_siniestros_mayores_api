package com.velogica.batch.nnsiniestrosmayoresapi.businesslogic;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.xml.rpc.ServiceException;

import org.apache.commons.lang3.StringUtils;

import com.scortelemed.servicios.Expediente;
import com.scortelemed.servicios.RespuestaCRMInforme;
import com.scortelemed.servicios.TipoEstadoExpediente;
import com.velogica.batch.nnsiniestrosmayoresapi.config.SingletonProperties;
import com.velogica.batch.nnsiniestrosmayoresapi.constants.NNSiniestrosMayoresApiConstants;
import com.velogica.batch.nnsiniestrosmayoresapi.exceptions.DateUtilsException;
import com.velogica.batch.nnsiniestrosmayoresapi.models.DossierDB;
import com.velogica.batch.nnsiniestrosmayoresapi.models.NNApiForwardingObject;
import com.velogica.batch.nnsiniestrosmayoresapi.thirdpartyservices.FrontalApi;
import com.velogica.batch.nnsiniestrosmayoresapi.utils.DataBaseUtils;
import com.velogica.batch.nnsiniestrosmayoresapi.utils.DateUtils;

import lombok.extern.slf4j.Slf4j;

/** The Constant log. */
@Slf4j
/**
 * The Class NNService.
 * 
 * Class for processing main flow
 */
public class NNService {

	/** Msg constans. */
	private static final String ST_CODE_OF_DOSSIER = "ST code of dossier: ";

	/** The Constant PRODUCT_CODE. */
	private static final String PRODUCT_CODE = " Product code: ";

	/** The Constant ST_CODE_OF_DOSSIER_IT_GOING_UPDATE. */
	private static final String ST_CODE_OF_DOSSIER_IT_GOING_UPDATE = "ST code of dossier it's going update at Database: {}";

	/** The Constant MSG_DOSSIER_HAS_BEEN_INSERTED. */
	private static final String MSG_DOSSIER_HAS_BEEN_INSERTED = "Dossier with ST code {} has been inserted in DB.";

	/** The sp. */
	private SingletonProperties sp;

	/** The db utils. */
	DataBaseUtils dbUtils;

	/**
	 * Instantiates a new NN service.
	 *
	 * @throws IOException Signals that an I/O exception has occurred.
	 */
	public NNService(){
		sp = SingletonProperties.getInstance();
		try {
			dbUtils = new DataBaseUtils();
		} catch (Exception e) {
			log.error("Error loading database", e);
		}
	}

	/**
	 * Load sinester dossiers.
	 *
	 * @param startDate the start date
	 * @param endDate   the end date
	 * @return the map
	 */
	public Map<String, Expediente> loadSinesterDossiers(LocalDateTime startDate, LocalDateTime endDate) {

		String method = "loadSinesterDossiers";
		log.info(NNSiniestrosMayoresApiConstants.START_METHOD, method);
		Long startingTime = System.currentTimeMillis();

		/** The crm dossier. */
		RespuestaCRMInforme crmDossier;
		Map<String, Expediente> valret = new HashMap<>();
		DateUtils dateUtils = new DateUtils();

		int intervalValue = Integer.parseInt(sp.getProperty("interval_value"));
		List<LocalDateTime> rangeDates = null;
		try {
			rangeDates = dateUtils.spliteRangeDateIntervals(sp.getProperty("interval_unit"), intervalValue, startDate,
					endDate);
		} catch (DateUtilsException e) {
			log.error("Error to transform date");
		}

		rangeDates.add(endDate);

		for (int i = 0; i < rangeDates.size() - 1; i++) {
			log.info("StartDate: " + rangeDates.get(i) + "-- end date: " + rangeDates.get(i + 1));
			crmDossier = getSinisterDossiersByRangeDates(rangeDates.get(i), rangeDates.get(i + 1));
			Expediente[] arrCrmExpedientes = null;
			if (crmDossier != null) {
				arrCrmExpedientes = crmDossier.getListaExpedientes();
			}
			if (arrCrmExpedientes != null) {
				for (Expediente dossier : arrCrmExpedientes) {
					log.info(
							ST_CODE_OF_DOSSIER + dossier.getCodigoST() + PRODUCT_CODE + dossier.getCodigoProductoCIA());
					// Comprobar que se corresponde con el producto correcto y tiene un estado
					// valido
					if (checkExpedienteIsValid(dossier, false)) {
						log.info(ST_CODE_OF_DOSSIER_IT_GOING_UPDATE, dossier.getCodigoST());
						valret.put(dossier.getCodigoST(), dossier);
					}
				}

			}

		}

		log.info(valret.toString());

		Long endTime = System.currentTimeMillis();
		Long totalTime = endTime - startingTime;
		log.info(NNSiniestrosMayoresApiConstants.FINISH_METHOD, totalTime, method,
				NNSiniestrosMayoresApiConstants.LOG_MARKER);

		return valret;

	}

	/**
	 * Check if the dossier belong to the righ product and the status is correct.
	 *
	 * @param dossier     the dossier to check
	 * @param allowClosed the allow closed
	 * @return the result
	 */
	private boolean checkExpedienteIsValid(Expediente dossier, boolean allowClosed) {
		// Validamos que el expediente sea del prducto adecuado y tenga los estado
		// admitidos
		boolean valret = false;

		if ((dossier.getCodigoProductoCIA() != null && dossier.getCodigoProductoCIA()
				.indexOf(sp.getProperty(NNSiniestrosMayoresApiConstants.PROPERTY_PRODUCT_CODE)) != -1)
				&& (dossier.getCodigoEstado().equals(TipoEstadoExpediente.ACEPTADO)
						|| dossier.getCodigoEstado().equals(TipoEstadoExpediente.ABIERTO)
						|| dossier.getCodigoEstado().equals(TipoEstadoExpediente.RECHAZADO)
						|| dossier.getCodigoEstado().equals(TipoEstadoExpediente.PREAPERTURADO)
						|| dossier.getCodigoEstado().equals(TipoEstadoExpediente.REAPERTURADO)
						|| (dossier.getCodigoEstado().equals(TipoEstadoExpediente.CERRADO) && allowClosed))) {
			valret = true;
		}

		return valret;
	}

	/**
	 * Execute process : go through crmData list and execute the actions regarding
	 * their status and update the Data Base.
	 *
	 * @param crmData the crm data
	 */
	public void executeProcess(Map<String, Expediente> crmData) {
		String method = "executeProcess";
		log.info(NNSiniestrosMayoresApiConstants.START_METHOD, method);
		Long startingTime = System.currentTimeMillis();
		DossierDB dossierDB = null;
		for (Map.Entry<String, Expediente> crmDataItem : crmData.entrySet()) {
			dossierDB = null;
			try {
				dossierDB = dbUtils.getDossierById(crmDataItem.getKey());
				if (dossierDB == null || dossierDB.getDossier() == null) {
					// Insert dossier in DB
					dbUtils.insertDossier(crmDataItem.getValue(), crmDataItem.getValue().getNumPoliza(),
							crmDataItem.getValue().getListaSiniestros(0).getCodigoSt());
					dossierDB = dbUtils.getDossierById(crmDataItem.getKey());
					log.info(MSG_DOSSIER_HAS_BEEN_INSERTED, crmDataItem.getValue().getCodigoST());
				}
			} catch (SQLException | ClassNotFoundException e) {
				log.error("Error trying to get or insert dossier with id {} in the database: {}", crmDataItem.getKey(),
						e);
			}

			// Calculate actions
			DossierActions actions = DossierCalculateActions.calculateActions(crmDataItem.getValue(), dossierDB);

			try {
				// if there is any action, it means that the crm dossier has undergone some
				// change, so update the database with the latest version of the dossier.
				dbUtils.updateDossier(null, null, null, crmDataItem.getValue(), null, null, null,
						dossierDB.getDossier().getCodigoST());
			} catch (SQLException | ClassNotFoundException e) {
				log.error("Error trying to get or insert dossier with id {} in the database: {}",
						dossierDB.getDossier().getCodigoST(), e);
			}

			if (actions != null) {
				actions.executeActions();
			}

		}

		// Send emailOperator with error
		NNSendEmails emailOperator = new NNSendEmails(sp.getProperty("port"), sp.getProperty("host"),
				sp.getProperty("from"), sp.getProperty("toOperator"), sp.getProperty("ccOperator"),
				sp.getProperty("user"), sp.getProperty("password"));

		// Send emailItSupport with error
		NNSendEmails emailItSupport = new NNSendEmails(sp.getProperty("port"), sp.getProperty("host"),
				sp.getProperty("from"), sp.getProperty("toItSupport"), sp.getProperty("ccItSupport"),
				sp.getProperty("user"), sp.getProperty("password"));

		// Process for launching reservations
		new ExpenseProcess(dossierDB, sp, dbUtils, emailOperator, emailItSupport).insertExpenseReserveAction();

		// Process for launching payments
		new ExpenseProcess(dossierDB, sp, dbUtils, emailOperator, emailItSupport).insertExpensePaymentAction();

		// Process for cancel payments
		new ExpenseProcess(dossierDB, sp, dbUtils, emailOperator, emailItSupport).cancelPaymentsNotProcesedByNN();

		// Process for update crm payments
		new ExpenseProcess(dossierDB, sp, dbUtils, emailOperator, emailItSupport).updateCrmAceptedAndCanceledPayments();

		// Process for launching indemnities
		new IndemnityProcess(dossierDB, sp, dbUtils, emailOperator, emailItSupport).insertIndemnityAction();

		// Process for cancel indemnities
		new IndemnityProcess(dossierDB, sp, dbUtils, emailOperator, emailItSupport).cancelIndemnityNotProcesedByNN();

		// Process for update crm indemnities
		new IndemnityProcess(dossierDB, sp, dbUtils, emailOperator, emailItSupport).updateCrmAceptedAndCanceledIndemnities();

		
		//We select the dossiers marked as rejected and send them to NN.
		new ClaimProcess(dossierDB, sp, dbUtils, emailOperator, emailItSupport,null).processDossiersToRejection();
				
		Long endTime = System.currentTimeMillis();
		Long totalTime = endTime - startingTime;
		log.info(NNSiniestrosMayoresApiConstants.FINISH_METHOD, totalTime, method);

	}

	/**
	 * Gets the sinister dossiers by range dates.
	 *
	 * @param startDate the start date
	 * @param endDate   the end date
	 * @return the sinister dossiers by range dates
	 */
	private RespuestaCRMInforme getSinisterDossiersByRangeDates(LocalDateTime startDate, LocalDateTime endDate) {

		String method = "getSinisterDossiersByRangeDates";
		log.info(NNSiniestrosMayoresApiConstants.START_METHOD, method);
		Long startingTime = System.currentTimeMillis();

		/** The crm dossier. */
		RespuestaCRMInforme crmDossier = null;

		try {
			FrontalApi f = new FrontalApi(sp.getProperty("pass"), sp.getProperty("domain"), sp.getProperty("Ou"),
					sp.getProperty("user_crm"));
			crmDossier = f.getSinisterDossiersByRangeDates(sp.getProperty("cia"), startDate, endDate);

			log.debug("The dossiers to be received at {} - {} are: {}", startDate, endDate,
					crmDossier.getListaExpedientes() != null ? crmDossier.getListaExpedientes()
							: "there is no dossier in this time range");

		} catch (IOException | ServiceException e) {
			log.error("the crm dossier request has failed in the {} to {} time slot: {}", startDate, endDate, e);
		}

		Long endTime = System.currentTimeMillis();
		Long totalTime = endTime - startingTime;
		log.info(NNSiniestrosMayoresApiConstants.FINISH_METHOD, totalTime, method);
		return crmDossier;

	}

	/**
	 * Forwardingr error requests.
	 */
	public void forwardingrErrorRequests() {
		try {
			List<NNApiForwardingObject> nnApiForwardingObjects = dbUtils.getNNApiForwardingRetriesLessThan5();
			DossierActions dossierActions = new DossierActions();

			for (NNApiForwardingObject nnApiForwardingObjectItem : nnApiForwardingObjects) {
				nnApiForwardingObjectItem.setDossierDB(dbUtils.getDossierById(nnApiForwardingObjectItem.getStCode()));

				// The system will only try to resend the failed dossier 3 times so as not to
				// saturate the e-mail.
				if (nnApiForwardingObjectItem.getRetriesNumber() <= 3) {
					dossierActions.executeActions(nnApiForwardingObjectItem);
				} else if (nnApiForwardingObjectItem.getRetriesNumber() == 4) {
					log.error(
							"The number of automatic attempts to forward the dossier with stCode {} to National Nederlande has exceeded its limit (3).",
							nnApiForwardingObjectItem.getStCode());

					// Send emailOperator with error
					NNSendEmails emailOperator = new NNSendEmails(sp.getProperty("port"), sp.getProperty("host"),
							sp.getProperty("from"), sp.getProperty("toOperator"), sp.getProperty("ccOperator"),
							sp.getProperty("user"), sp.getProperty("password"));

					emailOperator.enviarMail(
							new StringBuilder(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT))
									.append(StringUtils.SPACE).append(nnApiForwardingObjectItem.getStCode()).toString(),
							sp.getProperty(NNSiniestrosMayoresApiConstants.AUTOMATIC_FORWARDING_EXCEEDED));
					dbUtils.updateRetriesNumberForwardingTable(nnApiForwardingObjectItem.getStCode());

				}

			}

		} catch (SQLException | ClassNotFoundException e) {
			log.error("Error when trying to obtain data from the database: {}", e);
		}

	}
}
