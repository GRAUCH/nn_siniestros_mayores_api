package com.velogica.batch.nnsiniestrosmayoresapi.thirdpartyservices;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import com.velogica.batch.nnsiniestrosmayoresapi.config.SingletonProperties;
import com.velogica.batch.nnsiniestrosmayoresapi.exceptions.ApiSeniorException;
import com.velogica.client.models.AccessToken;
import com.velogica.client.nn_senior.model.ThirdPartiesPoliciesListResponse;
import com.velogica.client.nn_senior.model.ThirdPartiesPolicyItemResponse;
import com.velogica.client.services.NNService;

public class NNSeniorApi {

	private static final String ALL_TYPES = "*/*";

	private static final String BEARER = "Bearer ";

	private static final String SUBSCRIPTION_KEY = "subscription_key";

	private static final String OCP_APIM_SUBSCRIPTION_KEY = "Ocp-Apim-Subscription-Key";

	private static final String AUTHORIZATION = "Authorization";

	private static final String ACCEPT = "Accept";

	private static final String GRANT_TYPE_KEY = "grant_type";
	private static final String GRANT_TYPE_VALUE = "grantType";

	private static final String CLIENT_SECRET_KEY = "client_secret";
	private static final String CLIENT_SECRET_VALUE = "clientSecret";

	private static final String CLIENT_ID_KEY = "client_id";
	private static final String CLIENT_ID_VALUE = "clientId";

	private Map<String, String> headers;
	private AccessToken accessToken;
	private SingletonProperties sp;

	public NNSeniorApi() throws IOException {

		// Properties
		this.sp = SingletonProperties.getInstance();

		String identityServerURL = sp.getProperty("urlToken");

		Map<String, String> data = new HashMap<>();

		data.put(GRANT_TYPE_KEY, sp.getProperty(GRANT_TYPE_VALUE));
		data.put(CLIENT_ID_KEY, sp.getProperty(CLIENT_ID_VALUE));
		data.put(CLIENT_SECRET_KEY, sp.getProperty(CLIENT_SECRET_VALUE));

		accessToken = NNService.getAccessToken(identityServerURL, data);

		headers = new HashMap<>();
		headers.put(ACCEPT, ALL_TYPES);
		headers.put(AUTHORIZATION, BEARER.concat(accessToken.getAccessToken()));
		headers.put(OCP_APIM_SUBSCRIPTION_KEY, sp.getProperty(SUBSCRIPTION_KEY));
		headers.put(SUBSCRIPTION_KEY, sp.getProperty(SUBSCRIPTION_KEY));

	}

	public ThirdPartiesPolicyItemResponse getPolicybyPolicyNo(String policyNo) throws ApiSeniorException {
		StringBuilder endpoint = new StringBuilder(sp.getProperty("url_base_NNSennior")).append("/policies/")
				.append(policyNo);

		ThirdPartiesPolicyItemResponse thirdPartiesPolicyItemResponse = NNService
				.getPolicyByPolicyNumber(endpoint.toString(), headers, accessToken.getAccessToken());

		if (thirdPartiesPolicyItemResponse == null) {
			throw new ApiSeniorException(endpoint.toString(), headers.toString(), accessToken.getAccessToken());
		}

		return thirdPartiesPolicyItemResponse;

	}

	public ThirdPartiesPoliciesListResponse getPoliciesByCustomerId(String customerId) throws ApiSeniorException {

		StringBuilder endpoint = new StringBuilder(sp.getProperty("url_base_NNSennior")).append("/customers/")
				.append(customerId).append("/policies");

		ThirdPartiesPoliciesListResponse thirdPartiesPoliciesListResponse = NNService
				.getCustomersByDni(endpoint.toString(), headers, accessToken.getAccessToken());

		if (thirdPartiesPoliciesListResponse == null) {
			throw new ApiSeniorException(endpoint.toString(), headers.toString(), accessToken.getAccessToken());
		}

		return thirdPartiesPoliciesListResponse;

	}
}