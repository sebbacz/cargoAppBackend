package be.kdg.programming6.flights.domain;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

// limits the view on the events of a flight
public record EntryWindow(LocalDate from, LocalDate to) {

    // no dates means no limit
    private static final EntryWindow ALL = new EntryWindow(null, null);

    // half a window is a mistake in the request
    public EntryWindow {
        if ((from == null) != (to == null)) {
            throw new IllegalArgumentException("An entry window needs both from and to, or neither");
        }
        if (from != null && to.isBefore(from)) {
            throw new IllegalArgumentException("An entry window cannot end before it starts");
        }
    }

    // the entire history of the flight
    public static EntryWindow all() {
        return ALL;
    }

    // from and to are only ever null together
    public boolean isAll() {
        return from == null;
    }

    // events are UTC, so the day is taken in UTC too
    public boolean contains(OffsetDateTime pointInTime) {
        LocalDate day = pointInTime.withOffsetSameInstant(ZoneOffset.UTC).toLocalDate();
        return isAll() || (!day.isBefore(from) && !day.isAfter(to));
    }

    // readable in logs and error messages
    @Override
    public String toString() {
        return isAll() ? "all entries" : from + " to " + to;
    }
}
