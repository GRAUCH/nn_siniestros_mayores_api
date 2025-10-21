package com.velogica.batch.nnsiniestrosmayoresapi.utils;

import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import org.postgresql.util.PGobject;

import com.scortelemed.servicios.Expediente;
import com.velogica.batch.nnsiniestrosmayoresapi.config.SingletonProperties;
import com.velogica.batch.nnsiniestrosmayoresapi.models.DossierDB;
import com.velogica.batch.nnsiniestrosmayoresapi.models.IndemnityDB;
import com.velogica.batch.nnsiniestrosmayoresapi.models.NNApiForwardingObject;
import com.velogica.batch.nnsiniestrosmayoresapi.models.ParticipantDB;
import com.velogica.batch.nnsiniestrosmayoresapi.models.PaymentDB;
import com.velogica.batch.nnsiniestrosmayoresapi.models.QueryAndParameters;
import com.velogica.batch.nnsiniestrosmayoresapi.models.ReserveDB;
import com.velogica.batch.nnsiniestrosmayoresapi.models.UpdateDossierDbQueryParameters;

/**
 * The Class DataBaseUtils.
 */
public class DataBaseUtils {
    // ===============================//
    // Constants //
    // ===============================//
    /** The Constant ID. */
    private static final String ID = "id";

    /** The Constant DATE_PATTERN. */
    private static final String DATE_PATTERN = "yyyy/MM/dd";

    /** The Constant REQUEST_NO. */
    private static final String REQUEST_NO = "RequestNo";

    /** The Constant JSON. */
    private static final String JSON = "dossier_json";

    /** The Constant CLAIM_ID. */
    private static final String CLAIM_ID = "claimId";

    /** The Constant DAMAGE_SEQ. */
    private static final String DAMAGE_SEQ = "damageSeq";

    /** The Constant FORWARDING_OBJECT. */
    private static final String FORWARDING_OBJECT = "forwarding_object";

    /** The Constant RETRIES_NUMBER. */
    private static final String RETRIES_NUMBER = "retries_number";

    /** The Constant ACTION. */
    private static final String ACTION = "action";

    /** The Constant CODIGO_ST. */
    private static final String CODIGO_ST = "codigoST";

    /** The Constant VAT. */
    private static final String VAT = "vat";

    /** The Constant EXPENSE_SUM. */
    private static final String EXPENSE_SUM = "expenseSum";

    /** The Constant EXPENSE_ID. */
    private static final String EXPENSE_ID = "expenseId";

    /** The Constant PAY_TO. */
    private static final String PAY_TO = "payTo";

    /** The Constant PARTICIPANT_NIF_CIF. */
    private static final String PARTICIPANT_NIF_CIF = "participantNifCif";

    /** The Constant PARTICIPANT_ID. */
    private static final String PARTICIPANT_ID = "participantId";

    /** The Constant MAN_ID. */
    private static final String MAN_ID = "manId";

    /** The Constant CLAIM_EXPENSE_SEQ. */
    private static final String CLAIM_EXPENSE_SEQ = "claimExpenseSeq";

    /** The Constant MESSAGE. */
    private static final String MESSAGE = "message";

    /** The Constant STATUS. */
    private static final String STATUS = "status";

    /** The Constant BENEF_TYPE. */
    private static final String BENEF_TYPE = "benefType";

    /** The Constant NIF_CIF. */
    private static final String NIF_CIF = "nifCif";

    /** The Constant PHYSICAL_OR_LEGAL_PERSON. */
    private static final String PHYSICAL_OR_LEGAL_PERSON = "physicalOrLegalPerson";

    /** The Constant ACCOUNT_NO. */
    private static final String ACCOUNT_NO = "accountNo";

    /** The Constant REPORT_NO. */
    private static final String REPORT_NO = "reportNo";

    /** The Constant CRM_RESERVE_ID. */
    private static final String CRM_RESERVE_ID = "crmreserveid";

    /** The Constant CRM_PAYMENT_ID. */
    private static final String CRM_PAYMENT_ID = "crmpaymentid";

    /** The Constant DATE_TIME. */
    private static final String DATE_TIME = "dateTime";

    /** The Constant PAYMENT_CASE. */
    private static final String PAYMENT_CASE = "paymentCase";

    /** The Constant INDEM_SUM. */
    private static final String INDEM_SUM = "indemSum";

    /** The Constant EVALUATION_NUM. */
    private static final String EVALUATION_NUM = "evaluationNum";

    /** The Constant EVALUATION_NUM. */
    private static final String NEW_SCALE = "newScale";

    // ===============================//
    // SQL Statments //
    /** The Constant DELETE_NN_API_FORWARDING_BY_STCODE. */
    // ===============================//
    private static final String DELETE_NN_API_FORWARDING_BY_STCODE = "DELETE FROM nn_api_forwarding WHERE codigoST=?";

    /** The Constant SELECT_NN_API_FORWARDING_COUNT. */
    private static final String SELECT_NN_API_FORWARDING_COUNT = "SELECT count(*) FROM nn_api_forwarding WHERE retries_number <= 3";

    /** The Constant SELECT_NN_API_FORWARDING. */
    private static final String SELECT_NN_API_FORWARDING = "SELECT * FROM nn_api_forwarding WHERE retries_number <= 3";

    /** The Constant SELECT_RETRIES_NUMBER_NN_API_FORWARDING. */
    private static final String SELECT_RETRIES_NUMBER_NN_API_FORWARDING = "SELECT retries_number FROM nn_api_forwarding WHERE codigoST=?";

    /** The Constant INSERT_INTO_NN_API_FORWARDING. */
    private static final String INSERT_INTO_NN_API_FORWARDING = "INSERT INTO nn_api_forwarding(id, codigoST, requestNo, claimId, damageSeq, action, forwarding_object, retries_number) VALUES(?,?,?,?,?,?,?,?)";

    /** The Constant UPDATE_ACTION_INTO_NN_API_FORWARDING. */
    private static final String UPDATE_RETRIES_NUMBER_INTO_NN_API_FORWARDING = "UPDATE nn_api_forwarding SET retries_number=? WHERE codigoST=?";

    /** The Constant SELECT_DOSSIERS_BY_CODIGO_ST. */
    private static final String SELECT_DOSSIERS_BY_CODIGO_ST = "SELECT * FROM dossiers WHERE codigoST=?";

    /** The Constant SELECT_DOSSIERS_BY_DAMAGE_SEQUENCE. */
    private static final String SELECT_DOSSIERS_BY_DAMAGE_SEQUENCE = "SELECT * FROM dossiers WHERE damageSeq=?";

    /** The Constant SELECT_DOSSIERS_BY_CLAI_ID. */
    private static final String SELECT_DOSSIERS_BY_CLAIM_ID = "SELECT * FROM dossiers WHERE claimId=?";

    /** The Constant SELECT_REJECTION_DOSSIERS. */
    private static final String SELECT_REJECTION_DOSSIERS = "SELECT d.dossier_json, d.claimid, d.requestno, d.damageseq "
            + "FROM dossiers d "
            + "INNER JOIN payments p " + "ON d.claimid = p.claimid " + "WHERE d.rejected IS TRUE "
            + "AND (p.status LIKE 'ACCEPTED' OR p.status LIKE 'COMPLETED-ACCEPTED')";

    /** The Constant DELETE_DOSSIERS. */
    private static final String DELETE_DOSSIERS = "DELETE FROM dossiers WHERE codigoST=?";

    /** The Constant INSERT_DOSSIERS. */
    private static final String INSERT_DOSSIERS = "INSERT INTO dossiers(codigoST, dossier_json, policyId, claimNo) VALUES(?,?,?,?)";

    /** The Constant INSERT_DOSSIERS. */
    private static final String INSERT_PARTICIPANTS = "INSERT INTO participants(claimId, manId, participantId, participantNifCif) VALUES(?,?,?,?)";

    /** The Constant SELECT_DOSSIERS_BY_CODIGO_ST. */
    private static final String SELECT_PARTICIPANT_BY_CLAIM_ID = "SELECT * FROM participants WHERE claimId=?";

    /** The Constant INSERT_RESERVES. */
    private static final String INSERT_RESERVES = "INSERT INTO reserves(claimId, damageSeq, payTo, requestNo, expenseId, expenseSum, vat, claimExpenseSeq, crmReserveId) VALUES(?,?,?,?,?,?,?,?,?)";

    /** The Constant SELECT_RESERVE_CLAIM_EXPENSE_SEQ_NULL. */
    private static final String SELECT_RESERVE_CLAIM_EXPENSE_SEQ_NULL = "SELECT * FROM reserves WHERE claimExpenseSeq=?";

    /** The Constant SELECT_RESERVE_BY_PROVISION_ID. */
    private static final String SELECT_RESERVE_BY_PROVISION_ID = "SELECT crmReserveId FROM reserves WHERE crmReserveId=?";

