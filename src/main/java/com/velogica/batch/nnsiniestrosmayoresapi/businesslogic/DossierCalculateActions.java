package com.velogica.batch.nnsiniestrosmayoresapi.businesslogic;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.apache.commons.collections4.CollectionUtils;

import com.scortelemed.servicios.Expediente;
import com.scortelemed.servicios.Pago;
import com.scortelemed.servicios.Provision;
import com.scortelemed.servicios.TipoEstadoExpediente;
import com.scortelemed.servicios.TipoMotivoEstadoExpediente;
import com.scortelemed.servicios.TipoPago;
import com.scortelemed.servicios.TipoPerceptor;
import com.scortelemed.servicios.TipoProvision;
import com.scortelemed.servicios.TipoReserva;
import com.scortelemed.servicios.TipoSubPago;
import com.velogica.batch.nnsiniestrosmayoresapi.constants.NNSiniestrosMayoresApiConstants;
import com.velogica.batch.nnsiniestrosmayoresapi.enums.TypeDossierAction;
import com.velogica.batch.nnsiniestrosmayoresapi.models.DossierDB;


import lombok.extern.slf4j.Slf4j;

@Slf4j
public class DossierCalculateActions {

    private DossierCalculateActions() {
        throw new IllegalStateException("DossierCalculateActions class");
    }

    /**
     * Checks the changes between a db dossier and a crm dossier, checks the
     * statuses and reasons for changes and returns a list of actions.
     *
     * @param crmDossier the crm dossier
     * @param dbDossier  the db dossier
     * @return the dossier actions
     */
    public static DossierActions calculateActions(Expediente crmDossier, DossierDB dbDossier) {
        // Checks for changes in status and reason
        String method = "calculateActions";
		log.info(NNSiniestrosMayoresApiConstants.START_METHOD, method);
        DossierActions dossierActions = null;
        List<TypeDossierAction> actions = null;
        switch (crmDossier.getCodigoEstado().getValue()) {
            case TipoEstadoExpediente._ABIERTO:
                log.info("Dossier open");
                if (dbDossier.getClaimId() == null && TipoMotivoEstadoExpediente._PTE_CIA
                        .equals(crmDossier.getTipoMotivoEstadoExpediente().getValue())) {
                    log.info("Dossier open_PTC_CIA");
                    dossierActions = initDossierActions(crmDossier, dbDossier, TypeDossierAction.NOTIFICATION);
                } else if (dbDossier.getClaimId() != null && TipoMotivoEstadoExpediente._POR_CIA
                        .equals(crmDossier.getTipoMotivoEstadoExpediente().getValue())) {
                    log.info("Dossier open_POR_CIA");
                    dossierActions = initDossierActions(crmDossier, dbDossier,
                            checkPreviousStatus(crmDossier, dbDossier.getDossier(), dbDossier.getDamageSeq()));
                }
                break;
            case TipoEstadoExpediente._ACEPTADO:
                if (TipoMotivoEstadoExpediente.PTE_CIA.getValue()
                        .equals(crmDossier.getTipoMotivoEstadoExpediente().getValue())
                        && TipoEstadoExpediente._ABIERTO.equals(dbDossier.getDossier().getCodigoEstado().getValue())) {

                    actions = new ArrayList<>();

                    // Generate payments
                    if (!CollectionUtils.sizeIsEmpty(crmDossier.getListaSiniestros()[0].getPagos())) {
                        actions.add(TypeDossierAction.INSERT_EXPENSE_PAYMENT);
                    }

                    actions.add(TypeDossierAction.EVALUATION_ACCEPTANCE);

                    dossierActions = initDossierActions(crmDossier, dbDossier, actions);
                }
                break;
            case TipoEstadoExpediente._RECHAZADO:
                // if the dossier has no associated object
                if (dbDossier.getDamageSeq() == null) {
                    if (existReserveProvision(crmDossier.getListaSiniestros()[0].getProvisiones())
                            && existReservePayment(crmDossier.getListaSiniestros()[0].getPagos())
                            && (!TipoEstadoExpediente._RECHAZADO
                                    .equals(dbDossier.getDossier().getCodigoEstado().getValue())
                                    || !crmDossier.getDuracionPoliza()
                                            .equals(dbDossier.getDossier().getDuracionPoliza()))) {
                        actions = Arrays.asList(TypeDossierAction.INSERT_DUMMY_OBJECT,
                                TypeDossierAction.INITIAL_ACCEPTANCE,
                                TypeDossierAction.INSERT_NEWCO_PARTICIPANT, TypeDossierAction.INSERT_EXPENSE_RESERVE,
                                TypeDossierAction.INSERT_EXPENSE_PAYMENT, TypeDossierAction.MARK_TO_REJECTION);
                        dossierActions = initDossierActions(crmDossier, dbDossier, actions);
                    } else {
                        actions = Arrays.asList(TypeDossierAction.MARK_TO_REJECTION_FAIL);
                        dossierActions = initDossierActions(crmDossier, dbDossier, actions);
                    }

                } else {
                    if (existReserveProvision(crmDossier.getListaSiniestros()[0].getProvisiones())
                            && existReservePayment(crmDossier.getListaSiniestros()[0].getPagos())) {
                        actions = Arrays.asList(TypeDossierAction.MARK_TO_REJECTION,
                                TypeDossierAction.INSERT_EXPENSE_PAYMENT);
                        dossierActions = initDossierActions(crmDossier, dbDossier, actions);
                    } else {
                        actions = Arrays.asList(TypeDossierAction.MARK_TO_REJECTION_FAIL);
                        dossierActions = initDossierActions(crmDossier, dbDossier, actions);
                    }
                }
                break;
            case TipoEstadoExpediente._REAPERTURADO:
                log.info("Dossier reopened");
                if (TipoEstadoExpediente._RECHAZADO.equals(dbDossier.getDossier().getCodigoEstado().getValue())
                        || TipoEstadoExpediente._CERRADO.equals(dbDossier.getDossier().getCodigoEstado().getValue())
                        || !TipoEstadoExpediente._REAPERTURADO
                                .equals(dbDossier.getDossier().getCodigoEstado().getValue())) {
                    actions = Arrays.asList(TypeDossierAction.REOPEN);
                    log.info("Actions added: REOPEN");
                    dossierActions = initDossierActions(crmDossier, dbDossier, actions);
                }
                break;
            case TipoEstadoExpediente._CERRADO:
				if ( TipoMotivoEstadoExpediente._ALCANZA_LIMITE.equals(crmDossier.getTipoMotivoEstadoExpediente().getValue())
					 || TipoMotivoEstadoExpediente._ERROR.equals(crmDossier.getTipoMotivoEstadoExpediente().getValue())
					 || TipoMotivoEstadoExpediente._FALLECIMIENTO.equals(crmDossier.getTipoMotivoEstadoExpediente().getValue())
					 || TipoMotivoEstadoExpediente._FRAUDE.equals(crmDossier.getTipoMotivoEstadoExpediente().getValue())
					 || TipoMotivoEstadoExpediente._POR_CIA.equals(crmDossier.getTipoMotivoEstadoExpediente().getValue())
					 || TipoMotivoEstadoExpediente._DUPLICADO.equals(crmDossier.getTipoMotivoEstadoExpediente().getValue())){
					actions = Arrays.asList(TypeDossierAction.CLOSE);
					dossierActions = initDossierActions(crmDossier, dbDossier, actions);
				}
                break;
            default:
                break;
        }

        log.info(NNSiniestrosMayoresApiConstants.FINISH_METHOD, method);
        return dossierActions;
    }

