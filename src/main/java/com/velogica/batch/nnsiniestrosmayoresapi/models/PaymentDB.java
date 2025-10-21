package com.velogica.batch.nnsiniestrosmayoresapi.models;

import java.io.Serializable;
import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PaymentDB implements Serializable {

	private static final long serialVersionUID = -521086071683141307L;

	private int id; 
	private String claimId;
	private long damageSeq;
	private int claimExpenseSeq;
	private double expenseSum; 
	private int reportNo;
	private int requestNo;
	private String accountNo;
	private short physicalOrLegalPerson;
	private String nifCif;
	private String benefType;
	private double vat;
	private String status; 
	private String message;
	private String crmPaymentId;
	private String crmReserveId;
	private LocalDateTime datetime;
}
