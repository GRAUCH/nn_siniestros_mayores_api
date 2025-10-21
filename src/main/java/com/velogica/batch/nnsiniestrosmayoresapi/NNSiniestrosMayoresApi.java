package com.velogica.batch.nnsiniestrosmayoresapi;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import javax.xml.rpc.ServiceException;

import org.apache.commons.lang3.StringUtils;

import com.scortelemed.servicios.Expediente;
import com.velogica.batch.nnsiniestrosmayoresapi.businesslogic.NNSendEmails;
import com.velogica.batch.nnsiniestrosmayoresapi.businesslogic.NNService;
import com.velogica.batch.nnsiniestrosmayoresapi.config.SingletonProperties;
import com.velogica.batch.nnsiniestrosmayoresapi.constants.NNSiniestrosMayoresApiConstants;
import com.velogica.batch.nnsiniestrosmayoresapi.exceptions.DateUtilsException;
import com.velogica.batch.nnsiniestrosmayoresapi.utils.DataBaseUtils;

import lombok.extern.slf4j.Slf4j;

/** The Constant log. */
@Slf4j
/**
 * The Class NNSiniestrosMayoresApi.
 */
public class NNSiniestrosMayoresApi {

	/** The Constant MSG_NEXT_EXECUTION. */
	private static final String MSG_NEXT_EXECUTION = "The next execution will be at %s";

	/** The sp. */
	private SingletonProperties sp;

	/** The nn service. */
	NNService nnService;

	/** The mail service. */
	private NNSendEmails emailItSupport;

	/**
	 * Instantiates a new NN siniestros mayores api.
	 *
	 * @throws IOException Signals that an I/O exception has occurred.
	 */
	public NNSiniestrosMayoresApi() {

		sp = SingletonProperties.getInstance();
		nnService = new NNService();
		emailItSupport = new NNSendEmails(sp.getProperty("port"), sp.getProperty("host"), sp.getProperty("from"),
				sp.getProperty("toItSupport"), sp.getProperty("ccItSupport"), sp.getProperty("user"),
				sp.getProperty("password"));
	}