    /** The Constant SELECT_PAYMENTS_BY_PAYMENT_ID. */
    private static final String SELECT_PAYMENTS_BY_PAYMENT_ID = "SELECT crmPaymentId FROM payments WHERE crmPaymentId=?";

    /** The Constant UPDATE_CLAIM_EXPENSE_SEQ_RESERVES. */
    private static final String UPDATE_CLAIM_EXPENSE_SEQ_RESERVES = "UPDATE reserves SET claimExpenseSeq=? WHERE id=?";

    /** The Constant INSERT_PAYMENTS. */
    private static final String INSERT_PAYMENTS = "INSERT INTO payments(claimId, damageSeq, claimExpenseSeq, expenseSum, requestNo, reportNo, accountNo, physicalOrLegalPerson, nifCif, benefType, vat, crmPaymentId, crmReserveId) VALUES(?,?,?,?,?, nextval('payment_report_no_seq'),?,?,?,?,?,?,?)";

    /** The Constant SELECT_PAYMENT_BANK_ACCOUNT_NOT_NULL_AND_STATUS_NULL. */
    private static final String SELECT_PAYMENT_BANK_ACCOUNT_NOT_NULL_AND_STATUS_NULL = "SELECT * FROM payments WHERE accountNo IS NOT NULL AND claimExpenseSeq > 0  AND status IS NULL";

    /** The Constant UPDATE_STATUS_AND_MESSAGE_PAYMENTS. */
    private static final String UPDATE_STATUS_AND_MESSAGE_PAYMENTS = "UPDATE payments SET status=?, message=? WHERE id=?";

    /** The Constant UPDATE_STATUS_AND_MESSAGE_INDEMNITIES. */
    private static final String UPDATE_STATUS_AND_MESSAGE_INDEMNITIES= "UPDATE indemnity SET status=?, message=? WHERE id=?";

    /** The Constant UPDATE_CLAIM_EXPENSE_SEQ_PAYMENTS. */
    private static final String UPDATE_CLAIM_EXPENSE_SEQ_PAYMENTS = "UPDATE payments SET claimExpenseSeq = COALESCE((SELECT claimExpenseSeq  FROM reserves WHERE reserves.crmreserveid = payments.crmreserveid and reserves.claimExpenseSeq<>-1 and payments.expenseSum=reserves.expenseSum),-1), dateTime = NOW() WHERE claimExpenseSeq = -1";

    /** The Constant UPDATE_CLAIM_RESERVE_DAMAGE_SEQ. */
    private static final String UPDATE_CLAIM_RESERVE_DAMAGE_SEQ = "UPDATE reserves SET damageSeq = CAST ((SELECT damageSeq FROM dossiers WHERE dossiers.claimId = reserves.claimId) AS INTEGER) WHERE damageSeq = -1";

    /** The Constant SELECT_FAILURE_PAYMENTS. */
    private static final String SELECT_FAILURE_PAYMENTS = "SELECT * FROM payments WHERE status = 'SUCCESS' AND datetime IS NOT NULL AND datetime < now() - interval '360 minutes'";

    /** The Constant SELECT_PAYMENT_WHERE_STATUS_IS_ACCEPTED_OR_CANCELED. */
    private static final String SELECT_PAYMENT_WHERE_STATUS_IS_ACCEPTED_OR_CANCELED = "SELECT * FROM payments WHERE status LIKE 'ACCEPTED' OR status LIKE 'CANCELED' ";

    /** The Constant INSERT_INDEMNITY. */
    private static final String INSERT_INDEMNITY = "INSERT INTO indemnity (claimId, damageSeq, evaluationNum, indemSum, paymentCase, reportNo, requestNo, accountNo, physicalOrLegalPerson, nifCif, benefType, crmPaymentId) VALUES(?,?,?,?,?, nextval('payment_report_no_seq'),?,?,?,?,?,?)";

    /** The Constant SELECT_INDEMNITY_BY_PAGO_ID. */
    private static final String SELECT_INDEMNITY_BY_PAGO_ID = "SELECT crmPaymentId FROM indemnity WHERE crmPaymentId=?";

    /** The Constant SELECT_INDEMNITY_REPORT_NO_WHERE_EVALUATION_NUM_NULL. */
    private static final String SELECT_INDEMNITY_REPORT_NO_WHERE_EVALUATION_NUM_NULL = "SELECT reportNo FROM indemnity WHERE evaluationNum =-1";

    /** The Constant UPDATE_EVALUATION_NUM_REPORT_NO_INDEMNITY. */
    private static final String UPDATE_EVALUATION_NUM_REPORT_NO_INDEMNITY = "UPDATE indemnity "
            + "SET evaluationNum = COALESCE( " + "( " + "SELECT evaluationNum " + "FROM dossiers "
            + "WHERE indemnity.claimId = dossiers.claimId "
            + "AND indemnity.damageSeq = CAST (dossiers.damageSeq AS INTEGER) " + "AND evaluationNum IS NOT NULL "
            + "),-1), " + "dateTime = NOW() " + "WHERE reportNo =?;";

    /**
     * The Constant
     * SELECT_INDEMNITY_BANK_ACCOUNT_NOT_NULL_AND_EVALUATIONUM_NOT_NULL.
     */
    private static final String SELECT_INDEMNITY_BANK_ACCOUNT_NOT_NULL_AND_EVALUATIONUM_NOT_NULL = "SELECT * FROM indemnity WHERE accountNo IS NOT NULL AND evaluationNum <> -1  AND status IS NULL";

    /** The Constant UPDATE_STATUS_AND_MESSAGE_INDEMNITY. */
    private static final String UPDATE_STATUS_AND_MESSAGE_INDEMNITY = "UPDATE indemnity SET status=?, message=? WHERE id=?";

    /** The Constant SELECT_FAILURE_INDEMNITY. */
    private static final String SELECT_FAILURE_INDEMNITY = "SELECT * FROM  indemnity WHERE status = 'SUCCESS' AND datetime IS NOT NULL AND datetime < now() - interval '360 minutes'";

    /** The Constant SELECT_INDEMNITY_WHERE_STATUS_IS_ACCEPTED_OR_CANCELED. */
    private static final String SELECT_INDEMNITY_WHERE_STATUS_IS_ACCEPTED_OR_CANCELED = "SELECT * FROM indemnity WHERE status LIKE 'ACCEPTED' OR status LIKE 'CANCELED'";

    // ===============================//
    // Attributes //
    // ===============================//
    /** The sp. */
    private SingletonProperties sp;

    /**
     * Instantiates a new NN service.
     *
     * @throws IOException Signals that an I/O exception has occurred.
     */
    public DataBaseUtils() throws IOException {
        sp = SingletonProperties.getInstance();
    }

    /**
     * Gets the conecction.
     *
     * @return the conecction
     * @throws ClassNotFoundException the class not found exception
     * @throws SQLException           the SQL exception
     */
    private Connection getConecction() throws ClassNotFoundException, SQLException {
        Class.forName(sp.getProperty("datasource_driver"));

        return DriverManager.getConnection(sp.getProperty("datasource_url"), sp.getProperty("datasource_username"),
                sp.getProperty("datasource_password"));
    }

    /**
     * Insert.
     *
     * @param dossier  the dossier
     * @param policyId the policy id
     * @param claimNo  the claim no
     * @return the int
     * @throws SQLException           the SQL exception
     * @throws ClassNotFoundException the class not found exception
     */
    public int insertDossier(Expediente dossier, String policyId, String claimNo)
            throws SQLException, ClassNotFoundException {
        int registers = 0;

        try (Connection conn = getConecction(); PreparedStatement psInsert = conn.prepareStatement(INSERT_DOSSIERS);) {
            psInsert.setString(1, dossier.getCodigoST());
            PGobject dossierJson = new PGobject();
            dossierJson.setType("json");
            dossierJson.setValue(GSONConverted.toJSONString(dossier, Expediente.class, DATE_PATTERN));
            psInsert.setObject(2, dossierJson);
            psInsert.setString(3, policyId);
            psInsert.setString(4, claimNo);
            registers = psInsert.executeUpdate();
        } catch (SQLException e) {
            throw new SQLException(e);
        } catch (ClassNotFoundException e1) {
            throw new ClassNotFoundException("ClassNotFoundException for org.postgresql.Driver: ", e1);
        }
        return registers;
    }

