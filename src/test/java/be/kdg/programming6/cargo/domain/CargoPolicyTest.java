package be.kdg.programming6.cargo.domain;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CargoPolicyTest {

    @Test
    void zeroAndAHundredPercentShouldBeAllowed() {
        assertDoesNotThrow(() -> new CargoPolicy(BigDecimal.ZERO, CheckKind.HARD));
        assertDoesNotThrow(() -> new CargoPolicy(new BigDecimal("100"), CheckKind.HARD));
    }

    @Test
    void aNegativeDifferenceShouldBeRefused() {
        assertThrows(IllegalArgumentException.class, () -> new CargoPolicy(new BigDecimal("-1"), CheckKind.HARD));
    }

    @Test
    void aDifferenceAboveAHundredPercentShouldBeRefused() {
        assertThrows(IllegalArgumentException.class, () -> new CargoPolicy(new BigDecimal("100.01"), CheckKind.HARD));
    }

    @Test
    void aMissingDifferenceShouldBeRefused() {
        assertThrows(IllegalArgumentException.class, () -> new CargoPolicy(null, CheckKind.HARD));
    }

    @Test
    void aMissingOffloadingCheckKindShouldBeRefused() {
        assertThrows(IllegalArgumentException.class, () -> new CargoPolicy(BigDecimal.TEN, null));
    }
}
