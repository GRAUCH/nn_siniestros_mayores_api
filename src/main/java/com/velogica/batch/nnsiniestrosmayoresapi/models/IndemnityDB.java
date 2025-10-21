package com.velogica.batch.nnsiniestrosmayoresapi.models;

import java.io.Serializable;
import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class IndemnityDB implements Serializable {

	private static final long serialVersionUID = -4656641465326839940L;

	private int id; 
	private String claimId;
	private long damageSeq;
	private Integer evaluationNum; 
	private double indemSum; 
	private String paymentCase; 
	private int reportNo;
	private int requestNo;
	private String accountNo;
	private short physicalOrLegalPerson;
	private String nifCif;
	private String benefType;
	private String status; 
	private String message;
	private String crmPaymentId;
	private LocalDateTime datetime;
}
