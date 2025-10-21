package com.velogica.batch.nnsiniestrosmayoresapi.businesslogic;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.mockConstruction;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.DisplayNameGeneration;
import org.junit.jupiter.api.DisplayNameGenerator;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.ExecutionMode;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedConstruction;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import com.scortelemed.servicios.Expediente;
import com.velogica.batch.nnsiniestrosmayoresapi.config.SingletonProperties;
import com.velogica.batch.nnsiniestrosmayoresapi.models.ApiResponseModel;
import com.velogica.batch.nnsiniestrosmayoresapi.models.DossierDB;
import com.velogica.batch.nnsiniestrosmayoresapi.testutils.TestUtils;
import com.velogica.batch.nnsiniestrosmayoresapi.thirdpartyservices.NNSeniorClaimsApi;
import com.velogica.batch.nnsiniestrosmayoresapi.utils.DataBaseUtils;
import com.velogica.batch.nnsiniestrosmayoresapi.utils.FileUtils;
import com.velogica.batch.nnsiniestrosmayoresapi.utils.GSONConverted;
import com.velogica.client.nn_senior.model.ThirdPartiesPolicyItemResponse;
import com.velogica.client.nn_senior_claims.model.ContractRejectClaimRequest;

@ExtendWith(MockitoExtension.class)
@DisplayNameGeneration(DisplayNameGenerator.ReplaceUnderscores.class)
@Execution(ExecutionMode.CONCURRENT)
@TestMethodOrder(MethodOrderer.MethodName.class)
public class ClaimProcessTest {
    @Nested
    class mainTests {
        @InjectMocks
        ClaimProcess claimProcess;
        @Mock
        SingletonProperties spMock;
        @Mock
        DataBaseUtils dBUtilsMock;
        @Mock
        NNSendEmails nnSendEmailsMock;
        @Mock
        DossierDB dossierDBMock;
        @Mock
        ThirdPartiesPolicyItemResponse nnApiData;
        @Mock
        DataBaseUtils dbUtils;

        // @Test
        // void
        // When_success_ClaimProcess_call_notificationClaimAction_then_return_boolean()
        // throws ClassNotFoundException, SQLException {
        // // give
        // // candidateMock.setNumeroDocumento("dni");

        // // Siniestro damage = new Siniestro();
        // // damage.setDescripcion("description");
        // // damage.setCodigoCIE("CIECode");
        // // damage.setFechaOcurrencia("occurrenceDate");;

        // // List<Siniestro> lsDamages = new ArrayList<>();
        // // lsDamages.add(damage);

        // // dossierCRMMock.setCandidato(candidateMock);
        // // dossierCRMMock.setNumPoliza("policyNumber");;

        // // dossierDBMock.setDossier(dossierCRMMock);

        // String strDossier = TestUtils
        // .readFile("./src/test/resources/claim-process-tests/dossier_rejection_test.json",
        // null);

        // Expediente dossier = GSONConverted.fromJson(strDossier, Expediente.class,
        // false, "yyyy/MM/dd");
        // dossierDBMock.setDossier(dossier);

        // ClientData clientData = new ClientData();
        // clientData.setIdentificationNumber("92477675B");

        // ParticipantsData participant = new ParticipantsData();
        // participant.setPersonalData(clientData);
        // participant.setManId("163721");

        // List<ParticipantsData> lsParticipants = new ArrayList<>();
        // lsParticipants.add(participant);

        // RegisterClaimResponse registerClaimResponse = new RegisterClaimResponse();
        // registerClaimResponse.setClaimId(Long.valueOf(8649465));
        // registerClaimResponse.setPolicyNo("100000140930");

        // registerClaimResponse.setRequestNo(1);

        // // when
        // when(nnApiData.getParticipants()).thenReturn(lsParticipants);
        // when(dossierDBMock.getDossier()).thenReturn(dossier);
        // when(dbUtils.updateDossier(anyInt(), anyLong(), anyLong(), any(), anyInt(),
        // anyBoolean(), anyDouble(),
        // any())).thenReturn(1);
        // doNothing().when(nnSendEmailsMock).enviarMail(anyString(), anyString());
        // //
        // when(dossierDBMock.getDossier().getCandidato().getNumeroDocumento()).thenReturn("dni");
        // //
        // when(participantMock.getPersonalData().getIdentificationNumber()).thenReturn("dni");

        // try (

        // MockedStatic<NNSiniestrosMayoresApiConstants> mockConstants = mockStatic(
        // NNSiniestrosMayoresApiConstants.class);

        // MockedConstruction<ContractRegisterClaimRequest>
        // mockContractRegisterClaimRequest = mockConstruction(
        // ContractRegisterClaimRequest.class,
        // (mock, context) -> {
        // when(mock.toJson()).thenReturn("");
        // });

