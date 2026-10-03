package be.kdg.programming6.cargo.core;

import be.kdg.programming6.cargo.domain.exception.UldAlreadyBookedException;
import be.kdg.programming6.cargo.port.in.BookUldCommand;
import be.kdg.programming6.cargo.port.in.BookUldUseCase;
import be.kdg.programming6.cargo.port.in.ProcessUldMessageUseCase;
import be.kdg.programming6.cargo.port.in.UldRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;


@Service
class DefaultProcessUldMessageUseCase implements ProcessUldMessageUseCase {

    private static final Logger logger = LoggerFactory.getLogger(DefaultProcessUldMessageUseCase.class);

    private final BookUldUseCase bookUldUseCase;

    DefaultProcessUldMessageUseCase(BookUldUseCase bookUldUseCase) {
        this.bookUldUseCase = bookUldUseCase;
    }

    // Accepts an incoming ULD booking from the cargo system and records it on the flight manifest
    // duplicate bookings for the same ULD on the same flight are silently discarded
    @Override
    public void process(UldRecord record) {
        try {
            bookUldUseCase.book(new BookUldCommand(
                    record.flightId(),
                    record.uldCode(),
                    record.weight(),
                    record.destination()
            ));
        } catch (UldAlreadyBookedException e) {
            logger.warn("Duplicate ULD message ignored: {}", e.getMessage());
        }
    }
}
