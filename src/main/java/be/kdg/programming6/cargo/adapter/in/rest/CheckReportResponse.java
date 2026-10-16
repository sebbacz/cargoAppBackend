package be.kdg.programming6.cargo.adapter.in.rest;

import be.kdg.programming6.cargo.domain.CheckReport;

import java.util.List;

public record CheckReportResponse(
        boolean allHardChecksPassed,
        boolean hasSoftWarnings,
        List<CheckResultResponse> results) {

    public static CheckReportResponse from(CheckReport report) {
        return new CheckReportResponse(
                report.allHardChecksPassed(),
                report.hasSoftWarnings(),
                report.results().stream().map(CheckResultResponse::from).toList());
    }
}
