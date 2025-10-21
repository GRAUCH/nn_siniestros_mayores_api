package com.velogica.batch.nnsiniestrosmayoresapi;

import com.velogica.batch.nnsiniestrosmayoresapi.businesslogic.NNSendEmails;
import com.velogica.batch.nnsiniestrosmayoresapi.config.SingletonProperties;
import com.velogica.batch.nnsiniestrosmayoresapi.constants.NNSiniestrosMayoresApiConstants;

import lombok.extern.slf4j.Slf4j;

@Slf4j
/**
 * The Class NNSiniestrosMayoresApiApp.
 */
public class NNSiniestrosMayoresApiApp {

	/**
	 * The main method.
	 *
	 * @param args the arguments
	 */
	public static void main(String[] args) {
		log.info("{} Start main", NNSiniestrosMayoresApiConstants.LOG_MARKER);
		Long startingTime = System.currentTimeMillis();

		NNSiniestrosMayoresApi nnSiniestrosMayoresApi = new NNSiniestrosMayoresApi();
		nnSiniestrosMayoresApi.nnSinisetrosMayoresApiProccess();

		SingletonProperties sp = SingletonProperties.getInstance();

		// Send emailOperator with error
		NNSendEmails emailItSupport = new NNSendEmails(sp.getProperty("port"), sp.getProperty("host"), sp.getProperty("from"),
				sp.getProperty("toItSupport"), sp.getProperty("ccItSupport"), sp.getProperty("user"),
				sp.getProperty("password"));

		//This error is a very serious error that should not occur, that is why it has been left in the code.
		emailItSupport.enviarMail("Se ha caido la aplicación", "Levantar la aplicación en el servidor");


		Long endTime = System.currentTimeMillis();
		Long totalTime = endTime - startingTime;
		log.info("Time consumed: {} miliseconds.\nEnd main.\n{}", totalTime,
				NNSiniestrosMayoresApiConstants.LOG_MARKER);
	}

}