        // MockedConstruction<DossierActions> mockDossierActions =
        // mockConstruction(DossierActions.class,
        // (mock, context) -> {
        // doNothing().when(mock).saveRequest(anyString(), anyString(), anyString(),
        // anyString());
        // doNothing().when(mock).saveResponse(anyString(), anyString(), anyString());
        // });

        // MockedConstruction<NNSeniorClaimsApi> mockNNSeniorClaimsApi =
        // mockConstruction(
        // NNSeniorClaimsApi.class,
        // (mock, context) -> {
        // ApiResponseModel<RegisterClaimResponse> apiResponseModelMock = new
        // ApiResponseModel<>();
        // apiResponseModelMock.setHeaders("Accept: */*");
        // apiResponseModelMock.setStatusCode(200);
        // apiResponseModelMock.setBody(registerClaimResponse);

        // when(mock.newClaim(any(), any())).thenReturn(apiResponseModelMock);
        // });

        // MockedConstruction<FrontalApi> mockNNFrontalApi =
        // mockConstruction(FrontalApi.class,
        // (mock, context) -> {
        // mock.updateSinisterDossier(anyInt(), any(), any());
        // })

        // ) {
        // // when
        // mockConstants.when(() -> NNSiniestrosMayoresApiConstants.POLICIES_ENDPOINT)
        // .thenReturn("/policies");
        // mockConstants.when(() ->
        // NNSiniestrosMayoresApiConstants.getBAR()).thenReturn("/");
        // mockConstants.when(() -> NNSiniestrosMayoresApiConstants.CLAIMS_ENDPOINT)
        // .thenReturn("/claims");
        // //
        // mockConstants.when(NNSiniestrosMayoresApiConstants.POLICIES_ENDPOINT).thenReturn("/policies");
        // // mockConstants.when(NNSiniestrosMayoresApiConstants.BAR).thenReturn("/");
        // //
        // mockConstants.when(NNSiniestrosMayoresApiConstants.CLAIMS_ENDPOINT).thenReturn("/claims");

        // // then
        // Assertions.assertTrue(claimProcess.notificationClaimAction());
        // }

        // }

        @Test
        void When_success_ClaimProcess_call_processDossiersToRejection_then_return_void()
                throws ClassNotFoundException, SQLException {
            // give
            String mockRejectionCauseStr = TestUtils
                    .readFile("./src/test/resources/claim-process-tests/RejectionCauseTest.json", null);

            String strDossier = TestUtils
                    .readFile("./src/test/resources/claim-process-tests/dossier_rejection_test.json", null);

            Expediente dossier = GSONConverted.fromJson(strDossier, Expediente.class, false, "yyyy/MM/dd");

            DossierDB dossierDBMock = new DossierDB();
            dossierDBMock.setClaimId("20700219219");
            dossierDBMock.setDossier(dossier);

            List<DossierDB> lsDossiersDbMock = new ArrayList<>();
            lsDossiersDbMock.add(dossierDBMock);

            // when
            // when(spMock.getProperty(any())).thenReturn("Property");
            // when(dBUtilsMock.getDossierRejectedToSend()).thenReturn(lsDossiersDbMock);
            // when(dBUtilsMock.updateDossier(any(), any(), any(), any(), any(), any(),
            // any(), any())).thenReturn(1);
            // (doNothing().when(nnSendEmailsMock).enviarMail(anyString(), anyString());
            // doNothing().when(nnSendEmailsMock).enviarMail(anyString(), anyString());
            // when(nnSendEmailsMock.formatMensaje(anyString(), anyString(),
            // anyString())).thenReturn("");

            try (
                    MockedStatic<FileUtils> mockProperties = mockStatic(FileUtils.class);

                    MockedConstruction<DossierActions> mockDossierActions = mockConstruction(DossierActions.class,
                            (mock, context) -> {
                                doNothing().when(mock).saveRequest(anyString(), anyString(), anyString(), anyString());
                                doNothing().when(mock).saveResponse(anyString(), anyString(), anyString());
                            });

                    MockedConstruction<NNSeniorClaimsApi> mockNNSeniorClaimsApi = mockConstruction(
                            NNSeniorClaimsApi.class,
                            (mock, context) -> {
                                ApiResponseModel<String> apiResponseModelMock = new ApiResponseModel<String>();
                                apiResponseModelMock.setHeaders("Accept: */*");
                                apiResponseModelMock.setStatusCode(200);

                                when(mock.rejectClaim(any(), any(), any(), any())).thenReturn(apiResponseModelMock);
                            });

                    MockedConstruction<ContractRejectClaimRequest> mockContractRejectClaimRequest = mockConstruction(
                            ContractRejectClaimRequest.class,
                            (mock, context) -> when(mock.toJson()).thenReturn(""));) {
                // when
                mockProperties.when(() -> FileUtils.readFile(any(), any())).thenReturn(mockRejectionCauseStr);

                // then
                claimProcess.processDossiersToRejection();
            }
        }

    }

    // @Nested
    // class errorTests {
    // }

}
