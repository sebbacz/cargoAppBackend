package be.kdg.programming6.cargo.adapter.in.rest;

import be.kdg.programming6.cargo.domain.CheckResult;

public record CheckResultResponse(String name, String kind, boolean passed, String reason) {

    public static CheckResultResponse from(CheckResult result) {
        return new CheckResultResponse(
                result.name(),
                result.kind().name(),
                result.passed(),
                result.reason());
    }
}
