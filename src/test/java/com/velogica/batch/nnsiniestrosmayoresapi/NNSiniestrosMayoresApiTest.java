//package com.velogica.batch.nnsiniestrosmayoresapi;
//
//import static org.junit.jupiter.api.Assertions.assertTrue;
//import static org.mockito.Mockito.mockConstruction;
//import static org.mockito.Mockito.when;
//
//import java.io.IOException;
//import java.time.LocalDateTime;
//import java.time.format.DateTimeFormatter;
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
//import org.mockito.MockedConstruction;
//import org.mockito.junit.jupiter.MockitoExtension;
//
//import com.velogica.batch.nnsiniestrosmayoresapi.businesslogic.NNService;
//import com.velogica.batch.nnsiniestrosmayoresapi.exceptions.DateUtilsException;
//
//@ExtendWith(MockitoExtension.class)
//@DisplayNameGeneration(DisplayNameGenerator.ReplaceUnderscores.class)
//@Execution(ExecutionMode.CONCURRENT)
//@TestMethodOrder(MethodOrderer.MethodName.class)
//class NNSiniestrosMayoresApiTest {
//
//    /*
//     * Note: The main flow can�t test because is a infinite loop
//     */
//    @Nested
//    class ErrorTests {
//        @InjectMocks
//        NNSiniestrosMayoresApi nnSiniestrosMayoresApi;
//
//        @Test
//        void When_loadYestardaySinesterDossiers_return_IOException_NNSiniestrosMayoresApi_Call_nnSinisetrosMayoresApiProccess_Then_Return_true()
//                throws DateUtilsException {
//
//            // given
//
//            // when
//            try (MockedConstruction<NNService> mocked = mockConstruction(NNService.class, (mock, context) -> {
//                LocalDateTime startDate = LocalDateTime.parse("2022-10-04 00:00:00",
//                        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
//                LocalDateTime endDate = LocalDateTime.parse("2022-10-05 00:00:00",
//                        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
//                when(mock.loadSinesterDossiers(startDate, endDate)).thenThrow(new IOException());
//            })) {
//                // then
//                assertTrue(nnSiniestrosMayoresApi.nnSinisetrosMayoresApiProccess());
//
//            }
//        }
//
//    }
//}
