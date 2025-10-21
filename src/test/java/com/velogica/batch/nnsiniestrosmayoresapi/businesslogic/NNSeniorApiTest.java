//package com.velogica.batch.nnsiniestrosmayoresapi.businesslogic;
//
//import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
//import static org.junit.jupiter.api.Assertions.assertEquals;
//import static org.junit.jupiter.api.Assertions.assertThrows;
//import static org.mockito.ArgumentMatchers.anyString;
//import static org.mockito.Mockito.mockConstruction;
//import static org.mockito.Mockito.mockStatic;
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
//import org.mockito.InjectMocks;
//import org.mockito.MockedConstruction;
//import org.mockito.MockedConstruction.Context;
//import org.mockito.MockedStatic;
//import org.mockito.junit.jupiter.MockitoExtension;
//
//import com.velogica.batch.nnsiniestrosmayoresapi.config.SingletonProperties;
//import com.velogica.batch.nnsiniestrosmayoresapi.thirdpartyservices.NNAuthorizationTokenApi;
//import com.velogica.batch.nnsiniestrosmayoresapi.thirdpartyservices.NNSeniorApi;
//import com.velogica.batch.nnsiniestrosmayoresapi.utils.GSONConverted;
//import com.velogica.client.nn_senior.ApiException;
//import com.velogica.client.nn_senior.ApiResponse;
//import com.velogica.client.nn_senior.api.CustomersApi;
//import com.velogica.client.nn_senior.api.PoliciesApi;
//import com.velogica.client.nn_senior.model.ThirdPartiesPoliciesListResponse;
//import com.velogica.client.nn_senior.model.ThirdPartiesPolicyItemResponse;
//
//@ExtendWith(MockitoExtension.class)
//@DisplayNameGeneration(DisplayNameGenerator.ReplaceUnderscores.class)
//@Execution(ExecutionMode.CONCURRENT)
//@TestMethodOrder(MethodOrderer.MethodName.class)
//public class NNSeniorApiTest {
//
//    @Nested
//    class mainTests {
//        @InjectMocks
//        NNSeniorApi nnSeniorApi;
//
//        @Test
//        void When_NNSeniorApi_Call_Constructor_Then_Return_NNSeniorApi() throws IOException {
//            // Given
//
//            // When
//
//            // then
//            assertDoesNotThrow(() -> new NNSeniorApi());
//
//        }
//
//        @Test
//        void When_NSeniorApi_Call_getPolicybyPolicyNo_Then_Return_ThirdPartiesPolicyItemResponse()
//                throws IOException, ApiException {
//            // Given
//            String policyNo = "11111";
//
//            String responbodyJson = "{\"client\":{\"identificationNumber\":\"01100110A\",\"name\":\"MANUEL\",\"surname1\":\"GARCIA\",\"surname2\":\"SANCHEZ\",\"address\":{\"streetType\":\"PLAZA\",\"name\":\"Mayor\",\"number\":\"43\",\"others\":\"Primero D\",\"postCode\":\"28044\",\"city\":\"Madrid\",\"region\":\"Madrid\",\"countryCode\":\"ES\",\"type\":\"C\"},\"contacts\":{\"email\":\"email@email.es\",\"mobile\":\"666666666\"}},\"participants\":[{\"participantRole\":\"PHOLDER\",\"personalDates\":{\"identificationNumber\":\"01100110A\",\"name\":\"MANUEL\",\"surname1\":\"GARCIA\",\"surname2\":\"SANCHEZ\",\"address\":{\"streetType\":\"PLAZA\",\"name\":\"Mayor\",\"number\":\"43\",\"others\":\"Primero D\",\"postCode\":\"28044\",\"city\":\"Madrid\",\"region\":\"Madrid\",\"countryCode\":\"ES\",\"type\":\"C\"},\"contacts\":{\"email\":\"email@email.es\",\"mobile\":\"666666666\"}}}],\"conditions\":{\"agentId\":\"61000\",\"productCode\":\"3002\",\"productName\":\"Seguro de Senior\",\"issueDate\":\"2022-06-10\",\"conclusionDate\":\"2022-06-10\",\"effectiveDate\":\"2022-06-12\",\"duration\":1,\"durationUnits\":\"y\",\"expireDate\":\"2023-06-11\",\"renewal\":\"1\",\"policy\":{\"id\":\"100000000000\",\"state\":\"-2\",\"stateName\":\"Application\"}},\"insureds\":[{\"type\":7000,\"name\":\"\",\"insuredAmount\":65000,\"covers\":[{\"code\":\"CHEA300200\",\"description\":\"COVER_HEAL_NNESP_3002_0\",\"num\":\"1\",\"annexId\":\"0\",\"insrBegin\":\"2022-06-12\",\"insrEnd\":\"2023-06-11\",\"state\":\"0\"},{\"code\":\"CSAC300200\",\"description\":\"COVER_SACC_NNESP_3002_0\",\"num\":\"1\",\"annexId\":\"0\",\"insrBegin\":\"2022-06-12\",\"insrEnd\":\"2023-06-11\",\"state\":\"0\"}]}]}";
//
//            ThirdPartiesPolicyItemResponse thirdPartiesPolicyItemResponseMock = GSONConverted.fromJson(responbodyJson,
//                    ThirdPartiesPolicyItemResponse.class, false, "yyyy-MM-dd");
//
//            ApiResponse<ThirdPartiesPolicyItemResponse> apiResponsethirdPartiesPolicyItemResponseMock = new ApiResponse<ThirdPartiesPolicyItemResponse>(
//                    200, null, thirdPartiesPolicyItemResponseMock);
//
//            // The value of the "expected" object is the same that of the objet
//            // "apiResponsethirdPartiesPolicyItemResponseMock", but it is created a new
//            // variable by the reading will be esiaer
//            ThirdPartiesPolicyItemResponse expected = thirdPartiesPolicyItemResponseMock;
//
//            // When
//
//            try (MockedConstruction<NNAuthorizationTokenApi> mockedTokenUtils = mockConstruction(NNAuthorizationTokenApi.class,
//                    this::prepareTokenUtils);
//                    MockedConstruction<PoliciesApi> mockedClaimsApi = mockConstruction(PoliciesApi.class,
//                            (mock, context) -> {
//                                when(mock.gETPOLICYTHIRDPARTIESWithHttpInfo(policyNo))
//                                        .thenReturn(apiResponsethirdPartiesPolicyItemResponseMock);
//                            });) {
//                // then
//                assertEquals(expected, nnSeniorApi.getPolicybyPolicyNo(policyNo));
//            }
//        }
//
//        @Test
//        void When_NSeniorApi_Call_getPoliciesByCustomerId_Then_Return_ThirdPartiesPoliciesListResponse()
//                throws IOException, ApiException {
//            // Given
//            String customerId = "mollit";
//
//            String responbodyJson = "{\"data\":[{\"participant\":{\"identificationNumber\":\"01100110A\",\"name\":\"MANUEL\",\"surname1\":\"GARCIA\",\"surname2\":\"SANCHEZ\",\"address\":{\"streetType\":\"PLAZA\",\"name\":\"Mayor\",\"number\":\"43\",\"others\":\"Primero D\",\"postCode\":\"28044\",\"city\":\"Madrid\",\"region\":\"Madrid\",\"countryCode\":\"ES\",\"type\":\"C\"},\"contacts\":{\"email\":\"email@email.es\",\"mobile\":\"666666666\"}},\"conditions\":{\"issueDate\":\"2022-06-10\",\"conclusionDate\":\"2022-06-10\",\"effectiveDate\":\"2022-06-12\",\"expireDate\":\"2023-06-11\",\"policy\":{\"id\":\"100000000000\",\"state\":\"-2\",\"stateName\":\"Application\"}}}]}";
//
//            ThirdPartiesPoliciesListResponse thirdPartiesPoliciesListResponseMock = GSONConverted
//                    .fromJson(responbodyJson, ThirdPartiesPoliciesListResponse.class, false, "yyyy-MM-dd");
//
//            ApiResponse<ThirdPartiesPoliciesListResponse> apiResponsethirdPartiesPoliciesListResponseMock = new ApiResponse<ThirdPartiesPoliciesListResponse>(
//                    200, null, thirdPartiesPoliciesListResponseMock);
//
//            // The value of the "expected" object is the same that of the objet
//            // "apiResponsethirdPartiesPolicyItemResponseMock", but it is created a new
//            // variable by the reading will be esiaer
//            ThirdPartiesPoliciesListResponse expected = thirdPartiesPoliciesListResponseMock;
//
//            // When
//
//            try (MockedConstruction<NNAuthorizationTokenApi> mockedTokenUtils = mockConstruction(NNAuthorizationTokenApi.class,
//                    this::prepareTokenUtils);
//                    MockedConstruction<CustomersApi> mockedClaimsApi = mockConstruction(CustomersApi.class,
//                            (mock, context) -> {
//                                when(mock.gETPOLICIESTHIRDPARTIESWithHttpInfo(customerId))
//                                        .thenReturn(apiResponsethirdPartiesPoliciesListResponseMock);
//                            });) {
//                // then
//                assertEquals(expected, nnSeniorApi.getPoliciesByCustomerId(customerId));
//            }
//        }
//
//        private void prepareTokenUtils(NNAuthorizationTokenApi mock, Context context) throws IOException {
//            when(mock.getAccesToken()).thenReturn("");
//        }
//
//    }
//
//    @Nested
//    class errorTests {
//        @InjectMocks
//        NNSeniorApi nnSeniorApi;
//
//        @Test
//        void When_NNSeniorApi_Call_Constructor_Then_Return_NNSeniorApi() throws IOException {
//            // Given
//            // When
//            try (MockedStatic<SingletonProperties> mock = mockStatic(SingletonProperties.class)) {
//                mock.when(() -> SingletonProperties.getInstance()).thenThrow(IOException.class);
//
//                // then
//                assertThrows(IOException.class, () -> {
//                    new NNSeniorApi();
//                });
//            }
//        }
//
//        @Test
//        void When_NSeniorApi_Call_getPolicy_and_throw_IOException_Then_Return_IOException() throws IOException {
//            // Given
//            String policyNo = "11111";
//
//            String responbodyJson = "{\"client\":{\"identificationNumber\":\"01100110A\",\"name\":\"MANUEL\",\"surname1\":\"GARCIA\",\"surname2\":\"SANCHEZ\",\"address\":{\"streetType\":\"PLAZA\",\"name\":\"Mayor\",\"number\":\"43\",\"others\":\"Primero D\",\"postCode\":\"28044\",\"city\":\"Madrid\",\"region\":\"Madrid\",\"countryCode\":\"ES\",\"type\":\"C\"},\"contacts\":{\"email\":\"email@email.es\",\"mobile\":\"666666666\"}},\"participants\":[{\"participantRole\":\"PHOLDER\",\"personalDates\":{\"identificationNumber\":\"01100110A\",\"name\":\"MANUEL\",\"surname1\":\"GARCIA\",\"surname2\":\"SANCHEZ\",\"address\":{\"streetType\":\"PLAZA\",\"name\":\"Mayor\",\"number\":\"43\",\"others\":\"Primero D\",\"postCode\":\"28044\",\"city\":\"Madrid\",\"region\":\"Madrid\",\"countryCode\":\"ES\",\"type\":\"C\"},\"contacts\":{\"email\":\"email@email.es\",\"mobile\":\"666666666\"}}}],\"conditions\":{\"agentId\":\"61000\",\"productCode\":\"3002\",\"productName\":\"Seguro de Senior\",\"issueDate\":\"2022-06-10\",\"conclusionDate\":\"2022-06-10\",\"effectiveDate\":\"2022-06-12\",\"duration\":1,\"durationUnits\":\"y\",\"expireDate\":\"2023-06-11\",\"renewal\":\"1\",\"policy\":{\"id\":\"100000000000\",\"state\":\"-2\",\"stateName\":\"Application\"}},\"insureds\":[{\"type\":7000,\"name\":\"\",\"insuredAmount\":65000,\"covers\":[{\"code\":\"CHEA300200\",\"description\":\"COVER_HEAL_NNESP_3002_0\",\"num\":\"1\",\"annexId\":\"0\",\"insrBegin\":\"2022-06-12\",\"insrEnd\":\"2023-06-11\",\"state\":\"0\"},{\"code\":\"CSAC300200\",\"description\":\"COVER_SACC_NNESP_3002_0\",\"num\":\"1\",\"annexId\":\"0\",\"insrBegin\":\"2022-06-12\",\"insrEnd\":\"2023-06-11\",\"state\":\"0\"}]}]}";
//
//            ThirdPartiesPolicyItemResponse thirdPartiesPolicyItemResponseMock = GSONConverted.fromJson(responbodyJson,
//                    ThirdPartiesPolicyItemResponse.class, false, "yyyy-MM-dd");
//
//            ApiResponse<ThirdPartiesPolicyItemResponse> apiResponseThirdPartiesPolicyItemResponseMock = new ApiResponse<ThirdPartiesPolicyItemResponse>(
//                    200, null, thirdPartiesPolicyItemResponseMock);
//
//            // When
//            try (MockedStatic<ThirdPartiesPolicyItemResponse> mockedThirdPartiesPolicyItemResponse = mockStatic(
//                    ThirdPartiesPolicyItemResponse.class);
//
//                    MockedConstruction<NNAuthorizationTokenApi> mockedTokenUtils = mockConstruction(NNAuthorizationTokenApi.class,
//                            this::prepareTokenUtils);
//
//                    MockedConstruction<PoliciesApi> mockedClaimsApi = mockConstruction(PoliciesApi.class,
//                            (mock, context) -> {
//                                when(mock.gETPOLICYTHIRDPARTIESWithHttpInfo(policyNo))
//                                        .thenReturn(apiResponseThirdPartiesPolicyItemResponseMock);
//                            });) {
//                // When
//                when(ThirdPartiesPolicyItemResponse.fromJson(anyString())).thenThrow(IOException.class);
//
//                // then
//                assertThrows(IOException.class, () -> nnSeniorApi.getPolicybyPolicyNo(policyNo));
//            }
//        }
//
//        @Test
//        void When_NSeniorApi_Call_getPolicy_and_throw_ApiException_Then_Return_ApiException() {
//            // Given
//            String policyNo = "11111";
//
//            // When
//            try (MockedConstruction<NNAuthorizationTokenApi> mockedTokenUtils = mockConstruction(NNAuthorizationTokenApi.class,
//                    this::prepareTokenUtils);
//                    MockedConstruction<PoliciesApi> mockedClaimsApi = mockConstruction(PoliciesApi.class,
//                            (mock, context) -> {
//                                when(mock.gETPOLICYTHIRDPARTIESWithHttpInfo(policyNo)).thenThrow(ApiException.class);
//                            });) {
//                // then
//                assertThrows(ApiException.class, () -> nnSeniorApi.getPolicybyPolicyNo(policyNo));
//            }
//        }
//
//        @Test
//        void When_NSeniorApi_Call_getPolicy_and_apiHttpCode_distinct_200_Then_Return_void() {
//            // Given
//            String policyNo = "11111";
//
//            String responbodyJson = "{\"client\":{\"identificationNumber\":\"01100110A\",\"name\":\"MANUEL\",\"surname1\":\"GARCIA\",\"surname2\":\"SANCHEZ\",\"address\":{\"streetType\":\"PLAZA\",\"name\":\"Mayor\",\"number\":\"43\",\"others\":\"Primero D\",\"postCode\":\"28044\",\"city\":\"Madrid\",\"region\":\"Madrid\",\"countryCode\":\"ES\",\"type\":\"C\"},\"contacts\":{\"email\":\"email@email.es\",\"mobile\":\"666666666\"}},\"participants\":[{\"participantRole\":\"PHOLDER\",\"personalDates\":{\"identificationNumber\":\"01100110A\",\"name\":\"MANUEL\",\"surname1\":\"GARCIA\",\"surname2\":\"SANCHEZ\",\"address\":{\"streetType\":\"PLAZA\",\"name\":\"Mayor\",\"number\":\"43\",\"others\":\"Primero D\",\"postCode\":\"28044\",\"city\":\"Madrid\",\"region\":\"Madrid\",\"countryCode\":\"ES\",\"type\":\"C\"},\"contacts\":{\"email\":\"email@email.es\",\"mobile\":\"666666666\"}}}],\"conditions\":{\"agentId\":\"61000\",\"productCode\":\"3002\",\"productName\":\"Seguro de Senior\",\"issueDate\":\"2022-06-10\",\"conclusionDate\":\"2022-06-10\",\"effectiveDate\":\"2022-06-12\",\"duration\":1,\"durationUnits\":\"y\",\"expireDate\":\"2023-06-11\",\"renewal\":\"1\",\"policy\":{\"id\":\"100000000000\",\"state\":\"-2\",\"stateName\":\"Application\"}},\"insureds\":[{\"type\":7000,\"name\":\"\",\"insuredAmount\":65000,\"covers\":[{\"code\":\"CHEA300200\",\"description\":\"COVER_HEAL_NNESP_3002_0\",\"num\":\"1\",\"annexId\":\"0\",\"insrBegin\":\"2022-06-12\",\"insrEnd\":\"2023-06-11\",\"state\":\"0\"},{\"code\":\"CSAC300200\",\"description\":\"COVER_SACC_NNESP_3002_0\",\"num\":\"1\",\"annexId\":\"0\",\"insrBegin\":\"2022-06-12\",\"insrEnd\":\"2023-06-11\",\"state\":\"0\"}]}]}";
//
//            ThirdPartiesPolicyItemResponse thirdPartiesPolicyItemResponseMock = GSONConverted.fromJson(responbodyJson,
//                    ThirdPartiesPolicyItemResponse.class, false, "yyyy-MM-dd");
//
//            ApiResponse<ThirdPartiesPolicyItemResponse> apiResponseThirdPartiesPolicyItemResponseMock = new ApiResponse<ThirdPartiesPolicyItemResponse>(
//                    400, null, thirdPartiesPolicyItemResponseMock);
//
//            // When
//            try (MockedConstruction<NNAuthorizationTokenApi> mockedTokenUtils = mockConstruction(NNAuthorizationTokenApi.class,
//                    this::prepareTokenUtils);
//                    MockedConstruction<PoliciesApi> mockedClaimsApi = mockConstruction(PoliciesApi.class,
//                            (mock, context) -> {
//                                when(mock.gETPOLICYTHIRDPARTIESWithHttpInfo(policyNo))
//                                        .thenReturn(apiResponseThirdPartiesPolicyItemResponseMock);
//                            });) {
//                // then
//                assertDoesNotThrow(() -> nnSeniorApi.getPolicybyPolicyNo(policyNo));
//            }
//        }
//
//        @Test
//        void When_NSeniorApi_Call_getPoliciesByCustomerId_and_throw_IOException_Then_Return_IOException()
//                throws IOException {
//            // Given
//            String customerId = "mollit";
//
//            String responbodyJson = "{\"data\":[{\"participant\":{\"identificationNumber\":\"01100110A\",\"name\":\"MANUEL\",\"surname1\":\"GARCIA\",\"surname2\":\"SANCHEZ\",\"address\":{\"streetType\":\"PLAZA\",\"name\":\"Mayor\",\"number\":\"43\",\"others\":\"Primero D\",\"postCode\":\"28044\",\"city\":\"Madrid\",\"region\":\"Madrid\",\"countryCode\":\"ES\",\"type\":\"C\"},\"contacts\":{\"email\":\"email@email.es\",\"mobile\":\"666666666\"}},\"conditions\":{\"issueDate\":\"2022-06-10\",\"conclusionDate\":\"2022-06-10\",\"effectiveDate\":\"2022-06-12\",\"expireDate\":\"2023-06-11\",\"policy\":{\"id\":\"100000000000\",\"state\":\"-2\",\"stateName\":\"Application\"}}}]}";
//
//            ThirdPartiesPoliciesListResponse thirdPartiesPoliciesListResponseMock = GSONConverted
//                    .fromJson(responbodyJson, ThirdPartiesPoliciesListResponse.class, false, "yyyy-MM-dd");
//
//            ApiResponse<ThirdPartiesPoliciesListResponse> apiResponsethirdPartiesPoliciesListResponseMock = new ApiResponse<ThirdPartiesPoliciesListResponse>(
//                    200, null, thirdPartiesPoliciesListResponseMock);
//
//            // When
//            try (MockedStatic<ThirdPartiesPoliciesListResponse> mockedThirdPartiesPoliciesListResponse = mockStatic(
//                    ThirdPartiesPoliciesListResponse.class);
//
//                    MockedConstruction<NNAuthorizationTokenApi> mockedTokenUtils = mockConstruction(NNAuthorizationTokenApi.class,
//                            this::prepareTokenUtils);
//
//                    MockedConstruction<CustomersApi> mockedClaimsApi = mockConstruction(CustomersApi.class,
//                            (mock, context) -> {
//                                when(mock.gETPOLICIESTHIRDPARTIESWithHttpInfo(customerId))
//                                        .thenReturn(apiResponsethirdPartiesPoliciesListResponseMock);
//                            });) {
//                // When
//                when(ThirdPartiesPoliciesListResponse.fromJson(anyString())).thenThrow(IOException.class);
//
//                // then
//                assertThrows(IOException.class, () -> nnSeniorApi.getPoliciesByCustomerId(customerId));
//            }
//        }
//
//        @Test
//        void When_NSeniorApi_Call_getPoliciesByCustomerId_and_throw_ApiException_Then_Return_ApiException() {
//            // Given
//            String customerId = "mollit";
//
//            // When
//            try (MockedConstruction<NNAuthorizationTokenApi> mockedTokenUtils = mockConstruction(NNAuthorizationTokenApi.class,
//                    this::prepareTokenUtils);
//                    MockedConstruction<CustomersApi> mockedClaimsApi = mockConstruction(CustomersApi.class,
//                            (mock, context) -> {
//                                when(mock.gETPOLICIESTHIRDPARTIESWithHttpInfo(customerId))
//                                        .thenThrow(ApiException.class);
//                            });) {
//                // then
//                assertThrows(ApiException.class, () -> nnSeniorApi.getPoliciesByCustomerId(customerId));
//            }
//        }
//
//        @Test
//        void When_NSeniorApi_Call_getPoliciesByCustomerId_and_apiHttpCode_distinct_200_Then_Return_void() {
//            // Given
//            String customerId = "mollit";
//
//            String responbodyJson = "{\"data\":[{\"participant\":{\"identificationNumber\":\"01100110A\",\"name\":\"MANUEL\",\"surname1\":\"GARCIA\",\"surname2\":\"SANCHEZ\",\"address\":{\"streetType\":\"PLAZA\",\"name\":\"Mayor\",\"number\":\"43\",\"others\":\"Primero D\",\"postCode\":\"28044\",\"city\":\"Madrid\",\"region\":\"Madrid\",\"countryCode\":\"ES\",\"type\":\"C\"},\"contacts\":{\"email\":\"email@email.es\",\"mobile\":\"666666666\"}},\"conditions\":{\"issueDate\":\"2022-06-10\",\"conclusionDate\":\"2022-06-10\",\"effectiveDate\":\"2022-06-12\",\"expireDate\":\"2023-06-11\",\"policy\":{\"id\":\"100000000000\",\"state\":\"-2\",\"stateName\":\"Application\"}}}]}";
//
//            ThirdPartiesPoliciesListResponse thirdPartiesPoliciesListResponseMock = GSONConverted
//                    .fromJson(responbodyJson, ThirdPartiesPoliciesListResponse.class, false, "yyyy-MM-dd");
//
//            ApiResponse<ThirdPartiesPoliciesListResponse> apiResponsethirdPartiesPoliciesListResponseMock = new ApiResponse<ThirdPartiesPoliciesListResponse>(
//                    400, null, thirdPartiesPoliciesListResponseMock);
//
//            // When
//            try (MockedConstruction<NNAuthorizationTokenApi> mockedTokenUtils = mockConstruction(NNAuthorizationTokenApi.class,
//                    this::prepareTokenUtils);
//                    MockedConstruction<CustomersApi> mockedClaimsApi = mockConstruction(CustomersApi.class,
//                            (mock, context) -> {
//                                when(mock.gETPOLICIESTHIRDPARTIESWithHttpInfo(customerId))
//                                        .thenReturn(apiResponsethirdPartiesPoliciesListResponseMock);
//                            });) {
//                // then
//                assertDoesNotThrow(() -> nnSeniorApi.getPoliciesByCustomerId(customerId));
//            }
//        }
//
//        private void prepareTokenUtils(NNAuthorizationTokenApi mock, Context context) throws IOException {
//            when(mock.getAccesToken()).thenReturn("");
//        }
//    }
//}