    /**
     * Update dossier.
     *
     * @param requestNo     the request no
     * @param claimId       the claim id
     * @param damageSeq     the damage seq
     * @param dossier       the dossier
     * @param evaluationNum the evaluation num
     * @param rejected      the rejected
     * @param stCode        the st code
     * @return the int
     * @throws SQLException           the SQL exception
     * @throws ClassNotFoundException the class not found exception
     */
    public int updateDossier(Integer requestNo, Long claimId, Long damageSeq, Expediente dossier, Integer evaluationNum,
            Boolean rejected, Double newScale, String stCode) throws SQLException, ClassNotFoundException {
        int registers = 0;

        QueryAndParameters queryAndParameters = generateSqlQuery(requestNo, claimId, damageSeq, dossier, evaluationNum,
                rejected, newScale, stCode);

        try (Connection conn = getConecction();
                PreparedStatement psUpdate = conn.prepareStatement(queryAndParameters.getSqlQuery());) {

            int columnIndex = 1;
            if (queryAndParameters.getQueryParameters().getRequestNo() != null) {
                psUpdate.setInt(columnIndex, queryAndParameters.getQueryParameters().getRequestNo());
                columnIndex++;
            }
            if (queryAndParameters.getQueryParameters().getClaimId() != null) {
                psUpdate.setLong(columnIndex, queryAndParameters.getQueryParameters().getClaimId());
                columnIndex++;
            }
            if (queryAndParameters.getQueryParameters().getDamageSeq() != null) {
                psUpdate.setLong(columnIndex, queryAndParameters.getQueryParameters().getDamageSeq());
                columnIndex++;
            }
            if (queryAndParameters.getQueryParameters().getDossier() != null) {
                PGobject dossierJson = new PGobject();
                dossierJson.setType("json");
                dossierJson.setValue(GSONConverted.toJSONString(queryAndParameters.getQueryParameters().getDossier(),
                        Expediente.class, DATE_PATTERN));
                psUpdate.setObject(columnIndex, dossierJson);
                columnIndex++;
            }
            if (queryAndParameters.getQueryParameters().getEvaluationNum() != null) {
                psUpdate.setInt(columnIndex, queryAndParameters.getQueryParameters().getEvaluationNum());
                columnIndex++;
            }
            if (queryAndParameters.getQueryParameters().getRejected() != null) {
                psUpdate.setBoolean(columnIndex, queryAndParameters.getQueryParameters().getRejected());
                columnIndex++;
            }
            if (queryAndParameters.getQueryParameters().getNewScale() != null) {
                psUpdate.setDouble(columnIndex, queryAndParameters.getQueryParameters().getNewScale());
                columnIndex++;
            }
            if (queryAndParameters.getQueryParameters().getStCode() != null) {
                psUpdate.setString(columnIndex, queryAndParameters.getQueryParameters().getStCode());
                columnIndex++;
            }

            registers = psUpdate.executeUpdate();
        } catch (SQLException e) {
            throw new SQLException(e);
        } catch (ClassNotFoundException e1) {
            throw new ClassNotFoundException("ClassNotFoundException for org.postgresql.Driver: ", e1);
        }

        return registers;
    }

    /**
     * Generate sql query.
     * 
     * @param <T>
     *
     * @param requestNo     the request no
     * @param claimId       the claim id
     * @param damageSeq     the damage seq
     * @param dossier       the dossier
     * @param evaluationNum the evaluation num
     * @param rejected      the rejected
     * @param stCode        the st code
     * @return the query and parameters
     * @throws SQLException
     */
    private QueryAndParameters generateSqlQuery(Integer requestNo, Long claimId, Long damageSeq, Expediente dossier,
            Integer evaluationNum, Boolean rejected, Double newScale, String stCode) throws SQLException {

        QueryAndParameters queryAndParameters = null;

        StringBuilder sqlQuery = new StringBuilder("UPDATE dossiers SET");
        UpdateDossierDbQueryParameters queryParameters = null;

        if (requestNo != null) {
            sqlQuery.append(" requestNo=?");
            queryParameters = new UpdateDossierDbQueryParameters();
            queryParameters.setRequestNo(requestNo);
        }

        if (claimId != null) {
            if (queryParameters != null) {
                sqlQuery.append(",");
            } else {
                queryParameters = new UpdateDossierDbQueryParameters();
            }

            sqlQuery.append(" claimId=?");
            queryParameters.setClaimId(claimId);
        }
        if (damageSeq != null) {
            if (queryParameters != null) {
                sqlQuery.append(",");
            } else {
                queryParameters = new UpdateDossierDbQueryParameters();
            }

            sqlQuery.append(" damageSeq=?");
            queryParameters.setDamageSeq(damageSeq);

        }
        if (dossier != null) {
            if (queryParameters != null) {
                sqlQuery.append(",");
            } else {
                queryParameters = new UpdateDossierDbQueryParameters();
            }

            sqlQuery.append(" dossier_json=?");
            queryParameters.setDossier(dossier);

        }
        if (evaluationNum != null) {
            if (queryParameters != null) {
                sqlQuery.append(",");
            } else {
                queryParameters = new UpdateDossierDbQueryParameters();
            }

            sqlQuery.append(" evaluationNum=?");
            queryParameters.setEvaluationNum(evaluationNum);

        }

        if (rejected != null) {
            if (queryParameters != null) {
                sqlQuery.append(",");
            } else {
                queryParameters = new UpdateDossierDbQueryParameters();
            }

            sqlQuery.append(" rejected=?");
            queryParameters.setRejected(rejected);

        }

        if (newScale != null) {
            if (queryParameters != null) {
                sqlQuery.append(",");
            } else {
                queryParameters = new UpdateDossierDbQueryParameters();
            }

            sqlQuery.append(" newScale=?");
            queryParameters.setNewScale(newScale);

        }

        if (queryParameters != null) {
            sqlQuery.append(" WHERE codigoST=?");
            queryParameters.setStCode(stCode);

            queryAndParameters = new QueryAndParameters();
            queryAndParameters.setSqlQuery(sqlQuery.toString());
            queryAndParameters.setQueryParameters(queryParameters);
        } else {
            throw new SQLException("");
        }

        return queryAndParameters;
    }

    /**
     * Delete.
     *
     * @param codigoST the codigo ST
     * @return the int
     * @throws SQLException           the SQL exception
     * @throws ClassNotFoundException the class not found exception
     */
    public int deleteDossier(String codigoST) throws SQLException, ClassNotFoundException {
        int registers = 0;

        try (Connection conn = getConecction(); PreparedStatement psDelete = conn.prepareStatement(DELETE_DOSSIERS);) {
            psDelete.setString(1, codigoST);
            registers = psDelete.executeUpdate();
        } catch (SQLException e) {
            throw new SQLException(e);
        } catch (ClassNotFoundException e1) {
            throw new ClassNotFoundException("ClassNotFoundException for org.postgresql.Driver: ", e1);
        }
        return registers;
    }

    /**
     * Gets dossier by id.
     *
     * @param id the id
     * @return the dossier
     * @throws SQLException           the SQL exception
     * @throws ClassNotFoundException the class not found exception
     */
    public DossierDB getDossierById(String id) throws SQLException, ClassNotFoundException {
        DossierDB dossierDB = new DossierDB();
        Expediente expediente = null;
        ResultSet rs = null;
        try (Connection conn = getConecction();
                PreparedStatement psSelect = conn.prepareStatement(SELECT_DOSSIERS_BY_CODIGO_ST);) {
            psSelect.setObject(1, id);
            // This instruction should be between try to throw auto close, but
            // (psSelect.setObject(1, filter); must write it previosly to set parameter in
            // prepared statment), this instruction write it go out of try and we must close
            // manually
            rs = psSelect.executeQuery();
            while (rs.next()) {
                expediente = GSONConverted.fromJson(rs.getString(JSON), Expediente.class, false, DATE_PATTERN);
                dossierDB.setRequestNo(rs.getString(REQUEST_NO));
                dossierDB.setDamageSeq(rs.getString(DAMAGE_SEQ));
                dossierDB.setClaimId(rs.getString(CLAIM_ID));
                dossierDB.setEvaluationNum(rs.getInt(EVALUATION_NUM));
                dossierDB.setNewScale(rs.getDouble(NEW_SCALE));
                dossierDB.setDossier(expediente);
            }
        } catch (SQLException e) {
            throw new SQLException(e);
        } catch (ClassNotFoundException e1) {
            throw new ClassNotFoundException("ClassNotFoundException for org.postgresql.Driver: ", e1);
        } finally {
            if (rs != null) {
                rs.close();
            }
        }
        return dossierDB;
    }

