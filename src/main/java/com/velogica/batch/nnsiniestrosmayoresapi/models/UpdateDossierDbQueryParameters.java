package com.velogica.batch.nnsiniestrosmayoresapi.models;

import java.io.Serializable;

import com.scortelemed.servicios.Expediente;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateDossierDbQueryParameters implements Serializable {

    private static final long serialVersionUID = 7115095095L;

    Integer requestNo;
    Long claimId;
    Long damageSeq;
    Expediente dossier;
    Integer evaluationNum;
    Boolean rejected;
    Double newScale;
    String stCode;
}
