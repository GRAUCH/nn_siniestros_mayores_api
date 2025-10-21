package com.velogica.batch.nnsiniestrosmayoresapi.models;

import java.io.Serializable;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RejectionCause implements Serializable {

	private static final long serialVersionUID = 4340613977466522983L;
	
	int codeNN;
	String nameNN;
	int codeNewco;
	String nameNewco;

}