    /**
     * Gets the dossier by damage sequence.
     *
     * @param damageSeq the damage seq
     * @return the dossier by damage sequence
     * @throws SQLException           the SQL exception
     * @throws ClassNotFoundException the class not found exception
     */
    public DossierDB getDossierByDamageSequence(Long damageSeq) throws SQLException, ClassNotFoundException {
        DossierDB dossierDB = new DossierDB();
        Expediente expediente = null;
        ResultSet rs = null;
        try (Connection conn = getConecction();
                PreparedStatement psSelect = conn.prepareStatement(SELECT_DOSSIERS_BY_DAMAGE_SEQUENCE);) {
            psSelect.setString(1, damageSeq.toString());
            // This instruction should be between try to throw auto close, but
            // (psSelect.setObject(1, filter); must write it previosly to set parameter in
            // prepared statment), this instruction write it go out of try and we must close
            // manually
            rs = psSelect.executeQuery();
            while (rs.next()) {
                expediente = GSONConverted.fromJson(rs.getString(JSON), Expediente.class, false, DATE_PATTERN);
                dossierDB.setRequestNo(rs.getString(REQUEST_NO));
                dossierDB.setDamageSeq(rs.getString(DAMAGE_SEQ));
                dossierDB.setClaimId(rs.getString(CLAIM_ID));
                dossierDB.setEvaluationNum(rs.getInt(EVALUATION_NUM));
                dossierDB.setNewScale(rs.getDouble(NEW_SCALE));
                dossierDB.setDossier(expediente);
            }
        } catch (SQLException e) {
            throw new SQLException(e);
        } catch (ClassNotFoundException e1) {
            throw new ClassNotFoundException("ClassNotFoundException for org.postgresql.Driver: ", e1);
        } finally {
            if (rs != null) {
                rs.close();
            }
        }
        return dossierDB;
    }

    /**
     * Gets the dossier by claim id.
     *
     * @param claimId the claim id
     * @return the dossier by claim id
     * @throws SQLException           the SQL exception
     * @throws ClassNotFoundException the class not found exception
     */
    public DossierDB getDossierByClaimId(String claimId) throws SQLException, ClassNotFoundException {
        DossierDB dossierDB = new DossierDB();
        Expediente expediente = null;
        ResultSet rs = null;
        try (Connection conn = getConecction();
                PreparedStatement psSelect = conn.prepareStatement(SELECT_DOSSIERS_BY_CLAIM_ID);) {
            psSelect.setObject(1, claimId);
            // This instruction should be between try to throw auto close, but
            // (psSelect.setObject(1, filter); must write it previosly to set parameter in
            // prepared statment), this instruction write it go out of try and we must close
            // manually
            rs = psSelect.executeQuery();
            while (rs.next()) {
                expediente = GSONConverted.fromJson(rs.getString(JSON), Expediente.class, false, DATE_PATTERN);
                dossierDB.setRequestNo(rs.getString(REQUEST_NO));
                dossierDB.setDamageSeq(rs.getString(DAMAGE_SEQ));
                dossierDB.setClaimId(rs.getString(CLAIM_ID));
                dossierDB.setEvaluationNum(rs.getInt(EVALUATION_NUM));
                dossierDB.setNewScale(rs.getDouble(NEW_SCALE));
                dossierDB.setDossier(expediente);
            }
        } catch (SQLException e) {
            throw new SQLException(e);
        } catch (ClassNotFoundException e1) {
            throw new ClassNotFoundException("ClassNotFoundException for org.postgresql.Driver: ", e1);
        } finally {
            if (rs != null) {
                rs.close();
            }
        }
        return dossierDB;
    }

    /**
     * Gets the dossier rejected to send.
     *
     * @return the dossier rejected to send
     * @throws SQLException           the SQL exception
     * @throws ClassNotFoundException the class not found exception
     */
    public List<DossierDB> getDossierRejectedToSend() throws SQLException, ClassNotFoundException {
        List<DossierDB> lsDossierDB = new ArrayList<>();
        Expediente expediente = null;
        try (Connection conn = getConecction();
                PreparedStatement psSelect = conn.prepareStatement(SELECT_REJECTION_DOSSIERS);
                ResultSet rs = psSelect.executeQuery();) {

            DossierDB dossierDB = null;

            while (rs.next()) {
                dossierDB = new DossierDB();
                expediente = GSONConverted.fromJson(rs.getString(JSON), Expediente.class, false, DATE_PATTERN);
                dossierDB.setClaimId(rs.getString(CLAIM_ID));
                dossierDB.setRequestNo(rs.getString(REQUEST_NO));
                dossierDB.setDamageSeq(rs.getString(DAMAGE_SEQ));
                dossierDB.setDossier(expediente);
                lsDossierDB.add(dossierDB);
            }
        } catch (SQLException e) {
            throw new SQLException(e);
        } catch (ClassNotFoundException e1) {
            throw new ClassNotFoundException("ClassNotFoundException for org.postgresql.Driver: ", e1);
        }
        return lsDossierDB;

    }

    /**
     * Insert NN api forwarding.
     *
     * @param id                    the id
     * @param stCode                the st code
     * @param requestNo             the request no
     * @param claimId               the claim id
     * @param damageSeq             the damage seq
     * @param action                the action
     * @param nnApiForwardingObject the nn api forwarding object
     * @param retriesNumber         the retries number
     * @return the int
     * @throws SQLException           the SQL exception
     * @throws ClassNotFoundException the class not found exception
     */
    public int insertNNApiForwarding(Long id, String stCode, String requestNo, String claimId, String damageSeq,
            String action, String nnApiForwardingObject, short retriesNumber)
            throws SQLException, ClassNotFoundException {
        int registers = 0;

        try (Connection conn = getConecction();
                PreparedStatement psInsert = conn.prepareStatement(INSERT_INTO_NN_API_FORWARDING)) {
            psInsert.setLong(1, id);
            psInsert.setString(2, stCode);
            psInsert.setString(3, requestNo);
            psInsert.setString(4, claimId);
            psInsert.setString(5, damageSeq);
            psInsert.setString(6, action);
            PGobject objectJson = new PGobject();
            objectJson.setType("json");
            objectJson.setValue(nnApiForwardingObject);
            psInsert.setObject(7, objectJson);
            psInsert.setShort(8, retriesNumber);
            registers = psInsert.executeUpdate();

        } catch (SQLException e) {
            throw new SQLException(e);
        } catch (ClassNotFoundException e1) {
            throw new ClassNotFoundException("ClassNotFoundException for org.postgresql.Driver: ", e1);
        }
        return registers;
    }

    /**
     * Gets the retries number by st code.
     *
     * @param stCode the st code
     * @return the retries number by st code
     * @throws SQLException           the SQL exception
     * @throws ClassNotFoundException the class not found exception
     */
    public short getRetriesNumberByStCode(String stCode) throws SQLException, ClassNotFoundException {
        short retriesNumber = 0;
        ResultSet rs = null;
        try (Connection conn = getConecction();
                PreparedStatement psSelect = conn.prepareStatement(SELECT_RETRIES_NUMBER_NN_API_FORWARDING)) {
            psSelect.setString(1, stCode);
            rs = psSelect.executeQuery();
            if (rs.next()) {
                retriesNumber = rs.getShort(1);
            }
        } catch (SQLException e) {
            throw new SQLException(e);
        } catch (ClassNotFoundException e1) {
            throw new ClassNotFoundException("ClassNotFoundException for org.postgresql.Driver: ", e1);
        } finally {
            if (rs != null) {
                rs.close();
            }
        }

        return retriesNumber;

    }

    /**
     * Gets the all NN api forwarding.
     *
     * @return the all NN api forwarding
     * @throws SQLException           the SQL exception
     * @throws ClassNotFoundException the class not found exception
     */
    public List<NNApiForwardingObject> getNNApiForwardingRetriesLessThan5()
            throws SQLException, ClassNotFoundException {
        List<NNApiForwardingObject> lsNNApiForwardingObject = new ArrayList<>();
        NNApiForwardingObject nnApiForwardingObject = null;
        try (Connection conn = getConecction();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(SELECT_NN_API_FORWARDING)) {
            while (rs.next()) {
                nnApiForwardingObject = new NNApiForwardingObject();
                nnApiForwardingObject.setId(rs.getLong(ID));
                nnApiForwardingObject.setStCode(rs.getString(CODIGO_ST));
                nnApiForwardingObject.setAction(rs.getString(ACTION));
                nnApiForwardingObject.setDamageSequence(rs.getString(DAMAGE_SEQ));
                nnApiForwardingObject.setForwardingObject(rs.getString(FORWARDING_OBJECT));
                nnApiForwardingObject.setRetriesNumber(rs.getShort(RETRIES_NUMBER));
                lsNNApiForwardingObject.add(nnApiForwardingObject);
            }
        } catch (SQLException e) {
            throw new SQLException(e);
        } catch (ClassNotFoundException e1) {
            throw new ClassNotFoundException("ClassNotFoundException for org.postgresql.Driver: ", e1);
        }
        return lsNNApiForwardingObject;
    }

    /**
     * Delete NN api forwarding.
     *
     * @param stCode the id
     * @return the int
     * @throws SQLException           the SQL exception
     * @throws ClassNotFoundException the class not found exception
     */
    public int deleteNNApiForwardingBySTCode(String stCode) throws SQLException, ClassNotFoundException {
        int registers = 0;

        try (Connection conn = getConecction();
                PreparedStatement psDelete = conn.prepareStatement(DELETE_NN_API_FORWARDING_BY_STCODE);) {
            psDelete.setString(1, stCode);
            registers = psDelete.executeUpdate();
        } catch (SQLException e) {
            throw new SQLException(e);
        } catch (ClassNotFoundException e1) {
            throw new ClassNotFoundException("ClassNotFoundException for org.postgresql.Driver: ", e1);
        }
        return registers;
    }

