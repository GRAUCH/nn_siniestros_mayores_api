// package com.velogica.batch.nnsiniestrosmayoresapi.config;

// import static org.junit.jupiter.api.Assertions.assertEquals;

// import java.io.IOException;

// import org.junit.jupiter.api.DisplayNameGeneration;
// import org.junit.jupiter.api.DisplayNameGenerator;
// import org.junit.jupiter.api.MethodOrderer;
// import org.junit.jupiter.api.Nested;
// import org.junit.jupiter.api.Test;
// import org.junit.jupiter.api.TestMethodOrder;
// import org.junit.jupiter.api.extension.ExtendWith;
// import org.junit.jupiter.api.parallel.Execution;
// import org.junit.jupiter.api.parallel.ExecutionMode;
// import org.mockito.junit.jupiter.MockitoExtension;

// @ExtendWith(MockitoExtension.class)
// @DisplayNameGeneration(DisplayNameGenerator.ReplaceUnderscores.class)
// @Execution(ExecutionMode.CONCURRENT)
// @TestMethodOrder(MethodOrderer.MethodName.class)
// public class SingletonPropertiesTest {
// 	@Nested
// 	class mainTests {

// 		@Test
// 		void When_load_properties_SingletonProperties_Call_getInstance_Then_Return_Properties() throws IOException {

// 			// given

// 			// when
// 			SingletonProperties sp = SingletonProperties.getInstance();

// 			// then
// 			assertEquals("http://172.17.0.33:8003/FrontalServiciosCRM/FrontalService",
// 					sp.getProperty("frontalPort_address"));
// 		}
// 	}

// }
