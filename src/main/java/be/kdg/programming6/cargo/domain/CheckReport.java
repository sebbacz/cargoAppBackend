package be.kdg.programming6.cargo.domain;

import java.util.List;


//  outcome of all load checks, shown to the load planner
public record CheckReport(List<CheckResult> results) {

    public CheckReport {
        // what the load planner was shown cannot change afterwards
        results = List.copyOf(results);
    }

    // one failed hard check keeps the load from being declared final
    public boolean allHardChecksPassed() {
        return results.stream()
                .filter(r -> r.kind() == CheckKind.HARD)
                .allMatch(CheckResult::passed);
    }

    // the load planner must confirm these before declaring the load final
    public boolean hasSoftWarnings() {
        return results.stream()
                .anyMatch(r -> r.kind() == CheckKind.SOFT && !r.passed());
    }
}
