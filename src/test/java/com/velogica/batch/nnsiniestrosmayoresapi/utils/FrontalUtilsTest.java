//package com.velogica.batch.nnsiniestrosmayoresapi.utils;
//
//import static org.junit.jupiter.api.Assertions.assertNotNull;
//
//import java.io.IOException;
//import java.time.LocalDateTime;
//
//import javax.xml.rpc.ServiceException;
//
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
//import org.mockito.junit.jupiter.MockitoExtension;
//
//import com.scortelemed.servicios.Expediente;
//import com.scortelemed.servicios.Frontal;
//import com.scortelemed.servicios.RespuestaCRMInforme;
//import com.scortelemed.servicios.TipoEstadoExpediente;
//import com.velogica.batch.nnsiniestrosmayoresapi.exceptions.DateUtilsException;
//import com.velogica.batch.nnsiniestrosmayoresapi.thirdpartyservices.FrontalApi;
//
//@ExtendWith(MockitoExtension.class)
//@DisplayNameGeneration(DisplayNameGenerator.ReplaceUnderscores.class)
//@Execution(ExecutionMode.CONCURRENT)
//@TestMethodOrder(MethodOrderer.MethodName.class)
//class FrontalUtilsTest {
//
//	@Nested
//	class mainTests {
//		@InjectMocks
//		FrontalApi frontalUtils;
//
//		@Mock
//		Frontal mFrontal;
//
//		@Test
//		void When_constructor_FrontalUtils_Call_constructor_Then_Return_FrontalUtils()
//				throws DateUtilsException, IOException, ServiceException {
//
//			// given
//			// when
//			// then
//			assertNotNull(new FrontalApi("pass", "domain", "ou", "userName"));
//		}
//
//		@Test
//		void When_get_sinister_dossiers_by_range_dates_FrontalUtils_Call_getSinisterDossiersByRangeDates_Then_Return_FrontalUtils()
//				throws DateUtilsException, IOException, ServiceException {
//
//			// given
//			Expediente dossier1 = new Expediente();
//			Expediente dossier2 = new Expediente();
//			Expediente dossier3 = new Expediente();
//
//			dossier1.setCodigoST("1111");
//			dossier1.setCodigoEstado(TipoEstadoExpediente.ACEPTADO);
//
//			dossier2.setCodigoST("2222");
//			dossier2.setCodigoEstado(TipoEstadoExpediente.ACEPTADO);
//
//			dossier3.setCodigoST("3333");
//			dossier3.setCodigoEstado(TipoEstadoExpediente.ACEPTADO);
//
//			Expediente[] mArrDossiers = new Expediente[] { dossier1, dossier2, dossier3 };
//
//			RespuestaCRMInforme mCrmResponse = new RespuestaCRMInforme();
//			mCrmResponse.setListaExpedientes(mArrDossiers);
//
//			RespuestaCRMInforme expectedCrmResponse = new RespuestaCRMInforme();
//			expectedCrmResponse.setListaExpedientes(mArrDossiers);
//
//			// when
////			when(mFrontal.informeExpedientesSiniestros(any(), any(), any(), any(), any(), any()))
////					.thenReturn(mCrmResponse);
//			// then
//			assertNotNull(
//					frontalUtils.getSinisterDossiersByRangeDates("cia", LocalDateTime.now(), LocalDateTime.now()));
////			assertEquals(expectedCrmResponse.getListaExpedientes(),
////					frontalUtils.getSinisterDossiersByRangeDates("cia", LocalDateTime.now(), LocalDateTime.now())
////							.getListaExpedientes(),
////					"The crm responses are equals");
//		}
//
//	}
//
////	@Nested
////	class ErrorTests {
////		@InjectMocks
////		DateUtils dateUtils = new DateUtils();
////
////		@Test
////		void When_split_range_of_dates_in_interval_of_1_seconds_throws_DateUtilsException_DateUtils_Call_spliteRangeDateIntervals_Then_Return_DateUtilsException()
////				throws DateUtilsException {
////
////			// given
////			String startDateInString = "2022-08-16T00:00:00Z";
////			Instant startDatenstant = Instant.parse(startDateInString);
////			LocalDateTime startDate = LocalDateTime.ofInstant(startDatenstant, ZoneId.of(ZoneOffset.UTC.getId()));
////
////			String endDateInString = "2022-08-16T00:00:05Z";
////			Instant endDatenstant = Instant.parse(endDateInString);
////			LocalDateTime endDate = LocalDateTime.ofInstant(endDatenstant, ZoneId.of(ZoneOffset.UTC.getId()));
////
////			List<LocalDateTime> expectedList = new ArrayList<>();
////			for (int i = 0; i <= 5; i++) {
////				String DateInString = "2022-08-16T00:00:0" + String.valueOf(i) + "Z";
////				Instant Datenstant = Instant.parse(DateInString);
////				LocalDateTime date = LocalDateTime.ofInstant(Datenstant, ZoneId.of(ZoneOffset.UTC.getId()));
////				expectedList.add(date);
////
////			}
////			// when
////			// then
////			assertThrows(DateUtilsException.class,
////					() -> dateUtils.spliteRangeDateIntervals("s", 1, startDate, endDate));
////		}
////	}
//
//}
