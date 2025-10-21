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
 * when a third party service client return a status code distinct to correct
 */
public class ApiSeniorException extends Exception {

    /** The Constant serialVersionUID. */
    private static final long serialVersionUID = 8998750810194541741L;

    private final String endpoint;
    private final String headers;
    private final String accesToken;

    @Override
    public String toString() {
        return String.format(
                "endpoint: %s%nheaders: %s%nacces token: %s%nSee NNClientSenior log for more information.",
                getEndpoint(), getHeaders(), getAccesToken());
    }

}
