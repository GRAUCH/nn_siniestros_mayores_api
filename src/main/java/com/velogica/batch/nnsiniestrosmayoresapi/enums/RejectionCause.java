//package com.velogica.batch.nnsiniestrosmayoresapi.enums;
//
//import java.util.stream.Stream;
//
//import lombok.AccessLevel;
//import lombok.AllArgsConstructor;
//import lombok.Getter;
//
//@AllArgsConstructor(access = AccessLevel.PRIVATE)
//@Getter
//public enum RejectionCause {
//	EXCLUSION(18, "EXCLUSION"),
//	NON_PAYMENT_INSURANCE_PREMIUM(14,"FALTA_PAGO_PRIMAS"),
//	WARRANTY_DOES_NOT_APPLY_NO_COVERAGE(29,"GARANTIA_NO_ENCONTRADA"),
//	PRESCRIPTION(30,"PRESCRIPCIOON"),
//	INSURANCE_COMPANY_DESCISION(31,"POR_CIA"),
//	DATE_OF_LOSS_AFTER_VALIDITY_OF_THE_POLICY(32,"FECHA_POS_SUSCRIPCION"),
//	DOES_NOT_MEET_THE_CONDITIONS_REQUIREMENTS(33,"NO_CUMPLE_REQUISITOS"),
//	INSURED_REFUSES_TO_PROVIDE_EVIDENCE(34,"ASEGURADO_NO_APORTA_PREUBAS"),
//	UNDECLARED_BACKGROUND(36,"PREEXISTENCIA"),
//	POLICY_IS_NOT_IN_FORCE(37,"POLIZA_NO_EN_VIGOR"),
//	DATE_OF_LOSS_PRIOR_TO_VALIDITY_OF_THE_POLICY(48,"FECHA_ANT_SUSCRIPCION");
//	
//	private int code;
//	private String description;
//
//	public static RejectionCause findByDescription(String description) {
//		return Stream.of(values()).filter(rejCau -> description.equals(rejCau.getDescription())).findFirst().orElse(null);
//	}
//}
