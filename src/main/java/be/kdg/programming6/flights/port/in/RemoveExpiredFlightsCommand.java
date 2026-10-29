package be.kdg.programming6.flights.port.in;

import java.time.LocalDate;
import java.util.Objects;

// retention counts from this day
public record RemoveExpiredFlightsCommand(LocalDate today) {

    public RemoveExpiredFlightsCommand {
        Objects.requireNonNull(today, "today must not be null");
    }
}