    /**
     * Update dossier action forwarding table.
     *
     * @param stCode the st code
     * @return the int
     * @throws SQLException           the SQL exception
     * @throws ClassNotFoundException the class not found exception
     */
    public int updateRetriesNumberForwardingTable(String stCode) throws SQLException, ClassNotFoundException {
        int registers = 0;

        if ((stCode != null)) {
            try (Connection conn = getConecction();
                    PreparedStatement psUpdate = conn.prepareStatement(UPDATE_RETRIES_NUMBER_INTO_NN_API_FORWARDING);) {
                psUpdate.setShort(1, (short) 7);
                psUpdate.setString(2, stCode);
                registers = psUpdate.executeUpdate();

            } catch (SQLException e) {
                throw new SQLException(e);
            } catch (ClassNotFoundException e1) {
                throw new ClassNotFoundException("ClassNotFoundException for org.postgresql.Driver: ", e1);
            }
        } else {
            throw new SQLException(" The parameters dossierAction and st code must not be null.");
        }

        return registers;
    }

    /**
     * Insert participant.
     *
     * @param claimId           the claim id
     * @param manId             the man id
     * @param participantId     the participant id
     * @param participantNifCif the participant nif cif
     * @return the int
     * @throws SQLException           the SQL exception
     * @throws ClassNotFoundException the class not found exception
     */
    public int insertParticipant(String claimId, long manId, long participantId, String participantNifCif)
            throws SQLException, ClassNotFoundException {
        int registers = 0;

        try (Connection conn = getConecction();
                PreparedStatement psInsert = conn.prepareStatement(INSERT_PARTICIPANTS);) {
            psInsert.setString(1, claimId);
            psInsert.setLong(2, manId);
            psInsert.setLong(3, participantId);
            psInsert.setString(4, participantNifCif);
            registers = psInsert.executeUpdate();
        } catch (SQLException e) {
            throw new SQLException(e);
        } catch (ClassNotFoundException e1) {
            throw new ClassNotFoundException("ClassNotFoundException for org.postgresql.Driver: ", e1);
        }
        return registers;
    }

    /**
     * Gets the participant by claim id.
     *
     * @param claimId the claim id
     * @return the participant by claim id
     * @throws SQLException           the SQL exception
     * @throws ClassNotFoundException the class not found exception
     */
    public List<ParticipantDB> getParticipantByClaimId(String claimId) throws SQLException, ClassNotFoundException {
        List<ParticipantDB> participantsDB = new ArrayList<>();
        ResultSet rs = null;
        try (Connection conn = getConecction();
                PreparedStatement psSelect = conn.prepareStatement(SELECT_PARTICIPANT_BY_CLAIM_ID);) {
            psSelect.setString(1, claimId);
            // This instruction should be between try to throw auto close, but
            // (psSelect.setObject(1, filter); must write it previosly to set parameter in
            // prepared statment), this instruction write it go out of try and we must close
            // manually
            rs = psSelect.executeQuery();
            while (rs.next()) {
                ParticipantDB participantDB = new ParticipantDB();
                participantDB.setClaimId(rs.getString(CLAIM_ID));
                participantDB.setManId(rs.getLong(MAN_ID));
                participantDB.setParticipantId(rs.getLong(PARTICIPANT_ID));
                participantDB.setParticipantNifCif(rs.getString(PARTICIPANT_NIF_CIF));

                participantsDB.add(participantDB);
            }
        } catch (SQLException e) {
            throw new SQLException(e);
        } catch (ClassNotFoundException e1) {
            throw new ClassNotFoundException("ClassNotFoundException for org.postgresql.Driver: ", e1);
        } finally {
            if (rs != null) {
                rs.close();
            }
        }
        return participantsDB;
    }

    /**
     * Insert reserve.
     *
     * @param reserve the reserve
     * @return the int
     * @throws SQLException           the SQL exception
     * @throws ClassNotFoundException the class not found exception
     */
    public int insertReserve(ReserveDB reserve) throws SQLException, ClassNotFoundException {
        int registers = 0;

        try (Connection conn = getConecction(); PreparedStatement psInsert = conn.prepareStatement(INSERT_RESERVES)) {
            psInsert.setString(1, reserve.getClaimId());
            psInsert.setLong(2, reserve.getDamageSeq());
            psInsert.setLong(3, reserve.getPayTo());
            psInsert.setInt(4, reserve.getRequestNo());
            psInsert.setInt(5, reserve.getExpenseId());
            psInsert.setDouble(6, reserve.getExpenseSum());
            psInsert.setDouble(7, reserve.getVat());
            psInsert.setInt(8, reserve.getClaimExpenseSeq());
            psInsert.setString(9, reserve.getCrmReserveId());
            registers = psInsert.executeUpdate();
        } catch (SQLException e) {
            throw new SQLException(e);
        } catch (ClassNotFoundException e1) {
            throw new ClassNotFoundException("ClassNotFoundException for org.postgresql.Driver: ", e1);
        }

        return registers;
    }

    /**
     * Update reserve.
     *
     * @param claimExpenseSeq the claim expense seq
     * @param id              the id
     * @return the int
     * @throws SQLException           the SQL exception
     * @throws ClassNotFoundException the class not found exception
     */
    public int updateReserve(int claimExpenseSeq, int id) throws SQLException, ClassNotFoundException {
        int registers = 0;

        try (Connection conn = getConecction();
                PreparedStatement psUpdate = conn.prepareStatement(UPDATE_CLAIM_EXPENSE_SEQ_RESERVES);) {
            psUpdate.setInt(1, claimExpenseSeq);
            psUpdate.setInt(2, id);
            registers = psUpdate.executeUpdate();
        } catch (SQLException e) {
            throw new SQLException(e);
        } catch (ClassNotFoundException e1) {
            throw new ClassNotFoundException("ClassNotFoundException for org.postgresql.Driver: ", e1);
        }

        return registers;
    }

    /**
     * Gets the reserves claim expense seq equals null.
     *
     * @return the reserves claim expense seq equals null
     * @throws SQLException           the SQL exception
     * @throws ClassNotFoundException the class not found exception
     */
    public List<ReserveDB> getReservesClaimExpenseSeqEqualsNull() throws SQLException, ClassNotFoundException {
        List<ReserveDB> lsReserves = new ArrayList<>();
        ResultSet rs = null;
        try (Connection conn = getConecction();
                PreparedStatement psSelect = conn.prepareStatement(SELECT_RESERVE_CLAIM_EXPENSE_SEQ_NULL);) {
            // When claimExpenserSeq = -1 it means that the attribute is null (has no value)
            psSelect.setInt(1, -1);

            // This instruction should be between try to throw auto close, but
            // (psSelect.setObject(1, filter); must write it previosly to set parameter in
            // prepared statment), this instruction write it go out of try and we must close
            // manually
            rs = psSelect.executeQuery();
            while (rs.next()) {
                ReserveDB reserveDB = new ReserveDB();
                reserveDB.setId(rs.getInt(ID));
                reserveDB.setClaimId(rs.getString(CLAIM_ID));
                reserveDB.setDamageSeq(rs.getLong(DAMAGE_SEQ));
                reserveDB.setPayTo(rs.getLong(PAY_TO));
                reserveDB.setRequestNo(rs.getInt(REQUEST_NO));
                reserveDB.setExpenseId(rs.getInt(EXPENSE_ID));
                reserveDB.setExpenseSum(rs.getDouble(EXPENSE_SUM));
                reserveDB.setVat(rs.getDouble(VAT));

                lsReserves.add(reserveDB);
            }
        } catch (SQLException e) {
            throw new SQLException(e);
        } catch (ClassNotFoundException e1) {
            throw new ClassNotFoundException("ClassNotFoundException for org.postgresql.Driver: ", e1);
        } finally {
            if (rs != null) {
                rs.close();
            }
        }
        return lsReserves;

    }

    /**
     * Update reserve damage seq.
     *
     * @return the int
     * @throws SQLException           the SQL exception
     * @throws ClassNotFoundException the class not found exception
     */
    public int updateReserveDamageSeq() throws SQLException, ClassNotFoundException {
        int registers = 0;

        try (Connection conn = getConecction();
                PreparedStatement psUpdate = conn.prepareStatement(UPDATE_CLAIM_RESERVE_DAMAGE_SEQ);) {
            registers = psUpdate.executeUpdate();
        } catch (SQLException e) {
            throw new SQLException(e);
        } catch (ClassNotFoundException e1) {
            throw new ClassNotFoundException("ClassNotFoundException for org.postgresql.Driver: ", e1);
        }

        return registers;

    }

