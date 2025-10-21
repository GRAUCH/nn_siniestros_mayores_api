package com.velogica.batch.nnsiniestrosmayoresapi.config;

import java.io.BufferedInputStream;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

import lombok.extern.slf4j.Slf4j;

/**
 * The Class SingletonProperties.
 */
@Slf4j
public class SingletonProperties {

    /** The Constant APPLICATION_PROPERTIES FILE. */
    public static final String APPLICATION_PROPERTIES_FILE = "nnSiniestrosMayoresApi.properties";

    /** The instance. */
    private static SingletonProperties instance = null;

    /** The p. */
    private Properties p;

    /**
     * Instantiates a new singleton properties.
     *
     * @throws IOException Signals that an I/O exception has occurred.
     */
    private SingletonProperties(){

        p = new Properties();

        // Properties file should be out of jar, in the path written
        try (BufferedInputStream stream = new BufferedInputStream(new FileInputStream(
                System.getProperty("user.dir").concat("/resources").concat("/nnSiniestrosMayoresApi.properties")))) {
            p.load(stream);
        } catch (IOException e) {
			log.error("Error while load the properties of application :{}", e);
		} 
    }

    /**
     * Gets the single instance of SingletonProperties.
     *
     * @return single instance of SingletonProperties
     * @throws IOException Signals that an I/O exception has occurred.
     */
    public static SingletonProperties getInstance() {
        SingletonProperties result = instance;
        if (result == null) {
            synchronized (SingletonProperties.class) {
                result = instance;
                if (result == null)
                    instance = result = new SingletonProperties();
            }
        }
        return result;
    }

    /**
     * Gets the property.
     *
     * @param clave the key
     * @return the property
     */
    public String getProperty(String key) {

        return p.getProperty(key);
    }
}
