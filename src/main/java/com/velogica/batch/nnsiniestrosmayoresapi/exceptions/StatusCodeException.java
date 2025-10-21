package com.velogica.batch.nnsiniestrosmayoresapi.exceptions;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor

/**
 * The Class NotStatus200Exception.
 * 
 * Custom exception created to return an error,
 * when a third party service client return a status code distinct to corect
 */
public class StatusCodeException extends Exception {

    /** The Constant serialVersionUID. */
    private static final long serialVersionUID = 8998750810194541741L;

    private final String msg;
    private final int statusCode;
    private final String headers;
    private final String body;

    @Override
    public String toString() {
        return String.format("Message: %s%nHTTP response code: %s%nHTTP response body: %s%nHTTP response headers: %s",
                super.getMessage(), this.getStatusCode(), this.getBody(), this.getHeaders());
    }

}
