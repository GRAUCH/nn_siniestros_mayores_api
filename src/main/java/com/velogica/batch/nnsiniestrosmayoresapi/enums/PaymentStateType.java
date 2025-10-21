package com.velogica.batch.nnsiniestrosmayoresapi.enums;

import java.util.stream.Stream;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Getter
public enum PaymentStateType {
	//sended to NN
	SUCCESESS(1, "SUCCESESS"), 
	PROCESSED(2, "PROCESSED"), 
	ACCEPTED(3, "ACCEPTED"), 
	CANCELED(4, "CANCELED"),
	FAILED(5, "FAILED"), 
	COMPLETED_ACCEPTED(6, "COMPLETED-ACCEPTED"),
	COMPLETED_CANCELED(6, "COMPLETED-CANCELED");

	private int code;
	private String description;

	public static PaymentStateType findByCode(int code) {
		return Stream.of(values()).filter(dst -> code == dst.getCode()).findFirst().orElse(null);
	}
}
