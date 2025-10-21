package com.velogica.batch.nnsiniestrosmayoresapi.models;

import java.io.Serializable;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * On the one hand as the "forwarding_object" field of the "nn_api_forwarding"
 * table is a json string field and also in java the json object is better read
 * than the json string.
 * 
 * On the other hand, the acceptance endpoint does not need the json body, but
 * it does need the request parameters.
 * 
 * This class is used to map the json string from the database to a java object
 * and then use the fields of the class as request parameters of the acceptance
 * endpoint.
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AcceptRequestParameters implements Serializable {

	private static final long serialVersionUID = -4262997873861474232L;

	String policyNumber;
	String claimId;
	String requestNo;

}
