package com.velogica.batch.nnsiniestrosmayoresapi.models;

import java.io.Serializable;

import com.scortelemed.servicios.Expediente;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DossierDB implements Serializable {

	private static final long serialVersionUID = -3038997521509662399L;

	private String requestNo;
	private String damageSeq;
	private String claimId;
	//This dossier is in fact crmDossier
	private Expediente dossier;
	//This dossier is in fact dbDossier previusly save (only use for payments)
	private Expediente dossierBeforeUpdate;
	private Integer evaluationNum;
	private Double newScale;

}
