package com.velogica.batch.nnsiniestrosmayoresapi.models;

import java.io.Serializable;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * The Class QueryAndParameters.
 * 
 * Class to store the query and the parameters to create dynamic sql queries in
 * the dbUtils class.
 * @param <T>
 * @param <T>
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class QueryAndParameters implements Serializable {

	private static final long serialVersionUID = -5341076330649699304L;

	private String sqlQuery;
	private UpdateDossierDbQueryParameters queryParameters;

}
