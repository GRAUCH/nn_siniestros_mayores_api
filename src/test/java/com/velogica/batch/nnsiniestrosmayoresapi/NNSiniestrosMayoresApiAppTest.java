//package com.velogica.batch.nnsiniestrosmayoresapi;
//
//import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
//import static org.mockito.Mockito.mockConstruction;
//import static org.mockito.Mockito.when;
//
//import java.io.IOException;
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
//import org.mockito.MockedConstruction;
//import org.mockito.junit.jupiter.MockitoExtension;
//
//@ExtendWith(MockitoExtension.class)
//@DisplayNameGeneration(DisplayNameGenerator.ReplaceUnderscores.class)
//@Execution(ExecutionMode.CONCURRENT)
//@TestMethodOrder(MethodOrderer.MethodName.class)
//class NNSiniestrosMayoresApiAppTest {
//
//	@Nested
//	class mainTests {
//		@Test
//		void When_error_false_NNSiniestrosMayoresApiApp_Call_main_Then_Return_void() throws IOException {
//
//			// given
//
//			// when
//			try (MockedConstruction<NNSiniestrosMayoresApi> mocked = mockConstruction(NNSiniestrosMayoresApi.class,
//					(mock, context) -> {
//						when(mock.nnSinisetrosMayoresApiProccess()).thenReturn(false);
//					})) {
//				// then
//				assertDoesNotThrow(() -> NNSiniestrosMayoresApiApp.main(null));
//
//			}
//		}
//
//		@Test
//		void When_error_true_NNSiniestrosMayoresApiApp_Call_main_Then_Return_void() throws IOException {
//
//			// given
//
//			// when
//			try (MockedConstruction<NNSiniestrosMayoresApi> mocked = mockConstruction(NNSiniestrosMayoresApi.class,
//					(mock, context) -> {
//						when(mock.nnSinisetrosMayoresApiProccess()).thenReturn(true);
//					})) {
//				 then
//				assertDoesNotThrow(() -> NNSiniestrosMayoresApiApp.main(null);
//
//			}
//		}
//	}
//
//}
