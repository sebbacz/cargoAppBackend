package be.kdg.programming6.flights.port.out;

import be.kdg.programming6.common.events.DomainEvent;

import java.util.List;

public interface FlightHistoryPort {
    // every stored event of every flight, oldest first
    List<DomainEvent> loadAllEvents();
}
