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

class LateralBalanceCheckTest {

    private static final AirportCode ATH = new AirportCode("ATH");

    private final FloorPlan floorPlan = FloorPlan.boeing747400MainDeck();
    private final FlightLoad load = FlightLoad.create(
            new FlightId("HJ221", LocalDate.of(2026, 1, 9), new AirportCode("BRU")), ATH, floorPlan);
    private final LateralBalanceCheck check = new LateralBalanceCheck();

    @Test
    void anEmptyLoadShouldBeBalanced() {
        // Act
        CheckResult result = run(CargoPolicy.defaults());

        // Assert
        assertTrue(result.passed());
    }

    @Test
    void tenPercentHeavierShouldBeAllowed() {
        // Arrange
        place("AKE00001AF", "CL", 1000, WeightUnit.KG);
        place("AKE00002AF", "CR", 1100, WeightUnit.KG);

        // Act
        CheckResult result = run(CargoPolicy.defaults());

        // Assert
        assertTrue(result.passed());
    }

    @Test
    void justOverTenPercentShouldFailAndNameTheHeavierSide() {
        // Arrange
        place("AKE00001AF", "CL", 1000, WeightUnit.KG);
        place("AKE00002AF", "CR", 1101, WeightUnit.KG);

        // Act
        CheckResult result = run(CargoPolicy.defaults());

        // Assert
        assertFalse(result.passed());
        assertEquals(CheckKind.HARD, result.kind());
        assertTrue(result.reason().contains("1101"));
        assertTrue(result.reason().contains("1000"));
        assertTrue(result.reason().contains("right"));
    }

    @Test
    void theLeftSideShouldAlsoBeReportedAsHeavier() {
        // Arrange
        place("AKE00001AF", "CL", 1101, WeightUnit.KG);
        place("AKE00002AF", "CR", 1000, WeightUnit.KG);

        // Act
        CheckResult result = run(CargoPolicy.defaults());

        // Assert
        assertFalse(result.passed());
        assertTrue(result.reason().contains("left"));
    }

    @Test
    void cargoOnOneSideOnlyShouldFail() {
        // Arrange
        place("AKE00001AF", "CL", 500, WeightUnit.KG);

        // Act
        CheckResult result = run(CargoPolicy.defaults());

        // Assert
        assertFalse(result.passed());
    }

    @Test
    void noseAndTailPositionsShouldCountForNeitherSide() {
        // Arrange
        place("AKE00001AF", "CL", 1000, WeightUnit.KG);
        place("AKE00002AF", "CR", 1000, WeightUnit.KG);
        place("AKE00003AF", "A1", 5000, WeightUnit.KG);
        place("AKE00004AF", "B1", 5000, WeightUnit.KG);
        place("AKE00005AF", "X", 5000, WeightUnit.KG);

        // Act
        CheckResult result = run(CargoPolicy.defaults());

        // Assert
        assertTrue(result.passed());
    }

    @Test
    void poundsJustWithinTheLimitShouldPassAfterConversion() {
        // Arrange - 2425 lb is 1099.96 kg: within ten percent of 1000 kg
        place("AKE00001AF", "CL", 1000, WeightUnit.KG);
        place("AKE00002AF", "CR", 2425, WeightUnit.LB);

        // Act
        CheckResult result = run(CargoPolicy.defaults());

        // Assert
        assertTrue(result.passed());
    }

    @Test
    void poundsJustOverTheLimitShouldFailAfterConversion() {
        // Arrange - 2430 lb is 1102.23 kg: too heavy
        place("AKE00001AF", "CL", 1000, WeightUnit.KG);
        place("AKE00002AF", "CR", 2430, WeightUnit.LB);

        // Act
        CheckResult result = run(CargoPolicy.defaults());

        // Assert
        assertFalse(result.passed());
    }

    @Test
    void aStricterPolicyShouldRefuseTenPercent() {
        // Arrange
        place("AKE00001AF", "CL", 1000, WeightUnit.KG);
        place("AKE00002AF", "CR", 1100, WeightUnit.KG);

        // Act
        CheckResult result = run(new CargoPolicy(new BigDecimal("5"), CheckKind.HARD));

        // Assert
        assertFalse(result.passed());
    }

    @Test
    void unplacedUldsShouldNotCount() {
        // Arrange
        place("AKE00001AF", "CL", 1000, WeightUnit.KG);
        place("AKE00002AF", "CR", 1000, WeightUnit.KG);
        load.bookUld(new UldCode("AKE00003AF"), new Weight(new BigDecimal("9000"), WeightUnit.KG), ATH);

        // Act
        CheckResult result = run(CargoPolicy.defaults());

        // Assert
        assertTrue(result.passed());
    }

    private void place(String uld, String position, int weight, WeightUnit unit) {
        load.bookUld(new UldCode(uld), new Weight(new BigDecimal(weight), unit), ATH);
        load.assignPosition(new UldCode(uld), new Position(position), true);
    }

    private CheckResult run(CargoPolicy policy) {
        return check.check(load, floorPlan, ATH, policy);
    }
}
