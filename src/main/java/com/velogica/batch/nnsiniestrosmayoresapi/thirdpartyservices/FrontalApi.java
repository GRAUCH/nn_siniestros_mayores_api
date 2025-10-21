package com.velogica.batch.nnsiniestrosmayoresapi.thirdpartyservices;

import java.io.IOException;
import java.rmi.RemoteException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import javax.xml.rpc.ServiceException;

import com.scortelemed.servicios.Expediente;
import com.scortelemed.servicios.Frontal;
import com.scortelemed.servicios.FrontalServiceLocator;
import com.scortelemed.servicios.Pago;
import com.scortelemed.servicios.Provision;
import com.scortelemed.servicios.RespuestaCRM;
import com.scortelemed.servicios.RespuestaCRMInforme;
import com.scortelemed.servicios.Siniestro;
import com.scortelemed.servicios.TipoEstadoPago;
import com.scortelemed.servicios.Usuario;
import com.velogica.batch.nnsiniestrosmayoresapi.config.SingletonProperties;
import com.velogica.batch.nnsiniestrosmayoresapi.enums.PaymentStateType;
import com.velogica.batch.nnsiniestrosmayoresapi.models.IndemnityDB;
import com.velogica.batch.nnsiniestrosmayoresapi.models.PaymentDB;
import com.velogica.batch.nnsiniestrosmayoresapi.utils.StringUtils;

import lombok.extern.slf4j.Slf4j;

/**
 * The Class FrontalUtils. 
 * 
 * Service to integrate Microsoft Crm Dynamics with the application over SOAP API.
 */
@Slf4j
public class FrontalApi {
    private static final String MSG_MODIFY_ERROR = "It could not modify the dossier with id: {}, at {}, error:{}";

    /** The Constant YYYYMMDD_HHMMSS. */
    private static final String YYYYMMDD_HHMMSS = "yyyyMMdd HH:mm:ss";

    /** The sp. */
    private SingletonProperties sp;

    /** The frontal. */
    private Frontal frontal;

    /** The user. */
    private Usuario user;
    
	
	/** The number utils. */
	private final StringUtils stringUtils;

    /**
     * Instantiates a new frontal utils.
     *
     * @param pass     the pass
     * @param domain   the domain
     * @param ou       the ou
     * @param userName the user name
     * @throws IOException      Signals that an I/O exception has occurred.
     * @throws ServiceException the service exception
     */
    public FrontalApi(String pass, String domain, String ou, String userName) throws ServiceException, IOException {
        sp = SingletonProperties.getInstance();

        // instance frontal
        FrontalServiceLocator fs = new FrontalServiceLocator();
        fs.setFrontalPortEndpointAddress(sp.getProperty("frontalPort_address"));
        frontal = fs.getFrontalPort();

        // instance user
        user = new Usuario(pass, domain, ou, userName);
        
        stringUtils = new StringUtils();
    }

    /**
     * Gets the sinister dossiers by range dates.
     *
     * @param cia       the cia
     * @param startDate the start date
     * @param endDate   the end date
     * @return the sinister dossiers by range dates
     * @throws RemoteException the remote exception
     */
    public RespuestaCRMInforme getSinisterDossiersByRangeDates(String cia, LocalDateTime startDate,
            LocalDateTime endDate) throws RemoteException {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(YYYYMMDD_HHMMSS);
        return frontal.informeExpedientesSiniestros(user, cia, null, null, startDate.format(formatter),
                endDate.format(formatter));
    }


    /**
     * Update sinister dossier.
     *
     * @param maxSearchLimiter the max search limiter
     * @param dossier          the dossier
     * @param sinister         the sinister
     * @return true, if successful
     * @throws IOException      Signals that an I/O exception has occurred.
     * @throws ServiceException the service exception
     */
    public boolean updateSinisterDossier(int maxSearchLimiter, Expediente dossier, Siniestro sinister)
            throws IOException, ServiceException {
        boolean expedienteModificadoEnCRM = false;
        int searchLimiter = 0;
        RespuestaCRM crmResponse = null;

        log.info("It modifies dossier frontal to the dossier: {}", dossier.getCodigoST());
        try {
            while (!expedienteModificadoEnCRM && searchLimiter < maxSearchLimiter) {
                Thread.sleep(5000);

                log.info("It modifies dossier frontal try: {}", searchLimiter);
                crmResponse = frontal.modificaSiniestro(user, sinister, null, null, null);

                if (crmResponse.getErrorCRM() == null || crmResponse.getErrorCRM().getDetalle() == null) {
                    expedienteModificadoEnCRM = true;
                } else {
                    log.error(MSG_MODIFY_ERROR, dossier.getCodigoST(),
                            LocalDateTime.now(), crmResponse.getErrorCRM().getDetalle());
                }

                searchLimiter++;
            }
        } catch (InterruptedException e) {
            log.error(MSG_MODIFY_ERROR, dossier.getCodigoST(),
                    LocalDateTime.now(), e);
            Thread.currentThread().interrupt();

        }

        return expedienteModificadoEnCRM;

    }
    
