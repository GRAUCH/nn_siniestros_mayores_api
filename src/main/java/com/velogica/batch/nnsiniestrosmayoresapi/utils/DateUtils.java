package com.velogica.batch.nnsiniestrosmayoresapi.utils;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import com.velogica.batch.nnsiniestrosmayoresapi.exceptions.DateUtilsException;

import lombok.extern.slf4j.Slf4j;

/** The Constant log. */
@Slf4j
/**
 * The Class DateUtils.
 */
public class DateUtils {

	/**
	 * Instantiates a new date utils.
	 */
	public DateUtils() {
		super();
	}

	/**
	 * Splite range date intervals.
	 *
	 * @param units         the units
	 * @param intervalValue the interval value
	 * @param startDate     the start date
	 * @param endDate       the end date
	 * @return the list
	 * @throws DateUtilsException    the date utils exception
	 * @throws NumberFormatException the number format exception
	 */
	public List<LocalDateTime> spliteRangeDateIntervals(String units, int intervalValue, LocalDateTime startDate,
			LocalDateTime endDate) throws DateUtilsException {
		List<LocalDateTime> spliteRangeDateIntervals = new ArrayList<>();

		try {
			// Method wich calculate the interval beteen two dates.
			// The size of intervals are defined by firs parameter that are the units
			// (days,hours,seconds....)
			long rangeBetweenDates = ChronoUnit.valueOf(units.toUpperCase()).between(startDate, endDate);

			switch (units.toUpperCase()) {
			case "HOURS":
				spliteRangeDateIntervals = IntStream.iterate(0, i -> i + 1).limit(rangeBetweenDates + 1)
						.filter(i -> i % intervalValue == 0).mapToObj(startDate::plusHours)
						.collect(Collectors.toList());
				break;
			case "MINUTES":
				spliteRangeDateIntervals = IntStream.iterate(0, i -> i + 1).limit(rangeBetweenDates + 1)
						.filter(i -> i % intervalValue == 0).mapToObj(startDate::plusMinutes)
						.collect(Collectors.toList());
				break;
			case "SECONDS":
				spliteRangeDateIntervals = IntStream.iterate(0, i -> i + 1).limit(rangeBetweenDates + 1)
						.filter(i -> i % intervalValue == 0).mapToObj(startDate::plusSeconds)
						.collect(Collectors.toList());
				break;

			default:
				log.error(String.format("value of interval_value propertie = %s is invalid", units));
				break;
			}

		} catch (IllegalArgumentException e) {
			throw new DateUtilsException(e);

		}

		return spliteRangeDateIntervals;

	}
}
