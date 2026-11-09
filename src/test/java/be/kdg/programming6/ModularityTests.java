package be.kdg.programming6;

import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModules;

class ModularityTests {

    @Test
    void respectsModuleBoundaries() {
        ApplicationModules.of(Programming6Application.class)
                .verify();
    }
}