    /**
	 * Update crm payments.
	 *
	 * @param dossier the dossier
	 * @param paymentDB the payment DB
	 * @throws ServiceException the service exception
	 * @throws RemoteException the remote exception
	 */
	public boolean updateCrmPayments(Expediente dossier, PaymentDB paymentDB) throws ServiceException, RemoteException {

		boolean isUpdate = false;

		Siniestro siniestro = null;
		String comentario = null;
		String descripcion = null;
		List<Pago> listaPagosSiniestro;
		List<Pago> listaPagos;
		Pago pago = null;
		Pago[] pagos = null;

		DateTimeFormatter df2 = DateTimeFormatter.ofPattern("yyyy/MM/dd");
		LocalDateTime fecha = paymentDB.getDatetime();

		Expediente expediente = dossier;

		if (expediente != null && expediente.getListaSiniestros() != null
				&& expediente.getListaSiniestros().length > 0) {
			siniestro = expediente.getListaSiniestros(0);
			if (siniestro != null && siniestro.getPagos() != null && siniestro.getPagos().length > 0) {
				listaPagosSiniestro = obtenerListaPagos(siniestro);
				if (paymentDB.getCrmPaymentId() != null && !paymentDB.getCrmPaymentId().isEmpty()) {
					pago = buscarPagoPorCodigoSt(listaPagosSiniestro, paymentDB.getCrmPaymentId());
					if (pago != null) {

						// ESTADO PAGO
						if ( paymentDB.getStatus().toUpperCase()
								.equals(PaymentStateType.CANCELED.getDescription())) {
							pago.setEstadoPago(TipoEstadoPago.RECHAZADO);
							// DESCRIPCION
							String[] cadenaTexto2 = { "FECHA RECHAZO: " + df2.format(fecha) + " | ERROR: "
									+   paymentDB.getMessage().trim() != null ? paymentDB.getMessage()
											: "Error no definido por Nationale Nederlanded" };
							descripcion = stringUtils.devolverTextoInterlineado(cadenaTexto2);
							if (stringUtils.campoContieneInformacion(descripcion)) {
								if (stringUtils.campoContieneInformacion(pago.getDescripcion())) {
									pago.setDescripcion(pago.getDescripcion() + "\n" + descripcion);
								} else {
									pago.setDescripcion(descripcion);
								}
							}

						} else {
							pago.setEstadoPago(TipoEstadoPago.ACEPTADO);

							// COMENTARIO
							String[] cadenaTexto1 = { "FECHA PAGO: " + df2.format(fecha), "IMPORTE PAGO: "
									+ stringUtils.convertToStringDecimal(paymentDB.getExpenseSum()) + "\u20ac",
							};
							comentario = stringUtils.devolverTextoInterlineado(cadenaTexto1);
							if (stringUtils.campoContieneInformacion(comentario)) {
								if (stringUtils.campoContieneInformacion(pago.getComentarios())) {
									pago.setComentarios(pago.getComentarios() + "\n" + comentario);
								} else {
									pago.setComentarios(comentario);
								}
							}
						}

						// FECHA ESTADO PAGO
						pago.setFechaEstado(df2.format(LocalDateTime.now()));
						
						listaPagos = new ArrayList<>();
						listaPagos.add(pago);
						
						pagos = new Pago[listaPagos.size()];
						pagos = listaPagos.toArray(pagos);

						frontal.modificaSiniestro(user, siniestro, null, null, pagos);
						
						isUpdate = true;

					}
				}
			}
		}
		return isUpdate; 
	}
	
