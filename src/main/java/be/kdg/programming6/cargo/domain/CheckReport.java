package be.kdg.programming6.cargo.domain;

import java.util.List;


public record CheckReport(List<CheckResult> results) {

    public CheckReport {
        results = List.copyOf(results);
    }

    public boolean allHardChecksPassed() {
        return results.stream()
                .filter(r -> r.kind() == CheckKind.HARD)
                .allMatch(CheckResult::passed);
    }

    public boolean hasSoftWarnings() {
        return results.stream()
                .anyMatch(r -> r.kind() == CheckKind.SOFT && !r.passed());
    }

    public List<CheckResult> failures() {
        return results.stream().filter(r -> !r.passed()).toList();
    }
}
