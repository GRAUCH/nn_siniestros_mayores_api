package com.velogica.batch.nnsiniestrosmayoresapi.utils;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;

import org.junit.jupiter.api.DisplayNameGeneration;
import org.junit.jupiter.api.DisplayNameGenerator;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.ExecutionMode;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
@DisplayNameGeneration(DisplayNameGenerator.ReplaceUnderscores.class)
@Execution(ExecutionMode.CONCURRENT)
@TestMethodOrder(MethodOrderer.MethodName.class)
public class FileUtilsTest {
    @Nested
    class mainTests {
        @Test
        void When_success_FileUtil_Call_readFile_without_overwrite_buffer_size_then_return_string_content_file()
                throws IOException {
            // given
            String expectedFileContent = FileUtils
                    .readFile("./src/test/resources/file-utils-tests/expected-rejected-cause-test.json", null);

            // when
            String actualFileContent = FileUtils
                    .readFile("./src/test/resources/file-utils-tests/actual-rejected-cause-test.json", null);

            // then
            assertEquals(expectedFileContent, actualFileContent);
        }

        @Test
        void When_success_FileUtil_Call_readFile_overwrite_buffer_size_then_return_string_content_file()
                throws IOException {

            // given
            String expectedFileContent = FileUtils
                    .readFile("./src/test/resources/file-utils-tests/expected-rejected-cause-test.json", 1);

            // when
            String actualFileContent = FileUtils
                    .readFile("./src/test/resources/file-utils-tests/actual-rejected-cause-test.json", 1);

            // then
            assertEquals(expectedFileContent, actualFileContent);
        }
    }

    // @Nested
    // class errorTests {
    // @Test
    // void
    // When_failed_FileUtil_Call_readFile_without_overwrite_buffer_size_Then_Return_IOException()
    // throws IOException {

    // // given

    // // when
    // // try (MockedConstruction<BufferedInputStream> mocked =
    // mockConstruction(BufferedInputStream.class)) {

    // // // every object creation is returning a mock from now on
    // // //BufferedInputStream paymentProcessor = new PaymentProcessor();

    // // when(mocked.constructed()).thenThrow(IOException.class);

    // // // then
    // // assertThrows(IOException.class,
    // // () -> FileUtils.readFile("./src/test/resources/RejectionCauseTest.json",
    // // null));
    // // }

    // try (MockedConstruction<BufferedInputStream> mockedBufferedInputStream =
    // mockConstruction(
    // BufferedInputStream.class, (mock, context) -> {
    // when
    // });) {

    // // then
    // assertThrows(IOException.class,
    // () -> FileUtils.readFile("./src/test/resources/RejectionCauseTest.json",
    // null));
    // }

    // // try (MockedConstruction<BufferedInputStream> mocked =
    // // mockConstruction(BufferedInputStream.class)) {
    // //
    // // // every object creation is returning a mock from now on
    // // //BufferedInputStream paymentProcessor = new
    // // BufferedInputStream(any(FileInputStream.class));
    // //
    // // when( new
    // BufferedInputStream(any(FileInputStream.class))).thenReturn(null);
    // //
    // // //assertEquals(BigDecimal.TEN, paymentProcessor.chargeCustomer("42",
    // // BigDecimal.valueOf(42)));
    // // }

    // }
    // }
}