    /**
     * Check previous status.
     * 
     * @param damageSeq
     *
     * @param crmDossier the crm dossier
     * @param dbDossier  the db dossier
     * @return the list
     */
    private static List<TypeDossierAction> checkPreviousStatus(Expediente crmDossier, Expediente dbDossier,
            String damageSeq) {
        List<TypeDossierAction> actions = null;
        switch (dbDossier.getCodigoEstado().getValue()) {
            case TipoEstadoExpediente._ABIERTO:
            case TipoEstadoExpediente._REAPERTURADO:
                actions = openDossierActions(crmDossier, dbDossier, damageSeq);
                break;
            default:
                break;
        }

        return actions;
    }

    private static List<TypeDossierAction> openDossierActions(Expediente crmDossier, Expediente dbDossier,
            String damageSeq) {
        List<TypeDossierAction> actions = new ArrayList<>();
        // if it is the first time
        if (damageSeq == null) {
            log.info("openDossierAction - first time");
            actions.addAll(Arrays.asList(TypeDossierAction.INSERT_OBJECT, TypeDossierAction.INITIAL_ACCEPTANCE,
                    TypeDossierAction.INSERT_NEWCO_PARTICIPANT, TypeDossierAction.INSERT_PARTICIPANT));
        } else {
            log.info("openDossierAction - exists claim");
            boolean existClaims = isEmpty(dbDossier.getListaSiniestros()) && isEmpty(crmDossier.getListaSiniestros());
            // if a new object is added
            if (!existClaims
                    && !dbDossier.getListaSiniestros()[0].getTipoCausaAccidente().getValue()
                            .equals(crmDossier.getListaSiniestros()[0].getTipoCausaAccidente().getValue())
                    || !dbDossier.getListaSiniestros()[0].getCodigoCie().getCodigoCie()
                            .equals(crmDossier.getListaSiniestros()[0].getCodigoCie().getCodigoCie())) {
                // Modify Object(modification)
                actions.add(TypeDossierAction.MODIFY_OBJECT);
            }
            // if you have changed the IBAN of an existing participant
            if (crmDossier.getCandidato().getIban() != null && (dbDossier.getCandidato().getIban() == null
                    || !crmDossier.getCandidato().getIban().equals(dbDossier.getCandidato().getIban()))) {
                actions.add(TypeDossierAction.INSERT_PARTICIPANT);
            }

            // if you have changed the age of an existing participan
            if (!crmDossier.getCandidato().getEdadActuarial().equals(dbDossier.getCandidato().getEdadActuarial())) {
                actions.add(TypeDossierAction.INSERT_PARTICIPANT);
            }
        }

        // Generate reserves
        if (!CollectionUtils.sizeIsEmpty(crmDossier.getListaSiniestros()[0].getProvisiones())) {
            actions.add(TypeDossierAction.INSERT_EXPENSE_RESERVE);
        }
        // Generate payments
        if (!CollectionUtils.sizeIsEmpty(crmDossier.getListaSiniestros()[0].getPagos())) {
            actions.add(TypeDossierAction.INSERT_EXPENSE_PAYMENT);
        }

        return actions;
    }