	/**
	 * Nn sinisetros mayores api proccess.
	 *
	 * @return true, if successful
	 * @throws Exception the exception
	 */
	public void nnSinisetrosMayoresApiProccess() {

		String method = "nnSinisetrosMayoresApiProccess";
		log.info(NNSiniestrosMayoresApiConstants.START_METHOD, method);
		Long startingTime = System.currentTimeMillis();

		boolean listening = true;

		LocalDateTime startDate = getFirstDate();
		LocalDateTime endDate = LocalDateTime.now();

		while (listening) {
			try {
				log.debug("Horas de peticiones: {} - {}", startDate, endDate);

				// 1- First of all, We upload the new dossiersfrom the CRM to send them to
				// National
				// Nederlanded.
				sendNewDossiers(startDate, endDate);
			} catch (Exception e) {
				log.error("A fatal error has occurred, anyway the app still running. Please check errors log: {}", e);
				
				StringBuilder trace = new StringBuilder("- Exception: ")
					.append(StringUtils.LF)
					.append(e)
					.append(StringUtils.LF)
					.append("- Stack trace: ")
					.append(StringUtils.LF)
					.append(Arrays.toString(e.getStackTrace()) );					

				emailItSupport.enviarMail(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT_UNEXPECTED_ERROR),
						emailItSupport.formatMensaje(NNSiniestrosMayoresApiConstants.UNEXPECTED_ERROR, trace.toString()));

			}

			// update
			startDate = endDate;
			endDate = LocalDateTime.now();

			// 2- Sleep the program until next execution
			sleepExecution(endDate);

			try {
				// 3- we resubmit the dossiers that we tried previously but which
				// gave error.
				// if "AN Api Forwarding" table has got some register, this mean that some
				// request previous fail, the application will try forwarding the requests again
				resendDossierErrors();

			} catch (Exception e) {
				log.error("A fatal error has occurred, anyway the app still running. Please check errors log: {}", e);
				
				emailItSupport.enviarMail(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT_UNEXPECTED_ERROR),
						emailItSupport.formatMensaje(NNSiniestrosMayoresApiConstants.UNEXPECTED_ERROR, e.toString()));
			}
		}

		Long endTime = System.currentTimeMillis();
		Long totalTime = endTime - startingTime;
		log.info(NNSiniestrosMayoresApiConstants.FINISH_METHOD, totalTime, method,
				NNSiniestrosMayoresApiConstants.LOG_MARKER);
	}

	/**
	 * Sleep execution.
	 *
	 * To sleep the main thread to hibernate the application for the time desired by user
	 * 
	 * @param endDate the end date
	 */
	private void sleepExecution(LocalDateTime endDate) {
		try {
			String units = sp.getProperty("sleep_unit");
			int sleepValue = Integer.parseInt(sp.getProperty("sleep_value"));
			DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
			LocalDateTime nextExecution = LocalDateTime.now();

			switch (units.toUpperCase()) {
			case "HOURS":
				nextExecution = endDate.plusHours(sleepValue);
				log.info(String.format(MSG_NEXT_EXECUTION, nextExecution.format(dateTimeFormatter)));
				TimeUnit.HOURS.sleep(sleepValue);
				break;

			case "MINUTES":
				nextExecution = endDate.plusMinutes(sleepValue);
				log.info(String.format(MSG_NEXT_EXECUTION, nextExecution.format(dateTimeFormatter)));
				TimeUnit.MINUTES.sleep(sleepValue);
				break;

			case "SECONDS":
				nextExecution = endDate.plusSeconds(sleepValue);
				log.info(String.format(MSG_NEXT_EXECUTION, nextExecution.format(dateTimeFormatter)));
				TimeUnit.SECONDS.sleep(sleepValue);
				break;
			default:
				log.error(String.format("value of sleep_value propertie = %s is invalid", units));
			}

		} catch (InterruptedException e) {
			log.error("The main thread could not be put to sleep: {}", e);
			
			emailItSupport.enviarMail(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT_HIBERNATED_APPLICATION),
					emailItSupport.formatMensaje(NNSiniestrosMayoresApiConstants.HIBERNATED_APPLICATION, e.toString()));

			/* Clean up whatever needs to be handled before interrupting */
			Thread.currentThread().interrupt();
		} catch (Exception e) {
			log.error("A fatal error has occurred, anyway the app still running. Please check errors log: {}", e);
			
			emailItSupport.enviarMail(sp.getProperty(NNSiniestrosMayoresApiConstants.SUBJECT_UNEXPECTED_ERROR),
					emailItSupport.formatMensaje(NNSiniestrosMayoresApiConstants.UNEXPECTED_ERROR, e.toString()));
		}
	}

	/**
	 * Send new dossiers.
	 *
	 * @param startDate the start date
	 * @param endDate   the end date
	 * @throws DateUtilsException the date utils exception
	 * @throws IOException        Signals that an I/O exception has occurred.
	 * @throws ServiceException   the service exception
	 * @throws SQLException       the SQL exception
	 */
	private void sendNewDossiers(LocalDateTime startDate, LocalDateTime endDate) {
		String method = "sendNewDossiers";
		log.info(NNSiniestrosMayoresApiConstants.START_METHOD, method);
		Long startingTime = System.currentTimeMillis();

		Map<String, Expediente> crmRequest;
		crmRequest = nnService.loadSinesterDossiers(startDate, endDate);
		// Process the data
		nnService.executeProcess(crmRequest);

		Long endTime = System.currentTimeMillis();
		Long totalTime = endTime - startingTime;
		log.info(NNSiniestrosMayoresApiConstants.FINISH_METHOD, totalTime, method,
				NNSiniestrosMayoresApiConstants.LOG_MARKER);
	}

	/**
	 * Resend dossier errors.
	 *
	 * @throws IOException  Signals that an I/O exception has occurred.
	 * @throws SQLException the SQL exception
	 */
	private void resendDossierErrors() throws IOException, SQLException {
		String method = "resendDossierErrors";
		log.info(NNSiniestrosMayoresApiConstants.START_METHOD, method);
		Long startingTime = System.currentTimeMillis();

		DataBaseUtils dbUtils = new DataBaseUtils();
		int numFailedDossiers = 0;
		try {
			numFailedDossiers = dbUtils.countRegistersForwarding();
		} catch (ClassNotFoundException | SQLException e) {
			log.error("Error when trying to count the record number from the forwarding table");
		}
		if (numFailedDossiers > 0) {
			log.info(String.format("We are trying to resend %d dossiers that failed the previous attempt.",
					numFailedDossiers));
			nnService.forwardingrErrorRequests();
		}

		Long endTime = System.currentTimeMillis();
		Long totalTime = endTime - startingTime;
		log.info(NNSiniestrosMayoresApiConstants.FINISH_METHOD, totalTime, method,
				NNSiniestrosMayoresApiConstants.LOG_MARKER);
	}

	/**
	 * Gets the first date.
	 *
	 * @return the first date
	 */
	private LocalDateTime getFirstDate() {

		LocalTime midnight = LocalTime.MIDNIGHT;
		LocalDate today = LocalDate.now();
		return LocalDateTime.of(today, midnight);

	}

}
