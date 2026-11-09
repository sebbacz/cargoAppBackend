package be.kdg.programming6.flights.domain;

import be.kdg.programming6.common.AirportCode;
import be.kdg.programming6.common.FlightId;
import be.kdg.programming6.common.events.DomainEvent;
import be.kdg.programming6.flights.domain.events.DelayChangedEvent;
import be.kdg.programming6.flights.domain.events.ETAChangedEvent;
import be.kdg.programming6.flights.domain.events.ETDChangedEvent;
import be.kdg.programming6.flights.domain.exception.ActualTimeToleranceExceededException;
import be.kdg.programming6.flights.domain.exception.ArrivalBeforeDepartureException;
import be.kdg.programming6.flights.domain.exception.InvalidFlightStateException;
import be.kdg.programming6.flights.domain.exception.LoadNotFinalisedException;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FlightTest {

    private static final Duration TOLERANCE = Duration.ofMinutes(5);
    private static final DelayCode CODE = new DelayCode("93");


    private final OffsetDateTime std = OffsetDateTime.now(ZoneOffset.UTC).minusHours(3).truncatedTo(ChronoUnit.MINUTES);
    private final OffsetDateTime sta = std.plusHours(2);

    // estimated times

    @Test
    void withoutDelaysTheEstimatesShouldEqualTheSchedule() {
        // Arrange
        Flight flight = scheduledFlight();

        // Act & Assert
        assertEquals(std, flight.calculateETD());
        assertEquals(sta, flight.calculateETA());
    }

    @Test
    void aDepartureDelayShouldShiftBothEstimates() {
        // Arrange
        Flight flight = scheduledFlight();

        // Act
        flight.registerDepartureDelay(CODE, 25, "late inbound aircraft");

        // Assert
        assertEquals(std.plusMinutes(25), flight.calculateETD());
        assertEquals(sta.plusMinutes(25), flight.calculateETA());
    }

    @Test
    void anArrivalDelayShouldShiftOnlyTheArrival() {
        // Arrange
        Flight flight = scheduledFlight();

        // Act
        flight.registerArrivalDelay(CODE, 10, "holding over destination");

        // Assert
        assertEquals(std, flight.calculateETD());
        assertEquals(sta.plusMinutes(10), flight.calculateETA());
    }

    @Test
    void allDelaysShouldAddUp() {
        // Arrange
        Flight flight = scheduledFlight();

        // Act
        flight.registerDepartureDelay(CODE, 20, "late inbound aircraft");
        flight.registerDepartureDelay(CODE, 15, "cargo late");
        flight.registerArrivalDelay(CODE, 10, "holding over destination");

        // Assert
        assertEquals(std.plusMinutes(35), flight.calculateETD());
        assertEquals(sta.plusMinutes(45), flight.calculateETA());
    }

    @Test
    void changingADelayShouldChangeTheEstimates() {
        // Arrange
        Flight flight = scheduledFlight();
        Delay delay = flight.registerDepartureDelay(CODE, 20, "late inbound aircraft");

        // Act
        flight.changeDelay(delay.getId(), CODE, 40, "very late inbound aircraft");

        // Assert
        assertEquals(std.plusMinutes(40), flight.calculateETD());
        assertEquals(sta.plusMinutes(40), flight.calculateETA());
    }

    @Test
    void changingOnlyTheDescriptionShouldAnnounceNoNewEstimate() {
        // Arrange
        Flight flight = scheduledFlight();
        Delay delay = flight.registerDepartureDelay(CODE, 20, "late inbound aircraft");
        flight.clearDomainEvents();

        // Act
        flight.changeDelay(delay.getId(), CODE, 20, "late inbound aircraft from ATH");

        // Assert
        List<DomainEvent> events = flight.getDomainEvents();
        assertEquals(1, events.size());
        assertInstanceOf(DelayChangedEvent.class, events.getFirst());
    }

    @Test
    void removingTheLastDelayShouldReturnToTheSchedule() {
        // Arrange
        Flight flight = scheduledFlight();
        Delay delay = flight.registerDepartureDelay(CODE, 20, "late inbound aircraft");

        // Act
        flight.removeDelay(delay.getId());

        // Assert
        assertEquals(std, flight.calculateETD());
        assertEquals(sta, flight.calculateETA());
    }

    // delay limits

    @Test
    void aDelayOfOneMinuteShouldBeAllowed() {
        Flight flight = scheduledFlight();

        assertDoesNotThrow(() -> flight.registerDepartureDelay(CODE, 1, "short"));
    }

    @Test
    void aDelayOfTwelveHoursShouldBeAllowed() {
        Flight flight = scheduledFlight();

        assertDoesNotThrow(() -> flight.registerDepartureDelay(CODE, 720, "long"));
    }

    @Test
    void aDelayOfZeroMinutesShouldBeRefused() {
        Flight flight = scheduledFlight();

        assertThrows(IllegalArgumentException.class, () -> flight.registerDepartureDelay(CODE, 0, "none"));
    }

    @Test
    void aDelayOverTwelveHoursShouldBeRefused() {
        Flight flight = scheduledFlight();

        assertThrows(IllegalArgumentException.class, () -> flight.registerDepartureDelay(CODE, 721, "rescheduled"));
    }

    @Test
    void aDelayWithoutDescriptionShouldBeRefused() {
        Flight flight = scheduledFlight();

        assertThrows(IllegalArgumentException.class, () -> flight.registerDepartureDelay(CODE, 10, " "));
    }

    // delays per state

    @Test
    void afterDepartureADepartureDelayShouldBeRefused() {
        // Arrange
        Flight flight = scheduledFlight();
        departed(flight, std);

        // Act & Assert
        assertThrows(InvalidFlightStateException.class, () -> flight.registerDepartureDelay(CODE, 10, "too late"));
    }

    @Test
    void afterDepartureADepartureDelayShouldNotChangeOrBeRemoved() {
        // Arrange
        Flight flight = scheduledFlight();
        Delay departureDelay = flight.registerDepartureDelay(CODE, 10, "late inbound aircraft");
        departed(flight, std.plusMinutes(10));

        // Act & Assert
        assertThrows(InvalidFlightStateException.class, () -> flight.changeDelay(departureDelay.getId(), CODE, 20, "too late"));
        assertThrows(InvalidFlightStateException.class, () -> flight.removeDelay(departureDelay.getId()));
    }

    @Test
    void afterDepartureAnArrivalDelayShouldStillBeAllowed() {
        // Arrange
        Flight flight = scheduledFlight();
        departed(flight, std);

        // Act & Assert
        assertDoesNotThrow(() -> flight.registerArrivalDelay(CODE, 10, "holding over destination"));
    }

    @Test
    void afterLandingNoDelayShouldBeAllowed() {
        // Arrange
        Flight flight = scheduledFlight();
        Delay arrivalDelay = flight.registerArrivalDelay(CODE, 10, "holding over destination");
        departed(flight, std);
        flight.recordActualArrival(sta.plusMinutes(10), TOLERANCE);

        // Act & Assert
        assertThrows(InvalidFlightStateException.class, () -> flight.registerArrivalDelay(CODE, 10, "too late"));
        assertThrows(InvalidFlightStateException.class, () -> flight.changeDelay(arrivalDelay.getId(), CODE, 20, "too late"));
        assertThrows(InvalidFlightStateException.class, () -> flight.removeDelay(arrivalDelay.getId()));
    }

    // announcements

    @Test
    void aDepartureDelayShouldAnnounceBothEstimates() {
        // Arrange
        Flight flight = scheduledFlight();
        flight.clearDomainEvents();

        // Act
        flight.registerDepartureDelay(CODE, 25, "late inbound aircraft");

        // Assert
        List<DomainEvent> events = flight.getDomainEvents();
        assertTrue(events.stream().anyMatch(event -> event instanceof ETDChangedEvent));
        assertTrue(events.stream().anyMatch(event -> event instanceof ETAChangedEvent));
    }

    @Test
    void anArrivalDelayShouldAnnounceOnlyTheArrival() {
        // Arrange
        Flight flight = scheduledFlight();
        flight.clearDomainEvents();

        // Act
        flight.registerArrivalDelay(CODE, 10, "holding over destination");

        // Assert
        List<DomainEvent> events = flight.getDomainEvents();
        assertTrue(events.stream().noneMatch(event -> event instanceof ETDChangedEvent));
        assertTrue(events.stream().anyMatch(event -> event instanceof ETAChangedEvent));
    }

    // actual departure

    @Test
    void aFlightShouldNotDepartBeforeItsLoadIsFinal() {
        Flight flight = scheduledFlight();

        assertThrows(LoadNotFinalisedException.class, () -> flight.recordActualDeparture(std, TOLERANCE));
    }

    @Test
    void aDepartureExactlyAtTheToleranceShouldBeAllowed() {
        // Arrange
        Flight flight = finalisedFlight();

        // Act
        flight.recordActualDeparture(std.plus(TOLERANCE), TOLERANCE);

        // Assert
        assertEquals(FlightState.DEPARTED, flight.getState());
    }

    @Test
    void aDepartureLaterThanTheToleranceShouldBeRefusedWithoutADelay() {
        // Arrange
        Flight flight = finalisedFlight();
        OffsetDateTime atd = std.plus(TOLERANCE).plusSeconds(1);

        // Act & Assert
        assertThrows(ActualTimeToleranceExceededException.class, () -> flight.recordActualDeparture(atd, TOLERANCE));
    }

    @Test
    void aDepartureLaterThanTheToleranceShouldBeAllowedWithADelay() {
        // Arrange
        Flight flight = finalisedFlight();
        OffsetDateTime atd = std.plus(TOLERANCE).plusSeconds(1);
        flight.registerDepartureDelay(CODE, 10, "late inbound aircraft");

        // Act
        flight.recordActualDeparture(atd, TOLERANCE);

        // Assert
        assertEquals(atd, flight.getAtd());
    }

    @Test
    void aDepartureEarlierThanPlannedShouldBeAllowed() {
        // Arrange
        Flight flight = finalisedFlight();

        // Act
        flight.recordActualDeparture(std.minusMinutes(30), TOLERANCE);

        // Assert
        assertEquals(FlightState.DEPARTED, flight.getState());
    }

    @Test
    void anActualTimeInTheFutureShouldBeRefused() {
        // Arrange
        Flight flight = finalisedFlight();
        OffsetDateTime future = OffsetDateTime.now(ZoneOffset.UTC).plusMinutes(1);

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> flight.recordActualDeparture(future, Duration.ofDays(1)));
    }

    @Test
    void theDepartureShouldBeRecordedOnlyOnce() {
        // Arrange
        Flight flight = finalisedFlight();
        flight.recordActualDeparture(std, TOLERANCE);

        // Act & Assert
        assertThrows(InvalidFlightStateException.class, () -> flight.recordActualDeparture(std, TOLERANCE));
    }

    // actual arrival

    @Test
    void aFlightShouldNotLandBeforeItDeparted() {
        Flight flight = finalisedFlight();

        assertThrows(InvalidFlightStateException.class, () -> flight.recordActualArrival(sta, TOLERANCE));
    }

    @Test
    void actualTimesEnteredInBrusselsTimeShouldBeKeptInUtc() {
        // Arrange
        Flight flight = finalisedFlight();
        ZoneOffset brussels = ZoneOffset.ofHours(1);

        // Act
        flight.recordActualDeparture(std.withOffsetSameInstant(brussels), TOLERANCE);
        flight.recordActualArrival(sta.withOffsetSameInstant(brussels), TOLERANCE);

        // Assert
        assertEquals(std, flight.getAtd());
        assertEquals(sta, flight.getAta());
        assertTrue(IataTelegram.actualDeparture(flight.getId(), "SXBAA", flight.getAtd())
                .endsWith("AD%02d%02d".formatted(std.getHour(), std.getMinute())));
    }

    @Test
    void anArrivalBeforeTheDepartureShouldBeRefused() {
        // Arrange
        Flight flight = scheduledFlight();
        departed(flight, std);

        // Act & Assert
        assertThrows(ArrivalBeforeDepartureException.class, () -> flight.recordActualArrival(std.minusMinutes(1), TOLERANCE));
    }

    @Test
    void anArrivalAtTheDepartureTimeShouldBeRefused() {
        // Arrange
        Flight flight = scheduledFlight();
        departed(flight, std);

        // Act & Assert
        assertThrows(ArrivalBeforeDepartureException.class, () -> flight.recordActualArrival(std, TOLERANCE));
    }

    @Test
    void anArrivalLaterThanTheToleranceShouldBeRefused() {
        // Arrange
        Flight flight = scheduledFlight();
        departed(flight, std);

        // Act & Assert
        assertThrows(ActualTimeToleranceExceededException.class,
                () -> flight.recordActualArrival(sta.plus(TOLERANCE).plusSeconds(1), TOLERANCE));
    }

    @Test
    void anArrivalExactlyAtTheToleranceShouldLand() {
        // Arrange
        Flight flight = scheduledFlight();
        departed(flight, std);

        // Act
        flight.recordActualArrival(sta.plus(TOLERANCE), TOLERANCE);

        // Assert
        assertEquals(FlightState.LANDED, flight.getState());
    }

    // loading window

    @Test
    void aDepartureDelayShouldMoveOnlyTheEndOfTheLoadingWindow() {
        // Arrange
        Flight flight = scheduledFlight();
        flight.registerDepartureDelay(CODE, 25, "late inbound aircraft");

        // Act
        LoadingWindow window = flight.calculateLoadingWindow(Duration.ofHours(12), Duration.ofMinutes(20));

        // Assert
        assertEquals(std.minusHours(12), window.opensAt());
        assertEquals(std.plusMinutes(25).minusMinutes(20), window.closesAt());
    }

    // load finalised

    @Test
    void aRepeatedLoadFinalisedShouldBeIgnored() {
        // Arrange
        Flight flight = scheduledFlight();
        departed(flight, std);
        flight.clearDomainEvents();

        // Act
        flight.markLoadFinalised();

        // Assert
        assertTrue(flight.getDomainEvents().isEmpty());
    }

    // event sourcing

    @Test
    void replayingTheHistoryShouldRebuildTheFlight() {
        // Arrange
        Flight flight = scheduledFlight();
        flight.registerDepartureDelay(CODE, 25, "late inbound aircraft");
        flight.registerArrivalDelay(CODE, 10, "holding over destination");
        flight.markLoadFinalised();

        // Act
        Flight replayed = Flight.replay(flight.getDomainEvents());

        // Assert
        assertEquals(flight.calculateETD(), replayed.calculateETD());
        assertEquals(flight.calculateETA(), replayed.calculateETA());
        assertTrue(replayed.isLoadFinalised());
        assertEquals(FlightState.SCHEDULED, replayed.getState());
    }

    private Flight scheduledFlight() {
        return Flight.schedule(new FlightId("HJ221", std.toLocalDate(), new AirportCode("BRU")),
                std, sta, new AirportCode("ATH"), "SXBAA");
    }

    private Flight finalisedFlight() {
        Flight flight = scheduledFlight();
        flight.markLoadFinalised();
        return flight;
    }

    private void departed(Flight flight, OffsetDateTime atd) {
        flight.markLoadFinalised();
        flight.recordActualDeparture(atd, TOLERANCE);
    }
}