    /**
     * Select reserve by provision id.
     *
     * @param id the id
     * @return true, if successful
     * @throws SQLException           the SQL exception
     * @throws ClassNotFoundException the class not found exception
     */
    public boolean selectReserveByProvisionId(String id) throws SQLException, ClassNotFoundException {
        boolean valret = false;
        ResultSet rs = null;
        try (Connection conn = getConecction();
                PreparedStatement psSelect = conn.prepareStatement(SELECT_RESERVE_BY_PROVISION_ID)) {
            psSelect.setString(1, id);
            rs = psSelect.executeQuery();
            if (rs.next()) {
                valret = true;
            }

        } catch (SQLException e) {
            throw new SQLException(e);
        } catch (ClassNotFoundException e1) {
            throw new ClassNotFoundException("ClassNotFoundException for org.postgresql.Driver: ", e1);
        } finally {
            if (rs != null) {
                rs.close();
            }
        }

        return valret;
    }

    /**
     * Insert payments.
     *
     * @param paymentDB the payment DB
     * @return the int
     * @throws SQLException           the SQL exception
     * @throws ClassNotFoundException the class not found exception
     */
    public int insertPayment(PaymentDB paymentDB) throws SQLException, ClassNotFoundException {
        int registers = 0;

        try (Connection conn = getConecction(); PreparedStatement psInsert = conn.prepareStatement(INSERT_PAYMENTS)) {
            psInsert.setString(1, paymentDB.getClaimId());
            psInsert.setLong(2, paymentDB.getDamageSeq());
            psInsert.setDouble(3, paymentDB.getClaimExpenseSeq());
            psInsert.setDouble(4, paymentDB.getExpenseSum());
            psInsert.setInt(5, paymentDB.getRequestNo());
            psInsert.setString(6, paymentDB.getAccountNo());
            psInsert.setShort(7, paymentDB.getPhysicalOrLegalPerson());
            psInsert.setString(8, paymentDB.getNifCif());
            psInsert.setString(9, paymentDB.getBenefType());
            psInsert.setDouble(10, paymentDB.getVat());
            psInsert.setString(11, paymentDB.getCrmPaymentId());
            psInsert.setString(12, paymentDB.getCrmReserveId());
            registers = psInsert.executeUpdate();
        } catch (SQLException e) {
            throw new SQLException(e);
        } catch (ClassNotFoundException e1) {
            throw new ClassNotFoundException("ClassNotFoundException for org.postgresql.Driver: ", e1);
        }

        return registers;
    }

    /**
     * Gets the payments bank account to send.
     * 
     * This method obtains payments that the bank account is not null,
     * claimExpeseSeq is notNull and the status is null.
     *
     * @return the payments bank account to send
     * @throws SQLException           the SQL exception
     * @throws ClassNotFoundException the class not found exception
     */
    public List<PaymentDB> getPaymentsToSend() throws SQLException, ClassNotFoundException {
        List<PaymentDB> lsPayments = new ArrayList<>();
        ResultSet rs = null;
        try (Connection conn = getConecction();
                PreparedStatement psSelect = conn
                        .prepareStatement(SELECT_PAYMENT_BANK_ACCOUNT_NOT_NULL_AND_STATUS_NULL);) {

            // This instruction should be between try to throw auto close, but
            // (psSelect.setObject(1, filter); must write it previosly to set parameter in
            // prepared statment), this instruction write it go out of try and we must close
            // manually
            rs = psSelect.executeQuery();
            while (rs.next()) {
                PaymentDB paymentDB = new PaymentDB();
                paymentDB.setId(rs.getInt(ID));
                paymentDB.setClaimId(rs.getString(CLAIM_ID));
                paymentDB.setDamageSeq(rs.getLong(DAMAGE_SEQ));
                paymentDB.setClaimExpenseSeq(rs.getInt((CLAIM_EXPENSE_SEQ)));
                paymentDB.setExpenseSum(rs.getDouble(EXPENSE_SUM));
                paymentDB.setRequestNo(rs.getInt(REQUEST_NO));
                paymentDB.setReportNo(rs.getInt(REPORT_NO));
                paymentDB.setAccountNo(rs.getString(ACCOUNT_NO));
                paymentDB.setPhysicalOrLegalPerson(rs.getShort(PHYSICAL_OR_LEGAL_PERSON));
                paymentDB.setNifCif(rs.getString(NIF_CIF));
                paymentDB.setBenefType(rs.getString(BENEF_TYPE));
                paymentDB.setVat(rs.getDouble(VAT));
                paymentDB.setStatus(rs.getString(STATUS));
                paymentDB.setMessage(rs.getString(MESSAGE));

                lsPayments.add(paymentDB);
            }
        } catch (SQLException e) {
            throw new SQLException(e);
        } catch (ClassNotFoundException e1) {
            throw new ClassNotFoundException("ClassNotFoundException for org.postgresql.Driver: ", e1);
        } finally {
            if (rs != null) {
                rs.close();
            }
        }
        return lsPayments;
    }

    /**
     * Gets the payments to cancel.
     * 
     * This method obtains payments that has not been processed by NN
     *
     * @return the payments info
     * @throws SQLException           the SQL exception
     * @throws ClassNotFoundException the class not found exception
     */
    public List<PaymentDB> getPaymentsToCancel() throws SQLException, ClassNotFoundException {
        List<PaymentDB> lsPayments = new ArrayList<>();
        ResultSet rs = null;
        try {
            Connection conn = getConecction();
            PreparedStatement psSelect = conn.prepareStatement(SELECT_FAILURE_PAYMENTS);
            // psSelect.setString(1, minutes);
            // This instruction should be between try to throw auto close, but
            // (psSelect.setObject(1, filter); must write it previosly to set parameter in
            // prepared statment), this instruction write it go out of try and we must close
            // manually
            rs = psSelect.executeQuery();
            while (rs.next()) {
                PaymentDB paymentDB = new PaymentDB();
                paymentDB.setId(rs.getInt(ID));
                paymentDB.setClaimId(rs.getString(CLAIM_ID));
                paymentDB.setDamageSeq(rs.getLong(DAMAGE_SEQ));
                paymentDB.setClaimExpenseSeq(rs.getInt((CLAIM_EXPENSE_SEQ)));
                paymentDB.setExpenseSum(rs.getDouble(EXPENSE_SUM));
                paymentDB.setRequestNo(rs.getInt(REQUEST_NO));
                paymentDB.setReportNo(rs.getInt(REPORT_NO));
                paymentDB.setAccountNo(rs.getString(ACCOUNT_NO));
                paymentDB.setPhysicalOrLegalPerson(rs.getShort(PHYSICAL_OR_LEGAL_PERSON));
                paymentDB.setNifCif(rs.getString(NIF_CIF));
                paymentDB.setBenefType(rs.getString(BENEF_TYPE));
                paymentDB.setVat(rs.getDouble(VAT));
                paymentDB.setStatus(rs.getString(STATUS));
                paymentDB.setMessage(rs.getString(MESSAGE));

                lsPayments.add(paymentDB);
            }
        } catch (SQLException e) {
            throw new SQLException(e);
        } catch (ClassNotFoundException e1) {
            throw new ClassNotFoundException("ClassNotFoundException for org.postgresql.Driver: ", e1);
        } finally {
            if (rs != null) {
                rs.close();
            }
        }
        return lsPayments;
    }

    /**
     * Update payment.
     *
     * @param status  the status
     * @param message the message
     * @param id      the id
     * @return the int
     * @throws SQLException           the SQL exception
     * @throws ClassNotFoundException the class not found exception
     */
    public int updatePayment(String status, String message, int id) throws SQLException, ClassNotFoundException {
        int registers = 0;

        try (Connection conn = getConecction();
                PreparedStatement psUpdate = conn.prepareStatement(UPDATE_STATUS_AND_MESSAGE_PAYMENTS);) {
            int paramIdx = 1;

            if (status != null) {
                psUpdate.setString(paramIdx, status);
                paramIdx++;
            }

            if (message != null) {
                psUpdate.setString(paramIdx, message);
                paramIdx++;
            }

            psUpdate.setInt(paramIdx, id);
            registers = psUpdate.executeUpdate();
        } catch (SQLException e) {
            throw new SQLException(e);
        } catch (ClassNotFoundException e1) {
            throw new ClassNotFoundException("ClassNotFoundException for org.postgresql.Driver: ", e1);
        }

        return registers;
    }

