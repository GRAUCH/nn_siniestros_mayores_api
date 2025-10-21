//package com.velogica.batch.nnsiniestrosmayoresapi.businesslogic;
//
//import static org.junit.jupiter.api.Assertions.assertEquals;
//import static org.mockito.ArgumentMatchers.any;
//import static org.mockito.ArgumentMatchers.anyString;
//import static org.mockito.Mockito.mockConstruction;
//import static org.mockito.Mockito.when;
//
//import java.io.IOException;
//import java.sql.SQLException;
//import java.time.LocalDateTime;
//import java.time.format.DateTimeFormatter;
//import java.util.HashMap;
//import java.util.Map;
//
//import javax.xml.rpc.ServiceException;
//
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.DisplayNameGeneration;
//import org.junit.jupiter.api.DisplayNameGenerator;
//import org.junit.jupiter.api.MethodOrderer;
//import org.junit.jupiter.api.Nested;
//import org.junit.jupiter.api.Test;
//import org.junit.jupiter.api.TestMethodOrder;
//import org.junit.jupiter.api.extension.ExtendWith;
//import org.junit.jupiter.api.parallel.Execution;
//import org.junit.jupiter.api.parallel.ExecutionMode;
//import org.mockito.InjectMocks;
//import org.mockito.Mock;
//import org.mockito.MockedConstruction;
//import org.mockito.junit.jupiter.MockitoExtension;
//
//import com.scortelemed.servicios.Expediente;
//import com.scortelemed.servicios.RespuestaCRMInforme;
//import com.scortelemed.servicios.TipoEstadoExpediente;
//import com.velogica.batch.nnsiniestrosmayoresapi.exceptions.DateUtilsException;
//import com.velogica.batch.nnsiniestrosmayoresapi.thirdpartyservices.FrontalApi;
//import com.velogica.batch.nnsiniestrosmayoresapi.utils.DataBaseUtils;
//
//@ExtendWith(MockitoExtension.class)
//@DisplayNameGeneration(DisplayNameGenerator.ReplaceUnderscores.class)
//@Execution(ExecutionMode.CONCURRENT)
//@TestMethodOrder(MethodOrderer.MethodName.class)
//public class NNServiceTest {
//	@Nested
//	class mainTests {
//
//		@InjectMocks
//		NNService nnService;
//
//		@Mock
//		DataBaseUtils dbUtilsMock;
//
//		Expediente[] mArrDossiers;
//
//		@BeforeEach
//		public void initMocks() {
//			Expediente dossier1 = new Expediente();
//			Expediente dossier2 = new Expediente();
//			Expediente dossier3 = new Expediente();
//
//			dossier1.setCodigoST("1111");
//			dossier1.setCodigoProductoCIA("424");
//			dossier1.setCodigoEstado(TipoEstadoExpediente.ACEPTADO);
//
//			dossier2.setCodigoST("2222");
//			dossier2.setCodigoProductoCIA("424");
//			dossier2.setCodigoEstado(TipoEstadoExpediente.ACEPTADO);
//
//			dossier3.setCodigoST("3333");
//			dossier3.setCodigoProductoCIA("424");
//			dossier3.setCodigoEstado(TipoEstadoExpediente.ACEPTADO);
//
//			mArrDossiers = new Expediente[] { dossier1, dossier2, dossier3 };
//
//		}
//
//		@Test
//		void When_load_yestarday_sinester_dossiers_NNService_Call_loadYestardaySinesterDossiers_Then_Return_Map()
//				throws IOException, DateUtilsException, ServiceException, SQLException {
//			// given
//			Map<String, Expediente> expectedMap = new HashMap<>();
//			for (Expediente expediente : mArrDossiers) {
//				expectedMap.put(expediente.getCodigoST(), expediente);
//			}
//
//			RespuestaCRMInforme mCrmResponse = new RespuestaCRMInforme();
//			mCrmResponse.setListaExpedientes(mArrDossiers);
//
//			// when
//			try (MockedConstruction<FrontalApi> mocked = mockConstruction(FrontalApi.class, (mock, context) -> {
//				when(mock.getSinisterDossiersByRangeDates(anyString(), any(), any())).thenReturn(mCrmResponse);
//			})) {
//				LocalDateTime startDate = LocalDateTime.parse("2022-10-04 00:00:00",
//						DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
//				LocalDateTime endDate = LocalDateTime.parse("2022-10-05 00:00:00",
//						DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
//
//				// then
//				assertEquals(expectedMap, nnService.loadSinesterDossiers(startDate, endDate),
//						"The Maps of dossiers are equals");
//
//			}
//		}
//
//	}
//
//}
