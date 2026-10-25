package be.kdg.programming6.common;

import java.time.*;

public class IataDateResolver {

    // IATA telegrams only carry the day of the month: pick the nearest matching date to the reading moment
    public LocalDate resolveDate(int day, OffsetDateTime readMoment) {
        LocalDate today = readMoment.withOffsetSameInstant(ZoneOffset.UTC).toLocalDate();

        YearMonth best = null;
        long bestDist = Long.MAX_VALUE;
        for (int i = -1; i <= 1; i++) {
            YearMonth month = YearMonth.from(today).plusMonths(i);
            long dist = Math.abs(month.atDay(1).plusDays(day - 1).toEpochDay() - today.toEpochDay());
            if (dist <= bestDist) { // <= : on a tie the later (future) month wins
                bestDist = dist;
                best = month;
            }
        }

        if (day < 1 || day > best.lengthOfMonth()) {
            throw new InvalidTelegramException("day %d does not exist in the nearest month".formatted(day));
        }
        return best.atDay(day);
    }

    // IATA times are HHMM in UTC without a date: pick the occurrence within 12 hours of the reading moment
    public OffsetDateTime resolveTime(int hhmm, LocalDate date, OffsetDateTime readMoment) {
        OffsetDateTime base = OffsetDateTime.of(date, LocalTime.of(hhmm / 100, hhmm % 100), ZoneOffset.UTC);

        OffsetDateTime nearest = null;
        long minDist = Long.MAX_VALUE;
        for (int i = -1; i <= 1; i++) {
            OffsetDateTime candidate = base.plusDays(i);
            long dist = Math.abs(Duration.between(readMoment, candidate).toMinutes());
            if (dist <= minDist) { // <= : on a tie the later one wins
                minDist = dist;
                nearest = candidate;
            }
        }

        if (minDist > 12 * 60) {
            throw new InvalidTelegramException("time %04d is more than 12 hours away from reading moment".formatted(hhmm));
        }
        return nearest;
    }
}