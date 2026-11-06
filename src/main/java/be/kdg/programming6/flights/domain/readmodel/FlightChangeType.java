package be.kdg.programming6.flights.domain.readmodel;

// what a flight event changes in the flight overview
public enum FlightChangeType {
    ETD_CHANGED,
    ETA_CHANGED,
    LOAD_FINALISED,
    DEPARTED,
    LANDED,
    REMOVED
}
