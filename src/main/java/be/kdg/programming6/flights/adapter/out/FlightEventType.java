package be.kdg.programming6.flights.adapter.out;

import be.kdg.programming6.common.events.DomainEvent;
import be.kdg.programming6.common.events.FlightCreatedEvent;
import be.kdg.programming6.flights.domain.events.ActualArrivalRecordedEvent;
import be.kdg.programming6.flights.domain.events.ActualDepartureRecordedEvent;
import be.kdg.programming6.flights.domain.events.DelayChangedEvent;
import be.kdg.programming6.flights.domain.events.DelayRegisteredEvent;
import be.kdg.programming6.flights.domain.events.DelayRemovedEvent;
import be.kdg.programming6.flights.domain.events.ETAChangedEvent;
import be.kdg.programming6.flights.domain.events.ETDChangedEvent;
import be.kdg.programming6.flights.domain.events.LoadFinalisedEvent;

import java.util.Arrays;


enum FlightEventType {
    CREATED(FlightCreatedEvent.class, 1),
    DELAY_REGISTERED(DelayRegisteredEvent.class, 1),
    DELAY_CHANGED(DelayChangedEvent.class, 1),
    DELAY_REMOVED(DelayRemovedEvent.class, 1),
    ETD_CHANGED(ETDChangedEvent.class, 1),
    ETA_CHANGED(ETAChangedEvent.class, 1),
    LOAD_FINALISED(LoadFinalisedEvent.class, 1),
    ACTUAL_DEPARTURE(ActualDepartureRecordedEvent.class, 1),
    ACTUAL_ARRIVAL(ActualArrivalRecordedEvent.class, 1);

    private final Class<? extends DomainEvent> eventClass;
    private final int version;

    FlightEventType(Class<? extends DomainEvent> eventClass, int version) {
        this.eventClass = eventClass;
        this.version = version;
    }

    Class<? extends DomainEvent> eventClass() {
        return eventClass;
    }

    int version() {
        return version;
    }

    static FlightEventType of(DomainEvent event) {
        return Arrays.stream(values())
                .filter(type -> type.eventClass.isInstance(event))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown flight event: " + event));
    }
}
