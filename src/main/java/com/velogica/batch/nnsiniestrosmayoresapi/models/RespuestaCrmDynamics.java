package com.velogica.batch.nnsiniestrosmayoresapi.models;

import java.io.Serializable;
import java.util.List;

import com.scortelemed.servicios.Expediente;
import com.scortelemed.servicios.Pago;
import com.scortelemed.servicios.Siniestro;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RespuestaCrmDynamics implements Serializable {

	private static final long serialVersionUID = -4127157210413788396L;

	private List<Siniestro> listaSiniestros;
	private List<Pago> listaPagos;
	private List<Expediente> listaExpedientes;

}
