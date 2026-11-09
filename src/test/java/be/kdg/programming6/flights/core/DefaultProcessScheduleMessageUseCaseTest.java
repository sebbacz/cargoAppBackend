package be.kdg.programming6.flights.core;

import be.kdg.programming6.common.AirportCode;
import be.kdg.programming6.common.FlightId;
import be.kdg.programming6.common.events.FlightCreatedEvent;
import be.kdg.programming6.flights.domain.Flight;
import be.kdg.programming6.flights.port.in.ScheduleRecord;
import be.kdg.programming6.flights.port.out.FlightLoadPort;
import be.kdg.programming6.flights.port.out.FlightUpdatePort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

class DefaultProcessScheduleMessageUseCaseTest {

    private static final AirportCode BRU = new AirportCode("BRU");
    private static final AirportCode ATH = new AirportCode("ATH");
    private static final LocalDate MONDAY = LocalDate.of(2026, 1, 5);

    private FlightLoadPort flightLoadPort;
    private FlightUpdatePort flightUpdatePort;
    private DefaultProcessScheduleMessageUseCase useCase;

    @BeforeEach
    void setUp() {
        flightLoadPort = mock(FlightLoadPort.class);
        flightUpdatePort = mock(FlightUpdatePort.class);
        useCase = new DefaultProcessScheduleMessageUseCase(new FlightCreator(flightLoadPort, List.of(flightUpdatePort)));
    }

    @Test
    void aScheduleShouldCreateOneFlightPerOperatingWeekdayInThePeriod() {
        // Arrange
        given(flightLoadPort.existsById(any(FlightId.class))).willReturn(false);

        // Act - Monday 5 January up to and including Monday 19 January 2026
        useCase.process(List.of(schedule(MONDAY, LocalDate.of(2026, 1, 19),
                Set.of(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY), LocalTime.of(6, 45), LocalTime.of(10, 30))));

        // Assert
        List<LocalDate> dates = savedFlights(5).stream().map(flight -> flight.getId().scheduledDepartureDate()).toList();
        assertEquals(List.of(
                LocalDate.of(2026, 1, 5), LocalDate.of(2026, 1, 7),
                LocalDate.of(2026, 1, 12), LocalDate.of(2026, 1, 14),
                LocalDate.of(2026, 1, 19)), dates);
    }

    @Test
    void theScheduledTimesShouldBeUtcOnTheFlightDay() {
        // Arrange
        given(flightLoadPort.existsById(any(FlightId.class))).willReturn(false);

        // Act
        useCase.process(List.of(schedule(MONDAY, MONDAY, Set.of(DayOfWeek.MONDAY), LocalTime.of(6, 45), LocalTime.of(10, 30))));

        // Assert
        Flight flight = savedFlights(1).getFirst();
        assertEquals(OffsetDateTime.of(MONDAY, LocalTime.of(6, 45), ZoneOffset.UTC), flight.getStd());
        assertEquals(OffsetDateTime.of(MONDAY, LocalTime.of(10, 30), ZoneOffset.UTC), flight.getSta());
        assertEquals(ATH, flight.getArrivalAirport());
    }

    @Test
    void anArrivalBeforeTheDepartureTimeShouldLandTheNextDay() {
        // Arrange
        given(flightLoadPort.existsById(any(FlightId.class))).willReturn(false);

        // Act
        useCase.process(List.of(schedule(MONDAY, MONDAY, Set.of(DayOfWeek.MONDAY), LocalTime.of(23, 0), LocalTime.of(2, 15))));

        // Assert
        assertEquals(OffsetDateTime.of(MONDAY.plusDays(1), LocalTime.of(2, 15), ZoneOffset.UTC), savedFlights(1).getFirst().getSta());
    }

    @Test
    void anArrivalAtTheDepartureTimeShouldLandTheNextDay() {
        // Arrange
        given(flightLoadPort.existsById(any(FlightId.class))).willReturn(false);

        // Act
        useCase.process(List.of(schedule(MONDAY, MONDAY, Set.of(DayOfWeek.MONDAY), LocalTime.of(8, 0), LocalTime.of(8, 0))));

        // Assert
        assertEquals(OffsetDateTime.of(MONDAY.plusDays(1), LocalTime.of(8, 0), ZoneOffset.UTC), savedFlights(1).getFirst().getSta());
    }

    @Test
    void everyCreatedFlightShouldAnnounceItselfOnce() {
        // Arrange
        given(flightLoadPort.existsById(any(FlightId.class))).willReturn(false);

        // Act
        useCase.process(List.of(schedule(MONDAY, LocalDate.of(2026, 1, 11),
                Set.of(DayOfWeek.MONDAY, DayOfWeek.FRIDAY), LocalTime.of(6, 45), LocalTime.of(10, 30))));

        // Assert
        for (Flight flight : savedFlights(2)) {
            assertEquals(1, flight.getDomainEvents().size());
            assertInstanceOf(FlightCreatedEvent.class, flight.getDomainEvents().getFirst());
        }
    }

    @Test
    void anExistingFlightShouldNotBeCreatedAgain() {
        // Arrange
        given(flightLoadPort.existsById(any(FlightId.class))).willReturn(true);

        // Act
        useCase.process(List.of(schedule(MONDAY, MONDAY, Set.of(DayOfWeek.MONDAY), LocalTime.of(6, 45), LocalTime.of(10, 30))));

        // Assert
        verify(flightUpdatePort, never()).update(any(Flight.class));
    }

    @Test
    void anExistingFlightShouldBeSkippedButTheOthersStillCreated() {
        // Arrange
        given(flightLoadPort.existsById(any(FlightId.class))).willReturn(false);
        given(flightLoadPort.existsById(new FlightId("HJ221", MONDAY, BRU))).willReturn(true);

        // Act
        useCase.process(List.of(schedule(MONDAY, LocalDate.of(2026, 1, 11),
                Set.of(DayOfWeek.MONDAY, DayOfWeek.FRIDAY), LocalTime.of(6, 45), LocalTime.of(10, 30))));

        // Assert
        assertEquals(new FlightId("HJ221", LocalDate.of(2026, 1, 9), BRU), savedFlights(1).getFirst().getId());
    }

    private ScheduleRecord schedule(LocalDate from, LocalDate to, Set<DayOfWeek> days,
                                    LocalTime departure, LocalTime arrival) {
        return new ScheduleRecord(from, to, days, departure, arrival, "HJ221", BRU, ATH, "SXBAA");
    }

    // the flights handed to the update port, in the order they were saved
    private List<Flight> savedFlights(int expected) {
        ArgumentCaptor<Flight> captor = ArgumentCaptor.forClass(Flight.class);
        verify(flightUpdatePort, times(expected)).update(captor.capture());
        return captor.getAllValues();
    }
}
