package be.kdg.programming6.cargo.domain.checks;

import be.kdg.programming6.cargo.domain.CargoPolicy;
import be.kdg.programming6.cargo.domain.CheckKind;
import be.kdg.programming6.cargo.domain.CheckResult;
import be.kdg.programming6.cargo.domain.FlightLoad;
import be.kdg.programming6.cargo.domain.FloorPlan;
import be.kdg.programming6.cargo.domain.Position;
import be.kdg.programming6.cargo.domain.UldCode;
import be.kdg.programming6.cargo.domain.Weight;
import be.kdg.programming6.cargo.domain.WeightUnit;
import be.kdg.programming6.common.AirportCode;
import be.kdg.programming6.common.FlightId;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AllCargoLoadedCheckTest {

    private static final AirportCode ATH = new AirportCode("ATH");

    private final FloorPlan floorPlan = FloorPlan.boeing747400MainDeck();
    private final FlightLoad load = FlightLoad.create(
            new FlightId("HJ221", LocalDate.of(2026, 1, 9), new AirportCode("BRU")), ATH, floorPlan);
    private final AllCargoLoadedCheck check = new AllCargoLoadedCheck();

    @Test
    void aLoadWithNothingBookedShouldPass() {
        // Act
        CheckResult result = run();

        // Assert
        assertTrue(result.passed());
    }

    @Test
    void aLoadWhereEveryBookedUldHasAPositionShouldPass() {
        // Arrange
        book("AKE00001AF");
        book("AKE00002AF");
        load.assignPosition(new UldCode("AKE00001AF"), new Position("CL"), true);
        load.assignPosition(new UldCode("AKE00002AF"), new Position("CR"), true);

        // Act
        CheckResult result = run();

        // Assert
        assertTrue(result.passed());
    }

    @Test
    void aBookedUldWithoutPositionShouldGiveASoftWarning() {
        // Arrange
        book("AKE00001AF");
        book("AKE00002AF");
        load.assignPosition(new UldCode("AKE00001AF"), new Position("CL"), true);

        // Act
        CheckResult result = run();

        // Assert
        assertFalse(result.passed());
        assertEquals(CheckKind.SOFT, result.kind());
        assertTrue(result.reason().contains("AKE00002AF"));
        assertFalse(result.reason().contains("AKE00001AF"));
    }

    private void book(String uld) {
        load.bookUld(new UldCode(uld), new Weight(new BigDecimal("1000"), WeightUnit.KG), ATH);
    }

    private CheckResult run() {
        return check.check(load, floorPlan, ATH, CargoPolicy.defaults());
    }
}
