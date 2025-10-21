//package com.velogica.batch.nnsiniestrosmayoresapi.businesslogic;
//
//import static org.mockito.ArgumentMatchers.anyString;
//import static org.mockito.Mockito.doNothing;
//import static org.mockito.Mockito.mockConstruction;
//import static org.mockito.Mockito.when;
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
//import org.mockito.MockedConstruction;
//import org.mockito.junit.jupiter.MockitoExtension;
//
//import com.google.gson.Gson;
//import com.scortelemed.servicios.Expediente;
//import com.velogica.batch.nnsiniestrosmayoresapi.models.DossierDB;
//import com.velogica.batch.nnsiniestrosmayoresapi.models.NNApiForwardingObject;
//import com.velogica.client.nn_senior_claims.model.ContractExpenses;
//
//@ExtendWith(MockitoExtension.class)
//@DisplayNameGeneration(DisplayNameGenerator.ReplaceUnderscores.class)
//@Execution(ExecutionMode.CONCURRENT)
//@TestMethodOrder(MethodOrderer.MethodName.class)
//public class ExpensesProcessTest {
//
//	@Nested
//	class mainTests {
//		@InjectMocks
//		ExpenseProcess expenseActions;
//
//		@Mock
//		NNApiForwardingObject mNNApiForwardingObject;
//
//		@Mock
//		DossierDB mDossierDB;
//
//		@Mock
//		NNSendEmails mEmail;
//
//		@Mock
//		Expediente mExpediente;
//
//		@Test
//		void When_ExpensesAtions_Call_forwardingInsertExpense_Then_Return_void_succes() {
//
//			// given
//			// NNApiForwardingObject nnApiForwardingObject = new NNApiForwardingObject();
//			mNNApiForwardingObject.setForwardingObject(
//					"{\"claimObjSeq\":2080003814,\"requestNo\":1,\"expenseId\":18,\"expenseSum\":2100,\"payTo\":181616121,\"vat\":21}");
//
//			ContractExpenses contractExpenses = new ContractExpenses();
//			contractExpenses.setClaimObjSeq(2080003814L);
//			contractExpenses.setRequestNo(1);
//			contractExpenses.setExpenseId(18);
//			contractExpenses.setExpenseSum(2100D);
//			contractExpenses.setPayTo(181616121L);
//			contractExpenses.setVat(21D);
//
//			// when
//			try (MockedConstruction<Gson> mocked = mockConstruction(Gson.class, (mock, context) -> {
//				when(mock.fromJson(mNNApiForwardingObject.getForwardingObject(), ContractExpenses.class))
//						.thenReturn(contractExpenses);
//
//			})) {
//
//				// then
////				assertDoesNotThrow(() -> expenseActions.forwardingInsertExpenseReserve(mNNApiForwardingObject));
//			}
//		}
//
//		@Test
//		void When_ExpensesAtions_Call_forwardingInsertExpense_Then_Return_void_ContractExpenses_null() {
//
//			// given
//			// NNApiForwardingObject nnApiForwardingObject = new NNApiForwardingObject();
//			mNNApiForwardingObject.setForwardingObject(
//					"{\"claimObjSeq\":2080003814,\"requestNo\":1,\"expenseId\":18,\"expenseSum\":2100,\"payTo\":181616121,\"vat\":21}");
//
//			ContractExpenses contractExpenses = null;
//
//			mExpediente.setCodigoST("123");
//			mDossierDB.setDossier(mExpediente);
//
//			// when
//			// when
//			doNothing().when(mEmail).enviarMail(anyString(), anyString());
//			try (MockedConstruction<Gson> mocked = mockConstruction(Gson.class, (mock, context) -> {
//				when(mock.fromJson(mNNApiForwardingObject.getForwardingObject(), ContractExpenses.class))
//						.thenReturn(contractExpenses);
//			})) {
//				// then
////				assertDoesNotThrow(() -> expenseActions.forwardingInsertExpenseReserve(mNNApiForwardingObject));
//			}
//		}
//	}
//
//	@Nested
//	class errorTests {
////       @InjectMocks
////       DossierActions dossierActions; 
//
//	}
//
//}