    /**
     * Update indemnity.
     *
     * @param status  the status
     * @param message the message
     * @param id      the id
     * @return the int
     * @throws SQLException           the SQL exception
     * @throws ClassNotFoundException the class not found exception
     */
    public int updateIndemnity(String status, String message, int id) throws SQLException, ClassNotFoundException {
        int registers = 0;

        try (Connection conn = getConecction();
                PreparedStatement psUpdate = conn.prepareStatement(UPDATE_STATUS_AND_MESSAGE_INDEMNITIES);) {
            int paramIdx = 1;

            if (status != null) {
                psUpdate.setString(paramIdx, status);
                paramIdx++;
            }

            if (message != null) {
                psUpdate.setString(paramIdx, message);
                paramIdx++;
            }

            psUpdate.setInt(paramIdx, id);
            registers = psUpdate.executeUpdate();
        } catch (SQLException e) {
            throw new SQLException(e);
        } catch (ClassNotFoundException e1) {
            throw new ClassNotFoundException("ClassNotFoundException for org.postgresql.Driver: ", e1);
        }

        return registers;
    }

    /**
     * Update paymens expense seq.
     *
     * @return the int
     * @throws SQLException           the SQL exception
     * @throws ClassNotFoundException the class not found exception
     */
    public int updatePaymensExpenseSeq() throws SQLException, ClassNotFoundException {
        int registers = 0;

        try (Connection conn = getConecction();
                PreparedStatement psUpdate = conn.prepareStatement(UPDATE_CLAIM_EXPENSE_SEQ_PAYMENTS);) {
            registers = psUpdate.executeUpdate();
        } catch (SQLException e) {
            throw new SQLException(e);
        } catch (ClassNotFoundException e1) {
            throw new ClassNotFoundException("ClassNotFoundException for org.postgresql.Driver: ", e1);
        }

        return registers;

    }

    /**
     * Select reserve by payments id.
     *
     * @param id the id
     * @return true, if successful
     * @throws SQLException           the SQL exception
     * @throws ClassNotFoundException the class not found exception
     */
    public boolean selectPaymnentByPaymentsId(String id) throws SQLException, ClassNotFoundException {
        boolean valret = false;
        ResultSet rs = null;
        try (Connection conn = getConecction();
                PreparedStatement psSelect = conn.prepareStatement(SELECT_PAYMENTS_BY_PAYMENT_ID)) {
            psSelect.setString(1, id);
            rs = psSelect.executeQuery();
            if (rs.next()) {
                valret = true;
            }

        } catch (SQLException e) {
            throw new SQLException(e);
        } catch (ClassNotFoundException e1) {
            throw new ClassNotFoundException("ClassNotFoundException for org.postgresql.Driver: ", e1);
        } finally {
            if (rs != null) {
                rs.close();
            }
        }

        return valret;
    }

    /**
     * Select payments where status accepted or canceled.
     *
     * @return the list
     * @throws SQLException           the SQL exception
     * @throws ClassNotFoundException the class not found exception
     */
    public List<PaymentDB> selectPaymentsWhereStatusAcceptedOrCanceled() throws SQLException, ClassNotFoundException {
        List<PaymentDB> payments = new ArrayList<>();
        try (Connection conn = getConecction();
                PreparedStatement psSelect = conn.prepareStatement(SELECT_PAYMENT_WHERE_STATUS_IS_ACCEPTED_OR_CANCELED);
                ResultSet rs = psSelect.executeQuery();) {
            PaymentDB paymentDB = null;
            while (rs.next()) {
                paymentDB = new PaymentDB();
                paymentDB.setId(rs.getInt(ID));
                paymentDB.setClaimId(rs.getString(CLAIM_ID));
                paymentDB.setDamageSeq(rs.getLong(DAMAGE_SEQ));
                paymentDB.setClaimExpenseSeq(rs.getInt((CLAIM_EXPENSE_SEQ)));
                paymentDB.setExpenseSum(rs.getDouble(EXPENSE_SUM));
                paymentDB.setRequestNo(rs.getInt(REQUEST_NO));
                paymentDB.setReportNo(rs.getInt(REPORT_NO));
                paymentDB.setAccountNo(rs.getString(ACCOUNT_NO));
                paymentDB.setPhysicalOrLegalPerson(rs.getShort(PHYSICAL_OR_LEGAL_PERSON));
                paymentDB.setNifCif(rs.getString(NIF_CIF));
                paymentDB.setBenefType(rs.getString(BENEF_TYPE));
                paymentDB.setVat(rs.getDouble(VAT));
                paymentDB.setStatus(rs.getString(STATUS));
                paymentDB.setMessage(rs.getString(MESSAGE));
                paymentDB.setCrmPaymentId(rs.getString(CRM_PAYMENT_ID));
                paymentDB.setCrmReserveId(rs.getString(CRM_RESERVE_ID));
                paymentDB.setDatetime(rs.getTimestamp(DATE_TIME).toLocalDateTime());

                payments.add(paymentDB);

            }

        } catch (SQLException e) {
            throw new SQLException(e);
        } catch (ClassNotFoundException e1) {
            throw new ClassNotFoundException("ClassNotFoundException for org.postgresql.Driver: ", e1);
        }

        return payments;

    }

    /**
     * Insert indemnity.
     *
     * @param paymentDB the payment DB
     * @return the int
     * @throws SQLException           the SQL exception
     * @throws ClassNotFoundException the class not found exception
     */
    public int insertIndemnity(IndemnityDB paymentDB) throws SQLException, ClassNotFoundException {
        int registers = 0;

        try (Connection conn = getConecction(); PreparedStatement psInsert = conn.prepareStatement(INSERT_INDEMNITY)) {
            psInsert.setString(1, paymentDB.getClaimId());
            psInsert.setLong(2, paymentDB.getDamageSeq());
            psInsert.setInt(3, paymentDB.getEvaluationNum());
            psInsert.setDouble(4, paymentDB.getIndemSum());
            psInsert.setString(5, paymentDB.getPaymentCase());
            psInsert.setInt(6, paymentDB.getRequestNo());
            psInsert.setString(7, paymentDB.getAccountNo());
            psInsert.setShort(8, paymentDB.getPhysicalOrLegalPerson());
            psInsert.setString(9, paymentDB.getNifCif());
            psInsert.setString(10, paymentDB.getBenefType());
            psInsert.setString(11, paymentDB.getCrmPaymentId());
            registers = psInsert.executeUpdate();
        } catch (SQLException e) {
            throw new SQLException(e);
        } catch (ClassNotFoundException e1) {
            throw new ClassNotFoundException("ClassNotFoundException for org.postgresql.Driver: ", e1);
        }

        return registers;
    }

    /**
     * Select indemnity by pago id.
     * 
     * This method checks the indemnity that wanted inserted have already been
     * inserted previously.
     *
     * @param id the id
     * @return true, if successful
     * @throws SQLException           the SQL exception
     * @throws ClassNotFoundException the class not found exception
     */
    public boolean getIndemnityByPagoId(String id) throws SQLException, ClassNotFoundException {
        boolean valret = false;
        ResultSet rs = null;
        try (Connection conn = getConecction();
                PreparedStatement psSelect = conn.prepareStatement(SELECT_INDEMNITY_BY_PAGO_ID)) {
            psSelect.setString(1, id);
            rs = psSelect.executeQuery();
            if (rs.next()) {
                valret = true;
            }

        } catch (SQLException e) {
            throw new SQLException(e);
        } catch (ClassNotFoundException e1) {
            throw new ClassNotFoundException("ClassNotFoundException for org.postgresql.Driver: ", e1);
        } finally {
            if (rs != null) {
                rs.close();
            }
        }

        return valret;
    }

    /**
     * Update indemnities evaluation num and report no.
     * 
     * This method updates the fields "EvaluationNum" with the evaluation identifier
     * of the claim evaluation returned by the National Nederlanded API, and
     * "reportNo" with the identifier of the database record.
     *
     * @return the int
     * @throws SQLException           the SQL exception
     * @throws ClassNotFoundException the class not found exception
     */
    public int updateIndemnitiesEvaluationNumAndReportNo(Integer repoortNo)
            throws SQLException, ClassNotFoundException {
        int registers = 0;

        try (Connection conn = getConecction();
                PreparedStatement psUpdate = conn.prepareStatement(UPDATE_EVALUATION_NUM_REPORT_NO_INDEMNITY);) {
            psUpdate.setInt(1, repoortNo);
            registers = psUpdate.executeUpdate();
        } catch (SQLException e) {
            throw new SQLException(e);
        } catch (ClassNotFoundException e1) {
            throw new ClassNotFoundException("ClassNotFoundException for org.postgresql.Driver: ", e1);
        }

        return registers;

    }

