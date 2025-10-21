package com.velogica.batch.nnsiniestrosmayoresapi.thirdpartyservices;

import java.io.IOException;

import com.velogica.batch.nnsiniestrosmayoresapi.config.SingletonProperties;
import com.velogica.batch.nnsiniestrosmayoresapi.exceptions.AccessTokenException;
import com.velogica.batch.nnsiniestrosmayoresapi.models.Token;
import com.velogica.batch.nnsiniestrosmayoresapi.utils.GSONConverted;

import okhttp3.FormBody;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class NNAuthorizationTokenApi {

    /** The sp. */
    private SingletonProperties sp;

    private OkHttpClient client;

    /**
     * Instantiates a new token utils.
     *
     * @throws IOException Signals that an I/O exception has occurred.
     */
    public NNAuthorizationTokenApi(){
        sp = SingletonProperties.getInstance();
        client = new OkHttpClient();
    }

    /**
     * Gets the acces token.
     *
     * @return the acces token
     * @throws IOException Signals that an I/O exception has occurred.
     * @throws AccessTokenException 
     */
    public String getAccesToken() throws AccessTokenException {

        RequestBody formBody = new FormBody.Builder().add("grant_type", sp.getProperty("grantType"))
                .add("client_id", sp.getProperty("clientId")).add("client_secret", sp.getProperty("clientSecret"))
                .build();

        Request request = new Request.Builder().url(sp.getProperty("urlToken")).post(formBody).build();

        Response response;
        try {
            response = client.newCall(request).execute();
                  
        } catch (IOException e) {
            throw new AccessTokenException("Unable to connect to the access point get access token: ", e);
        }

        if (!response.isSuccessful())
        	throw new AccessTokenException(response.toString(), sp.getProperty("urlToken"), sp.getProperty("grantType"), sp.getProperty("clientId"), sp.getProperty("clientSecret"));

        Token token = null;
        
		try {
			token = GSONConverted.fromJson(response.body().string(), Token.class, false, null);
		} catch (IOException e) {
			 throw new AccessTokenException("Error transforming the access token variable from JSON object to JSON string: ", e);
		}

        return token.getAccessToken();

    }

}
