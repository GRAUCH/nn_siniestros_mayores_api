package com.velogica.batch.nnsiniestrosmayoresapi.exceptions;

/**
 * The Class PropertiesException.
 */
public class PropertiesException extends Exception {

    /** The Constant serialVersionUID. */
    private static final long serialVersionUID = 8998750810194541741L;

    /**
     * Instantiates a new date utils exception.
     *
     * @param cause the cause
     */
    public PropertiesException(Throwable err) {
        super("Error while load the properties of application", err);
    }

}
