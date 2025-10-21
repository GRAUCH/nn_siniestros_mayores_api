package com.velogica.batch.nnsiniestrosmayoresapi.exceptions;

/**
 * The Class NotStatus200Exception.
 * 
 * Custom exception created to return an error,
 * when a third party service client return a status code distinct to correct
 */
public class AccessTokenException extends Exception {

    /** The Constant serialVersionUID. */
    private static final long serialVersionUID = 8998750810194541741L;

    public AccessTokenException(String message, Throwable cause) {
		super(message, cause);
	}
    
    public AccessTokenException(String err, String endpoint, String grantType, String clientId, String clientSecret) {
		super("The api to obtain the access token returned the following error:\n"
				.concat("request:\n")
				.concat("\t endpoint: ")
				.concat(endpoint)
				.concat("\n \t The headings for which you may be authorized in the Nationale Nederlanded API: ")
				.concat("\n \t grant_type: ")
				.concat(grantType)
				.concat("\n \t client_id: ")
				.concat(clientId)
				.concat("\n \t client_secret: ")
				.concat(clientSecret)
				.concat("\n respose: ")
				.concat(err));
	}

}
