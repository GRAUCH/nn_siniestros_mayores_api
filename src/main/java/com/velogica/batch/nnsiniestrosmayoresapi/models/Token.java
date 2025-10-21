package com.velogica.batch.nnsiniestrosmayoresapi.models;

import java.io.Serializable;

import com.google.gson.annotations.SerializedName;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Token implements Serializable {

	private static final long serialVersionUID = 6697648622053918538L;

	@SerializedName(value = "token_type")
	private String tokenType;
	@SerializedName(value = "expires_in")
	private String expiresIn;
	@SerializedName(value = "ext_expires_in")
	private String extExpiresIn;
	@SerializedName(value = "expires_on")
	private String expiresOn;
	@SerializedName(value = "not_before")
	private String notBefore;
	@SerializedName(value = "resource")
	private String resource;
	@SerializedName(value = "access_token")
	private String accessToken;
}
