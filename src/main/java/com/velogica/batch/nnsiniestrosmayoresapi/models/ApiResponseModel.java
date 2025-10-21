package com.velogica.batch.nnsiniestrosmayoresapi.models;

import java.io.Serializable;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ApiResponseModel<T> implements Serializable {

	private static final long serialVersionUID = -2897778596666123792L;

	private int statusCode;
	private String headers;
	private transient T body;

}
