package com.velogica.batch.nnsiniestrosmayoresapi.exceptions;

/**
 * The Class PropertiesException.
 */
public class JsonTransformException extends Exception {

    /** The Constant serialVersionUID. */
    private static final long serialVersionUID = 8998750810194541741L;

    /**
     * Instantiates a new date utils exception.
     *
     * @param cause the cause
     */
    public JsonTransformException(Throwable err) {
        super("Error while transform json string to java object: invalid json", err);
    }

}
