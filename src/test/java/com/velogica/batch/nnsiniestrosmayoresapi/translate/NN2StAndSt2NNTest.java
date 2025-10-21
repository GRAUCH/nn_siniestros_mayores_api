//package com.velogica.batch.nnsiniestrosmayoresapi.translate;
//
//import static org.junit.jupiter.api.Assertions.assertEquals;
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
//import org.mockito.junit.jupiter.MockitoExtension;
//
//import com.velogica.batch.nnsiniestrosmayoresapi.translate.dto.Scale;
//
//
//@ExtendWith(MockitoExtension.class)
//@DisplayNameGeneration(DisplayNameGenerator.ReplaceUnderscores.class)
//@Execution(ExecutionMode.CONCURRENT)
//@TestMethodOrder(MethodOrderer.MethodName.class)
//class NN2StAndSt2NNTest {
//
//	static String  CSAC300200 = "CSAC300200 (Accidente baremado)";
//	static String  SENSITIVE_LOST =  "Pérdidas sensoriales y/o movilidad";
//
//	@Nested
//	class mainTests {
//		@InjectMocks
//		NN2StAndSt2NN translate = new NN2StAndSt2NN();
//
//		@Test
//		void When_Translate_NN_NonExist_Refuse_Code_Then_Return_Null() {
//
//			// given
//			NN2StAndSt2NN translate = new NN2StAndSt2NN();
//			// when
//			// then
//			assertEquals(null,translate.getRefuseNN2StCode("1"), "The result is correct");
//		}
//
//		@Test
//		void When_Translate_NN_NonExist_Refuse_Desc_Then_Return_Null() {
//
//			// given
//			NN2StAndSt2NN translate = new NN2StAndSt2NN();
//			// when
//			// then
//			assertEquals(null,translate.getRefuseNN2StDesc("1"), "The result is correct");
//		}
//
//		@Test
//		void When_Translate_NN_Exist_Refuse_Code_Then_Return_54() {
//
//			// given
//			NN2StAndSt2NN translate = new NN2StAndSt2NN();
//			// when
//			// then
//			assertEquals("54",translate.getRefuseNN2StCode("2"), "The result is correct");
//		}
//
//		@Test
//		void When_Translate_NN_Exist_Refuse_Desc_Then_Return_Text() {
//
//			// given
//			NN2StAndSt2NN translate = new NN2StAndSt2NN();
//			// when
//			// then
//			assertEquals("No recibida documentación preliminar",translate.getRefuseNN2StDesc("2"), "The result is correct");
//		}
//
//		@Test
//		void When_Translate_ST_NonExist_Refuse_Code_Then_Return_Null() {
//
//			// given
//			NN2StAndSt2NN translate = new NN2StAndSt2NN();
//			// when
//			// then
//			assertEquals(null,translate.getRefuseSt2NNCode("1"), "The result is correct");
//		}
//
//		@Test
//		void When_Translate_ST_NonExist_Refuse_Desc_Then_Return_Null() {
//
//			// given
//			NN2StAndSt2NN translate = new NN2StAndSt2NN();
//			// when
//			// then
//			assertEquals(null,translate.getRefuseSt2NNDesc("1"), "The result is correct");
//		}
//
//		@Test
//		void When_Translate_ST_Exist_Refuse_Code_Then_Return_2() {
//
//			// given
//			NN2StAndSt2NN translate = new NN2StAndSt2NN();
//			// when
//			// then
//			assertEquals("2",translate.getRefuseSt2NNCode("54"), "The result is correct");
//		}
//
//		@Test
//		void When_Translate_ST_Exist_Refuse_Desc_Then_Return_Text() {
//
//			// given
//			NN2StAndSt2NN translate = new NN2StAndSt2NN();
//			// when
//			// then
//			assertEquals("Some of documents are not presented",translate.getRefuseSt2NNDesc("54"), "The result is correct");
//		}
//
//		@Test
//		void When_Scale_NoExist_Then_Return_null() {
//
//			// given
//			NN2StAndSt2NN translate = new NN2StAndSt2NN();
//			// when
//			// then
//			assertEquals(null,translate.getScale("54"), "The result is correct");
//		}
//
//		@Test
//		void When_Scale_Exist_Then_Return_Object() {
//
//			// given
//			NN2StAndSt2NN translate = new NN2StAndSt2NN();
//			// when
//			Scale data = new Scale(CSAC300200,"RSSAC30020", SENSITIVE_LOST,"68","Total and definitive loss of vision in one eye",35000);
//
//			// then
//			assertEquals(data.getEvenCode(),((Scale)translate.getScale("68")).getEvenCode(), "The result is correct");
//		}
//
//
//
//	}	
//
//}
