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

// the six situations of "Offloading a flight to ATH" in the project description
class OffloadingCheckTest {

    private static final AirportCode ATH = new AirportCode("ATH");
    private static final AirportCode FRA = new AirportCode("FRA");

    private final FloorPlan floorPlan = FloorPlan.boeing747400MainDeck();
    private final FlightLoad load = FlightLoad.create(
            new FlightId("HJ221", LocalDate.of(2026, 1, 9), new AirportCode("BRU")), ATH, floorPlan);
    private final OffloadingCheck check = new OffloadingCheck();

    @Test
    void anEmptyLoadShouldPass() {
        // Act
        CheckResult result = run(CargoPolicy.defaults());

        // Assert
        assertTrue(result.passed());
    }

    @Test
    void onTheLeftAUldForAnotherDestinationShouldBlockTheWayToTheDoor() {
        // Arrange - 1. PL blocks ML
        place("AKE00001AF", "ML", ATH);
        place("AKE00002AF", "PL", FRA);

        // Act
        CheckResult result = run(CargoPolicy.defaults());

        // Assert
        assertFalse(result.passed());
    }

    @Test
    void onTheRightTheUldOnRlShouldBlockTheCrossingToTheDoor() {
        // Arrange - 1. MR can reach RR, but RL blocks its route to the door
        place("AKE00001AF", "MR", ATH);
        place("AKE00002AF", "RL", FRA);

        // Act
        CheckResult result = run(CargoPolicy.defaults());

        // Assert
        assertFalse(result.passed());
        assertTrue(result.reason().contains("RL"));
    }

    @Test
    void cargoBehindTheDoorShouldMoveTowardsTheNoseAlongItsOwnSide() {
        // Arrange - 2. unload RR first, then UR; the ULD on UL stays on board
        place("AKE00001AF", "RR", ATH);
        place("AKE00002AF", "UR", ATH);
        place("AKE00003AF", "UL", FRA);

        // Act
        CheckResult result = run(CargoPolicy.defaults());

        // Assert
        assertTrue(result.passed());
    }

    @Test
    void theNoseShouldNeedBothClAndCrClear() {
        // Arrange - 3. CR holds cargo for FRA, B1 cannot manoeuvre even though CL is clear
        place("AKE00001AF", "B1", ATH);
        place("AKE00002AF", "CR", FRA);

        // Act
        CheckResult result = run(CargoPolicy.defaults());

        // Assert
        assertFalse(result.passed());
    }

    @Test
    void afterManoeuvringTheNoseUldShouldChooseOneClearSide() {
        // Arrange - 4. DL blocks the left side, B1 goes along the right
        place("AKE00001AF", "B1", ATH);
        place("AKE00002AF", "DL", FRA);

        // Act
        CheckResult result = run(CargoPolicy.defaults());

        // Assert
        assertTrue(result.passed());
    }

    @Test
    void theNoseShouldBeBlockedWhenBothSidesAreBlocked() {
        // Arrange
        place("AKE00001AF", "A1", ATH);
        place("AKE00002AF", "DL", FRA);
        place("AKE00003AF", "DR", FRA);

        // Act
        CheckResult result = run(CargoPolicy.defaults());

        // Assert
        assertFalse(result.passed());
    }

    @Test
    void theTailShouldNeedBothUlAndUrClear() {
        // Arrange - 5. UL holds cargo for FRA, X cannot manoeuvre even though UR is clear
        place("AKE00001AF", "X", ATH);
        place("AKE00002AF", "UL", FRA);

        // Act
        CheckResult result = run(CargoPolicy.defaults());

        // Assert
        assertFalse(result.passed());
    }

    @Test
    void afterManoeuvringTheTailUldShouldBeAllowedToChooseTheLeftSide() {
        // Arrange - 6. TR blocks the right side, X goes along TL, SL and RL
        place("AKE00001AF", "X", ATH);
        place("AKE00002AF", "TR", FRA);

        // Act
        CheckResult result = run(CargoPolicy.defaults());

        // Assert
        assertTrue(result.passed());
    }

    @Test
    void cargoForTheDestinationShouldNotBlock() {
        // Arrange
        place("AKE00001AF", "ML", ATH);
        place("AKE00002AF", "PL", ATH);
        place("AKE00003AF", "RL", ATH);

        // Act
        CheckResult result = run(CargoPolicy.defaults());

        // Assert
        assertTrue(result.passed());
    }

    @Test
    void cargoForAnotherDestinationShouldNeverBeChecked() {
        // Arrange
        place("AKE00001AF", "ML", FRA);
        place("AKE00002AF", "PL", FRA);

        // Act
        CheckResult result = run(CargoPolicy.defaults());

        // Assert
        assertTrue(result.passed());
    }

    @Test
    void theCheckShouldBeHardByDefault() {
        // Arrange
        place("AKE00001AF", "ML", ATH);
        place("AKE00002AF", "PL", FRA);

        // Act
        CheckResult result = run(CargoPolicy.defaults());

        // Assert
        assertEquals(CheckKind.HARD, result.kind());
    }

    @Test
    void theCheckShouldBeSoftWhenThePolicySaysSo() {
        // Arrange
        place("AKE00001AF", "ML", ATH);
        place("AKE00002AF", "PL", FRA);

        // Act
        CheckResult result = run(new CargoPolicy(new BigDecimal("10"), CheckKind.SOFT));

        // Assert
        assertEquals(CheckKind.SOFT, result.kind());
        assertFalse(result.passed());
    }

    private void place(String uld, String position, AirportCode destination) {
        load.bookUld(new UldCode(uld), new Weight(new BigDecimal("1000"), WeightUnit.KG), destination);
        load.assignPosition(new UldCode(uld), new Position(position), true);
    }

    private CheckResult run(CargoPolicy policy) {
        return check.check(load, floorPlan, ATH, policy);
    }
}