	/**
	 * Update crm payments.
	 *
	 * @param dossier the dossier
	 * @param indemnityDB the indemnity DB
	 * @return true, if successful
	 * @throws ServiceException the service exception
	 * @throws RemoteException the remote exception
	 */
	public boolean updateCrmPayments(Expediente dossier, IndemnityDB indemnityDB) throws ServiceException, RemoteException {

		boolean isUpdate = false;

		Siniestro siniestro = null;
		String comentario = null;
		String descripcion = null;
		List<Pago> listaPagosSiniestro;
		List<Pago> listaPagos;
		Pago pago = null;
		Pago[] pagos = null;

		DateTimeFormatter df2 = DateTimeFormatter.ofPattern("yyyy/MM/dd");
		LocalDateTime fecha = indemnityDB.getDatetime();

		Expediente expediente =dossier;
		if (expediente != null && expediente.getListaSiniestros() != null
				&& expediente.getListaSiniestros().length > 0) {
			siniestro = expediente.getListaSiniestros(0);
			if (siniestro != null && siniestro.getPagos() != null && siniestro.getPagos().length > 0) {
				listaPagosSiniestro = obtenerListaPagos(siniestro);
				if (indemnityDB.getCrmPaymentId() != null && !indemnityDB.getCrmPaymentId().isEmpty()) {
					pago = buscarPagoPorCodigoSt(listaPagosSiniestro, indemnityDB.getCrmPaymentId());
					if (pago != null) {

						// ESTADO PAGO
						if ( indemnityDB.getStatus().toUpperCase()
								.equals(PaymentStateType.CANCELED.getDescription())) {
							pago.setEstadoPago(TipoEstadoPago.RECHAZADO);
							// DESCRIPCION
							String[] cadenaTexto2 = { "FECHA RECHAZO: " + df2.format(fecha) + " | ERROR: "
									+   indemnityDB.getMessage().trim() != null ? indemnityDB.getMessage()
											: "Error no definido por Nationale Nederlanded" };
							descripcion = stringUtils.devolverTextoInterlineado(cadenaTexto2);
							if (stringUtils.campoContieneInformacion(descripcion)) {
								if (stringUtils.campoContieneInformacion(pago.getDescripcion())) {
									pago.setDescripcion(pago.getDescripcion() + "\n" + descripcion);
								} else {
									pago.setDescripcion(descripcion);
								}
							}

						} else {
							pago.setEstadoPago(TipoEstadoPago.ACEPTADO);

							// COMENTARIO
							String[] cadenaTexto1 = { "FECHA PAGO: " + df2.format(fecha), "IMPORTE PAGO: "
									+ stringUtils.convertToStringDecimal(indemnityDB.getIndemSum()) + "\u20ac",
							};
							comentario = stringUtils.devolverTextoInterlineado(cadenaTexto1);
							if (stringUtils.campoContieneInformacion(comentario)) {
								if (stringUtils.campoContieneInformacion(pago.getComentarios())) {
									pago.setComentarios(pago.getComentarios() + "\n" + comentario);
								} else {
									pago.setComentarios(comentario);
								}
							}
						}

						// FECHA ESTADO PAGO
						pago.setFechaEstado(df2.format(LocalDateTime.now()));
						
						listaPagos = new ArrayList<>();
						listaPagos.add(pago);
						
						pagos = new Pago[listaPagos.size()];
						pagos = listaPagos.toArray(pagos);

						frontal.modificaSiniestro(user, siniestro, null, null, pagos);
						
						isUpdate = true;

					}
				}
			}
		}
		return isUpdate; 
	}


	public void updateCrmProvision(Siniestro damage, Provision provision) throws RemoteException{

		// Provision provision = Arrays.asList(damage.getProvisiones()).stream()
		// 	.filter(provisionItem -> provisionItem.getIdProvision().equals(idProvision)).findFirst().orElse(null);
		
			Provision[] provisions  = new Provision[1];
			provisions [0] = provision; 
		
		// 	if (provision != null) {
		// 		int provisionAmmount = Double.valueOf(provision.getImporte()).intValue();
		// 		damage.getCodigoCie().setDiasBaja(provisionAmmount);
				frontal.modificaSiniestro(user, damage,  provisions, null, null);
			// }
	}

	
	
	/**
	 * Obtener lista pagos.
	 *
	 * @param siniestro the siniestro
	 * @return the list
	 */
	private List<Pago> obtenerListaPagos(Siniestro siniestro) {
		List<Pago> listaPagos = new ArrayList<>();
		if (siniestro != null && siniestro.getPagos() != null) {
			for (int i = 0; i < siniestro.getPagos().length; i++) {
				listaPagos.add(siniestro.getPagos(i));
			}
		}

		return listaPagos;
	}

	/**
	 * Buscar pago por codigo st.
	 *
	 * @param listaPagosSiniestro the lista pagos siniestro
	 * @param crmPaymentId the crm payment id
	 * @return the pago
	 */
	private Pago buscarPagoPorCodigoSt(List<Pago> listaPagosSiniestro, String crmPaymentId) {
		Pago returnedPayment = null;
		if (listaPagosSiniestro != null) {
			for (int i = 0; i < listaPagosSiniestro.size(); i++) {
				if (listaPagosSiniestro.get(i).getIdPago().equals(crmPaymentId)) {
					returnedPayment = new Pago();
					returnedPayment = listaPagosSiniestro.get(i);
				}
			}
		}
		return returnedPayment;
	}
}
