// package com.velogica.batch.nnsiniestrosmayoresapi.businesslogic;

// import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
// import static org.mockito.ArgumentMatchers.anyString;
// import static org.mockito.Mockito.mockConstruction;
// import static org.mockito.Mockito.when;

// import java.io.IOException;
// import java.sql.SQLException;
// import java.util.Properties;

// import javax.mail.MessagingException;
// import javax.mail.Session;
// import javax.mail.Transport;
// import javax.xml.rpc.ServiceException;

// import org.junit.jupiter.api.DisplayNameGeneration;
// import org.junit.jupiter.api.DisplayNameGenerator;
// import org.junit.jupiter.api.MethodOrderer;
// import org.junit.jupiter.api.Nested;
// import org.junit.jupiter.api.Test;
// import org.junit.jupiter.api.TestMethodOrder;
// import org.junit.jupiter.api.extension.ExtendWith;
// import org.junit.jupiter.api.parallel.Execution;
// import org.junit.jupiter.api.parallel.ExecutionMode;
// import org.mockito.InjectMocks;
// import org.mockito.Mock;
// import org.mockito.MockedConstruction;
// import org.mockito.junit.jupiter.MockitoExtension;

// import com.velogica.batch.nnsiniestrosmayoresapi.exceptions.DateUtilsException;

// @ExtendWith(MockitoExtension.class)
// @DisplayNameGeneration(DisplayNameGenerator.ReplaceUnderscores.class)
// @Execution(ExecutionMode.CONCURRENT)
// @TestMethodOrder(MethodOrderer.MethodName.class)
// public class NNSendEmailsTest {
// 	@Nested
// 	class mainTests {

// 		@Mock
// 		Transport mT;

// //		@Mock
// //		Session mSession;

// 		@InjectMocks
// 		NNSendEmails mNNSendEmails = new NNSendEmails("25", "172.28.0.181", "administradorbpm@scortelemed.com",
// 				"miguel.pedraz@remarkgroup.com", "julio.yanchapanta@remarkgroup.com", "customer", "les+y.#7&*\"/MA");

// 		@Test
// 		void When_enviarMail_NNSendEmails_Call_NNSendEmails_Then_Return_void()
// 				throws IOException, DateUtilsException, ServiceException, SQLException, MessagingException {
// 			// given
// 			Properties mProperties = new Properties();

// 			// when
// 			try (MockedConstruction<Session> mocked = mockConstruction(Session.class, (mock, context) -> {
// 				when(mock.getTransport(anyString())).thenReturn(mT);
// 				when(mock.getProperties()).thenReturn(mProperties);
// 			})) {

// 				// then
// 				assertDoesNotThrow(() -> mNNSendEmails.enviarMail("Asunto", "mensaje"));
// 			}

// 		}

// 	}

// }
