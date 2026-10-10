package be.kdg.programming6.cargo.core;

import be.kdg.programming6.cargo.port.in.BookUldCommand;
import be.kdg.programming6.cargo.port.in.BookUldUseCase;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Records a ULD onto the flight's cargo, rejected if the same ULD is already booked or the load has been declared final
@Service
class DefaultBookUldUseCase implements BookUldUseCase {

    private final UldBooker uldBooker;

    DefaultBookUldUseCase(UldBooker uldBooker) {
        this.uldBooker = uldBooker;
    }

    @Override
    @Transactional
    public void book(BookUldCommand command) {
        uldBooker.book(command);
    }
}
