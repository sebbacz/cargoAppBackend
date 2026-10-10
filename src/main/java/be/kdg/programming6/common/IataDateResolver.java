package be.kdg.programming6.common;

import java.time.*;

// turns the partial date/time fields of an IATA telegram into full timestamps
// used by both incoming feed adapters (SSM, ULD) and outgoing MVT formatting
public class IataDateResolver {

    public LocalDate resolveDate(int dayOfMonth, OffsetDateTime readMoment) {
        LocalDate today = readMoment.withOffsetSameInstant(ZoneOffset.UTC).toLocalDate();
        LocalDate candidate = nearestDate(dayOfMonth, today);
        if (candidate == null) {
            throw new InvalidTelegramException(
                    "Day %d does not exist in any candidate month".formatted(dayOfMonth));
        }
        return candidate;
    }

    public OffsetDateTime resolveTime(int hhmm, LocalDate derivedDate, OffsetDateTime readMoment) {
        int hours = hhmm / 100;
        int minutes = hhmm % 100;
        LocalTime localTime = LocalTime.of(hours, minutes);

        OffsetDateTime base = OffsetDateTime.of(derivedDate, localTime, ZoneOffset.UTC);

        OffsetDateTime[] candidates = {
                base.minusDays(1),
                base,
                base.plusDays(1)
        };

        OffsetDateTime nearest = null;
        long minDistance = Long.MAX_VALUE;
        for (OffsetDateTime c : candidates) {
            long distance = Math.abs(Duration.between(readMoment, c).toMinutes());
            // when two candidates are equally far away, prefer the later one
            if (distance < minDistance || (distance == minDistance && c.isAfter(nearest))) {
                minDistance = distance;
                nearest = c;
            }
        }
        if (minDistance > 12 * 60) {
            throw new InvalidTelegramException(
                    "Time %04d is more than 12 hours away from reading moment".formatted(hhmm));
        }
        return nearest;
    }

    // finds the date with the given day-of-month closest to today across prev/current/next month
    private LocalDate nearestDate(int day, LocalDate today) {
        YearMonth thisMonth = YearMonth.of(today.getYear(), today.getMonth());
        YearMonth prevMonth = thisMonth.minusMonths(1);
        YearMonth nextMonth = thisMonth.plusMonths(1);

        LocalDate best = null;
        long bestDist = Long.MAX_VALUE;
        for (LocalDate d : new LocalDate[]{safeDate(prevMonth, day), safeDate(thisMonth, day), safeDate(nextMonth, day)}) {
            if (d == null) continue;
            long dist = Math.abs(today.toEpochDay() - d.toEpochDay());
            // when past and future are equally far away, prefer the future date
            if (dist < bestDist || (dist == bestDist && d.isAfter(today))) {
                bestDist = dist;
                best = d;
            }
        }
        return best;
    }

    // returns null when the day does not exist in the given month (e.g. 30 February)
    private LocalDate safeDate(YearMonth ym, int day) {
        if (day < 1 || day > ym.lengthOfMonth()) return null;
        return ym.atDay(day);
    }
}
