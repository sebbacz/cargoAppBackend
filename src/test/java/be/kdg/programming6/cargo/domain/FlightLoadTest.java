package be.kdg.programming6.cargo.domain;

import be.kdg.programming6.cargo.domain.exception.LoadAlreadyFinalisedException;
import be.kdg.programming6.cargo.domain.exception.UldAlreadyBookedException;
import be.kdg.programming6.common.AirportCode;
import be.kdg.programming6.common.FlightId;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertThrows;

class FlightLoadTest {

    private static final AirportCode ATH = new AirportCode("ATH");
    private static final Weight WEIGHT = new Weight(new BigDecimal("1000"), WeightUnit.KG);

    // a final load that already carries one ULD
    private final FlightLoad load = FlightLoad.restore(
            new FlightId("HJ221", LocalDate.of(2026, 1, 9), new AirportCode("BRU")), ATH,
            FloorPlan.boeing747400MainDeck(),
            List.of(new UldBooking(new UldCode("AKE00001AF"), WEIGHT, ATH)), true);

    @Test
    void aResentUldAfterFinalShouldBeADuplicate() {
        assertThrows(UldAlreadyBookedException.class, () -> load.bookUld(new UldCode("AKE00001AF"), WEIGHT, ATH));
    }

    @Test
    void aNewUldAfterFinalShouldBeRefused() {
        assertThrows(LoadAlreadyFinalisedException.class, () -> load.bookUld(new UldCode("AKE00002AF"), WEIGHT, ATH));
    }
}
