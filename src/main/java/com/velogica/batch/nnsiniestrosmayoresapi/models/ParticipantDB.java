package com.velogica.batch.nnsiniestrosmayoresapi.models;

import java.io.Serializable;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ParticipantDB implements Serializable {

	private static final long serialVersionUID = 4074960097058967043L;
	
	private String claimId;
	private long manId;
	private long participantId;
	private String participantNifCif;
	

}
