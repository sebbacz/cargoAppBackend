package be.kdg.programming6.cargo.core;

import be.kdg.programming6.cargo.domain.exception.UldAlreadyBookedException;
import be.kdg.programming6.cargo.port.in.BookUldCommand;
import be.kdg.programming6.cargo.port.in.ProcessUldMessageUseCase;
import be.kdg.programming6.cargo.port.in.UldRecord;
import be.kdg.programming6.common.FlightId;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;

// accepts an incoming ULD booking from the cargo system and records it on the flight
// duplicate bookings for the same ULD on the same flight
@Service
class DefaultProcessUldMessageUseCase implements ProcessUldMessageUseCase {

    private static final Logger logger = LoggerFactory.getLogger(DefaultProcessUldMessageUseCase.class);

    private final UldBooker uldBooker;
    private final IataDateResolver iataDateResolver;

    DefaultProcessUldMessageUseCase(UldBooker uldBooker, IataDateResolver iataDateResolver) {
        this.uldBooker = uldBooker;
        this.iataDateResolver = iataDateResolver;
    }

    @Override
    public void process(UldRecord record) {
        // the feed only sends the day of the month, the full date is derived from today
        FlightId flightId = new FlightId(
                record.flightNumber(),
                iataDateResolver.dateOf(record.dayOfMonth(), OffsetDateTime.now(ZoneOffset.UTC)),
                record.departureAirport());
        // booked in its own transaction
        try {
            uldBooker.book(new BookUldCommand(
                    flightId,
                    record.uldCode(),
                    record.weight(),
                    record.destination()
            ));
        } catch (UldAlreadyBookedException e) {

            logger.warn("Duplicate ULD message ignored: {}", e.getMessage());
        }
    }
}
