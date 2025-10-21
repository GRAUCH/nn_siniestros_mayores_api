package com.velogica.batch.nnsiniestrosmayoresapi.models;

import java.io.Serializable;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class NNApiForwardingObject implements Serializable {

	private static final long serialVersionUID = 2483449507570512341L;

	Long id;
	String stCode;
	String action;
	String damageSequence;
	String forwardingObject;
	short retriesNumber;
	DossierDB dossierDB;

}