    private static <T> boolean isEmpty(T[] arr) {
        boolean isEmpty = true;
        if (arr != null && arr.length > 0) {
            isEmpty = false;
        }
        return isEmpty;
    }

    /**
     * Inits the dossier actions.
     *
     * @param crmDossier        the crm dossier
     * @param dbDossier         the db dossier
     * @param typeDossierAction the type dossier action
     * @return the dossier actions
     */
    private static DossierActions initDossierActions(Expediente crmDossier, DossierDB dbDossier,
            TypeDossierAction typeDossierAction) {
        DossierActions dossierActions = new DossierActions();

        // we updated the database dossier with crm dossier, and the request number with
        // value of requestNo field of the dossier datatable
        DossierDB dossierDBupdatedOfCrm = new DossierDB();
        dossierDBupdatedOfCrm.setDossier(crmDossier);
        dossierDBupdatedOfCrm.setRequestNo(dbDossier.getRequestNo());
        dossierDBupdatedOfCrm.setClaimId(dbDossier.getClaimId());
        dossierDBupdatedOfCrm.setDamageSeq(dbDossier.getDamageSeq());
        dossierActions.setDossierDB(dossierDBupdatedOfCrm);

        dossierActions.addAction(typeDossierAction);

        return dossierActions;
    }

    /**
     * Inits the dossier actions.
     *
     * @param crmDossier        the crm dossier
     * @param dbDossier         the db dossier
     * @param typeDossierAction the type dossier action
     * @return the dossier actions
     */
    private static DossierActions initDossierActions(Expediente crmDossier, DossierDB dbDossier,
            List<TypeDossierAction> typeDossierAction) {
        DossierActions dossierActions = new DossierActions();

        // we updated the database dossier with crm dossier, and the request number with
        // value of requestNo field of the dossier datatable
        DossierDB dossierDBupdatedOfCrm = new DossierDB();
        dossierDBupdatedOfCrm.setDossier(crmDossier);
        dossierDBupdatedOfCrm.setDossierBeforeUpdate(dbDossier.getDossier());
        dossierDBupdatedOfCrm.setRequestNo(dbDossier.getRequestNo());
        dossierDBupdatedOfCrm.setClaimId(dbDossier.getClaimId());
        dossierDBupdatedOfCrm.setDamageSeq(dbDossier.getDamageSeq());
        dossierDBupdatedOfCrm.setNewScale(dbDossier.getNewScale());
        dossierActions.setDossierDB(dossierDBupdatedOfCrm);

        dossierActions.addActions(typeDossierAction);

        return dossierActions;
    }

    /**
     * Exist reserve provision.
     * 
     * This method checks if there is a reserve provision associated with the
     * dossier.
     *
     * @param crmProvisions the crm provisions
     * @return true, if successful
     */
    private static boolean existReserveProvision(Provision[] crmProvisions) {
        boolean exists = false;
        if (!CollectionUtils.sizeIsEmpty(crmProvisions)) {
            for (Provision crmProvision : crmProvisions) {
                if (crmProvision.getTipoProvision().getValue().equals(TipoProvision._RESERVA_COLABORADOR)
                        && (crmProvision.getTipoReserva().getValue().equals(TipoReserva._MEDICO))) {
                    exists = true;
                }
            }
        }
        return exists;
    }

    /**
     * Exist reserve payment.
     *
     * This method checks if there is a reservation payment associated with the
     * dossier.
     * 
     * @param crmPayments the crm payments
     * @return true, if successful
     */
    private static boolean existReservePayment(Pago[] crmPayments) {
        boolean exists = false;
        if (!CollectionUtils.sizeIsEmpty(crmPayments)) {
            for (Pago crmPayment : crmPayments) {
                if (crmPayment.getTipoPago().getValue().equals(TipoPago._FINAL)
                        && crmPayment.getTipoPerceptor().getValue().equals(TipoPerceptor._COLABORADOR)
                        && crmPayment.getTipoSubPago().getValue().equals(TipoSubPago._MEDICO)) {
                    exists = true;
                }
            }

        }
        return exists;
    }
}
