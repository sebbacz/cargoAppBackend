package be.kdg.programming6.cargo.domain.exception;

import be.kdg.programming6.cargo.domain.CheckReport;

public class HardCheckFailedException extends RuntimeException {

    private final CheckReport report;

    public HardCheckFailedException(CheckReport report) {
        super("Load cannot be declared final: one or more hard checks failed");
        this.report = report;
    }

    public CheckReport getReport() {
        return report;
    }
}
