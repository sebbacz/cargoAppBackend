package be.kdg.programming6.cargo.adapter.in.rest;

import be.kdg.programming6.cargo.domain.FloorPlan;
import be.kdg.programming6.cargo.domain.Position;

import java.util.List;

// deck layout for the frontend: left/right sides --> per row from nose to tail
public record FloorPlanResponse(
        String aircraftType,
        List<String> nose,
        List<String> rightSide,
        List<String> leftSide,
        List<String> tail,
        String cargoDoor) {

    public static FloorPlanResponse from(FloorPlan plan) {
        return new FloorPlanResponse(
                plan.getAircraftType(),
                plan.getPositions().stream().filter(Position::isNose).map(Position::code).toList(),
                plan.getRightSideOrder().stream().map(Position::code).toList(),
                plan.getLeftSideOrder().stream().map(Position::code).toList(),
                plan.getPositions().stream().filter(Position::isTail).map(Position::code).toList(),
                plan.getCargoDoorPosition().code());
    }
}
