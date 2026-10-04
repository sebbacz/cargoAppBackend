package be.kdg.programming6.cargo.adapter.in;

import java.time.*;

class IataDateResolver {


    // searching prev/current/next month to handle month
    public LocalDate resolveDate(int dayOfMonth, OffsetDateTime readMoment) {
        LocalDate today = readMoment.withOffsetSameInstant(ZoneOffset.UTC).toLocalDate();

        LocalDate candidate = nearestDate(dayOfMonth, today);
        if (candidate == null) {
            throw new InvalidTelegramException(
                "Day %d does not exist in any candidate month".formatted(dayOfMonth));
        }
        return candidate;
    }


    // 12h limit rejects telegrams that are clearly stale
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
            if (distance < minDistance || (distance == minDistance && c.isAfter(nearest))) {
                minDistance = distance;
                nearest = c;
            }
        }
        if (minDistance > 12 * 60) {
            throw new InvalidTelegramException("Time %04d is more than 12 hours away from reading moment".formatted(hhmm));
        }
        return nearest;
    }

    private LocalDate nearestDate(int day, LocalDate today) {
        YearMonth thisMonth = YearMonth.of(today.getYear(), today.getMonth());
        YearMonth prevMonth = thisMonth.minusMonths(1);
        YearMonth nextMonth = thisMonth.plusMonths(1);

        LocalDate prev = safeDate(prevMonth, day);
        LocalDate candidate = safeDate(thisMonth, day);
        LocalDate next = safeDate(nextMonth, day);

        LocalDate best = null;
        long bestDist = Long.MAX_VALUE;
        for (LocalDate d : new LocalDate[]{prev, candidate, next}) {
            if (d == null) continue;
            long dist = Math.abs(today.toEpochDay() - d.toEpochDay());
            if (dist < bestDist || (dist == bestDist && d.isAfter(today))) {
                bestDist = dist;
                best = d;
            }
        }
        return best;
    }

    private LocalDate safeDate(YearMonth ym, int day) {
        if (day < 1 || day > ym.lengthOfMonth()) return null;
        return ym.atDay(day);
    }
}
