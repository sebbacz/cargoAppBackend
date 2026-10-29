package be.kdg.programming6.cargo.core;

import be.kdg.programming6.cargo.domain.exception.InvalidTelegramException;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.YearMonth;
import java.time.ZoneOffset;


@Component
class IataDateResolver {

    // IATA telegrams only carry the day of the month: take the nearest month that has it
    LocalDate dateOf(int day, OffsetDateTime readMoment) {
        LocalDate today = readMoment.withOffsetSameInstant(ZoneOffset.UTC).toLocalDate();

        YearMonth best = null;
        long bestDist = Long.MAX_VALUE;
        for (int i = -1; i <= 1; i++) {
            YearMonth month = YearMonth.from(today).plusMonths(i);
            long dist = Math.abs(month.atDay(1).plusDays(day - 1).toEpochDay() - today.toEpochDay());
            if (dist <= bestDist) { // when the same  future month wins
                bestDist = dist;
                best = month;
            }
        }

        if (day < 1 || day > best.lengthOfMonth()) {
            throw new InvalidTelegramException("day %d does not exist in the nearest month".formatted(day));
        }
        return best.atDay(day);
    }
}
