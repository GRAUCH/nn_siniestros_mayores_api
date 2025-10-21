//package com.velogica.batch.nnsiniestrosmayoresapi.utils;
//
//import static org.junit.jupiter.api.Assertions.assertEquals;
//import static org.junit.jupiter.api.Assertions.assertThrows;
//
//import java.time.Instant;
//import java.time.LocalDateTime;
//import java.time.ZoneId;
//import java.time.ZoneOffset;
//import java.util.ArrayList;
//import java.util.List;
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
//import com.velogica.batch.nnsiniestrosmayoresapi.exceptions.DateUtilsException;
//
//@ExtendWith(MockitoExtension.class)
//@DisplayNameGeneration(DisplayNameGenerator.ReplaceUnderscores.class)
//@Execution(ExecutionMode.CONCURRENT)
//@TestMethodOrder(MethodOrderer.MethodName.class)
//class DateUtilsTest {
//
//	@Nested
//	class mainTests {
//		@InjectMocks
//		DateUtils dateUtils = new DateUtils();
//
//		@Test
//		void When_split_range_of_dates_in_interval_of_1_hour_DateUtils_Call_spliteRangeDateIntervals_Then_Return_list()
//				throws DateUtilsException {
//
//			// given
//			String startDateInString = "2022-08-16T00:00:00Z";
//			Instant startDatenstant = Instant.parse(startDateInString);
//			LocalDateTime startDate = LocalDateTime.ofInstant(startDatenstant, ZoneId.of(ZoneOffset.UTC.getId()));
//
//			String endDateInString = "2022-08-16T05:00:00Z";
//			Instant endDatenstant = Instant.parse(endDateInString);
//			LocalDateTime endDate = LocalDateTime.ofInstant(endDatenstant, ZoneId.of(ZoneOffset.UTC.getId()));
//
//			List<LocalDateTime> expectedList = new ArrayList<>();
//			for (int i = 0; i <= 5; i++) {
//				String DateInString = "2022-08-16T0" + String.valueOf(i) + ":00:00Z";
//				Instant Datenstant = Instant.parse(DateInString);
//				LocalDateTime date = LocalDateTime.ofInstant(Datenstant, ZoneId.of(ZoneOffset.UTC.getId()));
//				expectedList.add(date);
//
//			}
//			// when
//			// then
//			assertEquals(expectedList, dateUtils.spliteRangeDateIntervals("HOURS", 1, startDate, endDate),
//					"Both list are equals");
//		}
//
//		@Test
//		void When_split_range_of_dates_in_interval_of_1_minutes_DateUtils_Call_spliteRangeDateIntervals_Then_Return_list()
//				throws DateUtilsException {
//
//			// given
//			String startDateInString = "2022-08-16T00:00:00Z";
//			Instant startDatenstant = Instant.parse(startDateInString);
//			LocalDateTime startDate = LocalDateTime.ofInstant(startDatenstant, ZoneId.of(ZoneOffset.UTC.getId()));
//
//			String endDateInString = "2022-08-16T00:05:00Z";
//			Instant endDatenstant = Instant.parse(endDateInString);
//			LocalDateTime endDate = LocalDateTime.ofInstant(endDatenstant, ZoneId.of(ZoneOffset.UTC.getId()));
//
//			List<LocalDateTime> expectedList = new ArrayList<>();
//			for (int i = 0; i <= 5; i++) {
//				String DateInString = "2022-08-16T00:0" + String.valueOf(i) + ":00Z";
//				Instant Datenstant = Instant.parse(DateInString);
//				LocalDateTime date = LocalDateTime.ofInstant(Datenstant, ZoneId.of(ZoneOffset.UTC.getId()));
//				expectedList.add(date);
//
//			}
//			// when
//			// then
//			assertEquals(expectedList, dateUtils.spliteRangeDateIntervals("MINUTES", 1, startDate, endDate),
//					"Both list are equals");
//		}
//
//		@Test
//		void When_split_range_of_dates_in_interval_of_1_seconds_DateUtils_Call_spliteRangeDateIntervals_Then_Return_list()
//				throws DateUtilsException {
//
//			// given
//			String startDateInString = "2022-08-16T00:00:00Z";
//			Instant startDatenstant = Instant.parse(startDateInString);
//			LocalDateTime startDate = LocalDateTime.ofInstant(startDatenstant, ZoneId.of(ZoneOffset.UTC.getId()));
//
//			String endDateInString = "2022-08-16T00:00:05Z";
//			Instant endDatenstant = Instant.parse(endDateInString);
//			LocalDateTime endDate = LocalDateTime.ofInstant(endDatenstant, ZoneId.of(ZoneOffset.UTC.getId()));
//
//			List<LocalDateTime> expectedList = new ArrayList<>();
//			for (int i = 0; i <= 5; i++) {
//				String DateInString = "2022-08-16T00:00:0" + String.valueOf(i) + "Z";
//				Instant Datenstant = Instant.parse(DateInString);
//				LocalDateTime date = LocalDateTime.ofInstant(Datenstant, ZoneId.of(ZoneOffset.UTC.getId()));
//				expectedList.add(date);
//
//			}
//			// when
//			// then
//			assertEquals(expectedList, dateUtils.spliteRangeDateIntervals("SECONDS", 1, startDate, endDate),
//					"Both list are equals");
//		}
//	}
//
//	@Nested
//	class ErrorTests {
//		@InjectMocks
//		DateUtils dateUtils;
//
//		@Test
//		void When_split_range_of_dates_in_interval_of_1_seconds_throws_DateUtilsException_DateUtils_Call_spliteRangeDateIntervals_Then_Return_DateUtilsException()
//				throws DateUtilsException {
//
//			// given
//			String startDateInString = "2022-08-16T00:00:00Z";
//			Instant startDatenstant = Instant.parse(startDateInString);
//			LocalDateTime startDate = LocalDateTime.ofInstant(startDatenstant, ZoneId.of(ZoneOffset.UTC.getId()));
//
//			String endDateInString = "2022-08-16T00:00:05Z";
//			Instant endDatenstant = Instant.parse(endDateInString);
//			LocalDateTime endDate = LocalDateTime.ofInstant(endDatenstant, ZoneId.of(ZoneOffset.UTC.getId()));
//
//			List<LocalDateTime> expectedList = new ArrayList<>();
//			for (int i = 0; i <= 5; i++) {
//				String DateInString = "2022-08-16T00:00:0" + String.valueOf(i) + "Z";
//				Instant Datenstant = Instant.parse(DateInString);
//				LocalDateTime date = LocalDateTime.ofInstant(Datenstant, ZoneId.of(ZoneOffset.UTC.getId()));
//				expectedList.add(date);
//
//			}
//			// when
//			// then
//			assertThrows(DateUtilsException.class,
//					() -> dateUtils.spliteRangeDateIntervals("s", 1, startDate, endDate));
//		}
//	}
//
//}
