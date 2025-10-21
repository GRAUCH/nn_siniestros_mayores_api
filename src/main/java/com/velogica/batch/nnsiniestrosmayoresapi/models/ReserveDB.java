package com.velogica.batch.nnsiniestrosmayoresapi.models;

import java.io.Serializable;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReserveDB implements Serializable {

	private static final long serialVersionUID = 6669808804012841780L;
	
	int id;
	String claimId;
	long damageSeq;
	long payTo;
	int requestNo;
	int expenseId;
	double expenseSum; 
	double vat;
	int claimExpenseSeq;
	String crmReserveId;
}
