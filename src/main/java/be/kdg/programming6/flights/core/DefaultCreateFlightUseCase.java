package be.kdg.programming6.flights.core;

import be.kdg.programming6.flights.port.in.CreateFlightCommand;
import be.kdg.programming6.flights.port.in.CreateFlightUseCase;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// schedules a single flight and notifies partners via FLM
@Service
class DefaultCreateFlightUseCase implements CreateFlightUseCase {

    private final FlightCreator flightCreator;

    DefaultCreateFlightUseCase(FlightCreator flightCreator) {
        this.flightCreator = flightCreator;
    }

    @Override
    @Transactional
    public boolean createIfAbsent(CreateFlightCommand command) {
        return flightCreator.createIfAbsent(command);
    }
}