    /**
     * Gets the indemnities to send.
     *
     * @return the indemnities to send
     * @throws SQLException           the SQL exception
     * @throws ClassNotFoundException the class not found exception
     */
    public List<IndemnityDB> getIndemnitiesToSend() throws SQLException, ClassNotFoundException {
        List<IndemnityDB> lsIndemnities = null;
        try (Connection conn = getConecction();
                PreparedStatement psSelect = conn
                        .prepareStatement(SELECT_INDEMNITY_BANK_ACCOUNT_NOT_NULL_AND_EVALUATIONUM_NOT_NULL);
                ResultSet rs = psSelect.executeQuery();) {

            lsIndemnities = new ArrayList<>();

            while (rs.next()) {
                IndemnityDB indemnityDB = new IndemnityDB();
                indemnityDB.setId(rs.getInt(ID));
                indemnityDB.setDamageSeq(rs.getLong(DAMAGE_SEQ));
                indemnityDB.setEvaluationNum(rs.getInt(EVALUATION_NUM));
                indemnityDB.setIndemSum(rs.getDouble(INDEM_SUM));
                indemnityDB.setPaymentCase(rs.getString(PAYMENT_CASE));
                indemnityDB.setRequestNo(rs.getInt(REQUEST_NO));
                indemnityDB.setReportNo(rs.getInt(REPORT_NO));
                indemnityDB.setAccountNo(rs.getString(ACCOUNT_NO));
                indemnityDB.setPhysicalOrLegalPerson(rs.getShort(PHYSICAL_OR_LEGAL_PERSON));
                indemnityDB.setNifCif(rs.getString(NIF_CIF));
                indemnityDB.setBenefType(rs.getString(BENEF_TYPE));

                lsIndemnities.add(indemnityDB);
            }
        } catch (SQLException e) {
            throw new SQLException(e);
        } catch (ClassNotFoundException e1) {
            throw new ClassNotFoundException("ClassNotFoundException for org.postgresql.Driver: ", e1);
        }
        return lsIndemnities;
    }

    /**
     * Updatestatuas and message indemnity by id.
     * 
     * This method updates the "status" and "message" fields of the indemnity table
     * with the values (if not null) returned by the National Nederlanded API.
     *
     * @param status  the status
     * @param message the message
     * @param id      the id
     * @return the int
     * @throws SQLException           the SQL exception
     * @throws ClassNotFoundException the class not found exception
     */
    public int updatestatuasAndMessageIndemnityById(String status, String message, int id)
            throws SQLException, ClassNotFoundException {
        int registers = 0;

        try (Connection conn = getConecction();
                PreparedStatement psUpdate = conn.prepareStatement(UPDATE_STATUS_AND_MESSAGE_INDEMNITY);) {
            int paramIdx = 1;

            if (status != null) {
                psUpdate.setString(paramIdx++, status);
            }

            if (message != null) {
                psUpdate.setString(paramIdx++, message);
            }

            psUpdate.setInt(paramIdx, id);
            registers = psUpdate.executeUpdate();
        } catch (SQLException e) {
            throw new SQLException(e);
        } catch (ClassNotFoundException e1) {
            throw new ClassNotFoundException("ClassNotFoundException for org.postgresql.Driver: ", e1);
        }

        return registers;
    }

    /**
     * Gets the indemnity to cancel.
     *
     * @return the indemnity to cancel
     * @throws SQLException           the SQL exception
     * @throws ClassNotFoundException the class not found exception
     */
    public List<IndemnityDB> getIndemnityToCancel() throws SQLException, ClassNotFoundException {
        List<IndemnityDB> lsIndemnities = new ArrayList<>();

        try (Connection conn = getConecction();
                PreparedStatement psSelect = conn.prepareStatement(SELECT_FAILURE_INDEMNITY);
                ResultSet rs = psSelect.executeQuery();) {

            while (rs.next()) {
                IndemnityDB indemnityDB = new IndemnityDB();
                indemnityDB.setId(rs.getInt(ID));
                indemnityDB.setClaimId(rs.getString(CLAIM_ID));
                indemnityDB.setDamageSeq(rs.getLong(DAMAGE_SEQ));
                indemnityDB.setEvaluationNum(rs.getInt(EVALUATION_NUM));
                indemnityDB.setIndemSum(rs.getDouble(INDEM_SUM));
                indemnityDB.setPaymentCase(rs.getString(PAYMENT_CASE));
                indemnityDB.setRequestNo(rs.getInt(REQUEST_NO));
                indemnityDB.setReportNo(rs.getInt(REPORT_NO));
                indemnityDB.setAccountNo(rs.getString(ACCOUNT_NO));
                indemnityDB.setPhysicalOrLegalPerson(rs.getShort(PHYSICAL_OR_LEGAL_PERSON));
                indemnityDB.setNifCif(rs.getString(NIF_CIF));
                indemnityDB.setBenefType(rs.getString(BENEF_TYPE));
                indemnityDB.setStatus(rs.getString(STATUS));
                indemnityDB.setMessage(rs.getString(MESSAGE));
                indemnityDB.setCrmPaymentId(rs.getString(CRM_PAYMENT_ID));
                indemnityDB.setDatetime(rs.getTimestamp(DATE_TIME).toLocalDateTime());

                lsIndemnities.add(indemnityDB);
            }
        } catch (SQLException e) {
            throw new SQLException(e);
        } catch (ClassNotFoundException e1) {
            throw new ClassNotFoundException("ClassNotFoundException for org.postgresql.Driver: ", e1);
        }

        return lsIndemnities;
    }

    /**
     * Gets the indemnities where status accepted or canceled.
     *
     * @return the indemnities where status accepted or canceled
     * @throws SQLException           the SQL exception
     * @throws ClassNotFoundException the class not found exception
     */
    public List<IndemnityDB> getIndemnitiesWhereStatusAcceptedOrCanceled() throws SQLException, ClassNotFoundException {
        List<IndemnityDB> indemnities = new ArrayList<>();
        try (Connection conn = getConecction();
                PreparedStatement psSelect = conn
                        .prepareStatement(SELECT_INDEMNITY_WHERE_STATUS_IS_ACCEPTED_OR_CANCELED);
                ResultSet rs = psSelect.executeQuery();) {
            while (rs.next()) {
                IndemnityDB indemnityDB = new IndemnityDB();
                indemnityDB.setId(rs.getInt(ID));
                indemnityDB.setClaimId(rs.getString(CLAIM_ID));
                indemnityDB.setDamageSeq(rs.getLong(DAMAGE_SEQ));
                indemnityDB.setEvaluationNum(rs.getInt(EVALUATION_NUM));
                indemnityDB.setIndemSum(rs.getDouble(INDEM_SUM));
                indemnityDB.setPaymentCase(rs.getString(PAYMENT_CASE));
                indemnityDB.setRequestNo(rs.getInt(REQUEST_NO));
                indemnityDB.setReportNo(rs.getInt(REPORT_NO));
                indemnityDB.setAccountNo(rs.getString(ACCOUNT_NO));
                indemnityDB.setPhysicalOrLegalPerson(rs.getShort(PHYSICAL_OR_LEGAL_PERSON));
                indemnityDB.setNifCif(rs.getString(NIF_CIF));
                indemnityDB.setBenefType(rs.getString(BENEF_TYPE));
                indemnityDB.setStatus(rs.getString(STATUS));
                indemnityDB.setMessage(rs.getString(MESSAGE));
                indemnityDB.setCrmPaymentId(rs.getString(CRM_PAYMENT_ID));
                indemnityDB.setDatetime(rs.getTimestamp(DATE_TIME).toLocalDateTime());

                indemnities.add(indemnityDB);

            }

        } catch (SQLException e) {
            throw new SQLException(e);
        } catch (ClassNotFoundException e1) {
            throw new ClassNotFoundException("ClassNotFoundException for org.postgresql.Driver: ", e1);
        }

        return indemnities;

    }

    public List<Integer> getReportNoFromIndemnityWhereEvaluationNumNull() throws SQLException, ClassNotFoundException {
        List<Integer> result = null;
        try (Connection conn = getConecction();
                PreparedStatement psSelect = conn
                        .prepareStatement(SELECT_INDEMNITY_REPORT_NO_WHERE_EVALUATION_NUM_NULL);
                ResultSet rs = psSelect.executeQuery();) {
            result = new ArrayList<>();
            while (rs.next()) {
                result.add(rs.getInt(REPORT_NO));

            }

        } catch (SQLException e) {
            throw new SQLException(e);
        } catch (ClassNotFoundException e1) {
            throw new ClassNotFoundException("ClassNotFoundException for org.postgresql.Driver: ", e1);
        }

        return result;

    }

    /**
     * Count registers API_FORWARDING.
     *
     * @return the int
     * @throws SQLException           the SQL exception
     * @throws ClassNotFoundException the class not found exception
     */
    public int countRegistersForwarding() throws SQLException, ClassNotFoundException {
        int numRegistes = 0;
        ResultSet rs = null;
        try (Connection conn = getConecction();
                PreparedStatement psSelect = conn.prepareStatement(SELECT_NN_API_FORWARDING_COUNT)) {
            rs = psSelect.executeQuery();
            rs.next();
            numRegistes = rs.getInt(1);
        } catch (SQLException e) {
            throw new SQLException(e);
        } catch (ClassNotFoundException e1) {
            throw new ClassNotFoundException("ClassNotFoundException for org.postgresql.Driver: ", e1);
        }

        return numRegistes;
    }
}
