package be.kdg.programming6.cargo.domain;

import java.util.*;


public class FloorPlan {

    // I, N, O, Q omitted to avoid visual misunterstand
    private static final List<String> ROW_ORDER =
            List.of("C","D","E","F","G","H","J","K","L","M","P","R","S","T","U");

    // cargo door is always at position RL on B747-400F main deck
    private static final Position CARGO_DOOR = new Position("RL");

    private final String aircraftType;
    private final List<Position> positions;
    private final List<Position> leftSideOrder;
    private final List<Position> rightSideOrder;

    // a floor plan never changes once built, so its collections are read-only
    private FloorPlan(String aircraftType, List<Position> positions,
                      List<Position> leftSideOrder, List<Position> rightSideOrder) {
        this.aircraftType = aircraftType;
        this.positions = List.copyOf(positions);
        this.leftSideOrder = List.copyOf(leftSideOrder);
        this.rightSideOrder = List.copyOf(rightSideOrder);
    }

    // the only aircraft  nose A1, A2, B1, n rows C to U left and right, tailf X
    public static FloorPlan boeing747400MainDeck() {
        List<Position> positions = new ArrayList<>();
        positions.add(new Position("A1"));
        positions.add(new Position("A2"));
        positions.add(new Position("B1"));

        List<Position> left = new ArrayList<>();
        List<Position> right = new ArrayList<>();
        for (String row : ROW_ORDER) {
            Position l = new Position(row + "L");
            Position r = new Position(row + "R");
            positions.add(l);
            positions.add(r);
            left.add(l);
            right.add(r);
        }
        positions.add(new Position("X"));

        return new FloorPlan("B747-400F", positions, left, right);
    }

    // load planners choose positions from the floor plan
    public boolean hasPosition(Position position) {
        return positions.contains(position);
    }

    // unloading at the destination goes through this side door
    public Position getCargoDoorPosition() {
        return CARGO_DOOR;
    }

    // the routes a ULD can take to the door: unloading needs only one of them to be clear
    public List<List<Position>> routesToDoor(Position from) {
        if (from.isNose()) {
            return routesViaBothSides(new Position("CL"), new Position("CR"));
        }
        if (from.isTail()) {
            return routesViaBothSides(new Position("UL"), new Position("UR"));
        }
        return switch (from.side()) {
            case LEFT -> List.of(leftRoute(from));
            case RIGHT -> List.of(rightRoute(from));
            case SINGLE -> List.of(List.of());
        };
    }

    // nose and tail need both positions of the nearest row clear, then the ULD picks a side
    private List<List<Position>> routesViaBothSides(Position left, Position right) {
        List<Position> manoeuvre = List.of(left, right);
        return List.of(join(manoeuvre, leftRoute(left)), join(manoeuvre, rightRoute(right)));
    }

    // the left side runs straight to the door at RL
    private List<Position> leftRoute(Position from) {
        return routeAlongSide(leftSideOrder, from, CARGO_DOOR);
    }

    // the right side runs to RR and then crosses to RL
    private List<Position> rightRoute(Position from) {
        return join(routeAlongSide(rightSideOrder, from, new Position("RR")), List.of(CARGO_DOOR));
    }

    // glues two parts of a route together, in order
    private static List<Position> join(List<Position> first, List<Position> second) {
        List<Position> route = new ArrayList<>(first);
        route.addAll(second);
        return List.copyOf(route);
    }

    // the positions a ULD passes on its own side, towards the nose or the tail, up to and including the target
    private List<Position> routeAlongSide(List<Position> ordered, Position from, Position to) {
        int fromIdx = ordered.indexOf(from);
        int toIdx = ordered.indexOf(to);
        if (fromIdx == -1 || toIdx == -1) return List.of();

        List<Position> route = new ArrayList<>();
        if (fromIdx < toIdx) {
            for (int i = fromIdx + 1; i <= toIdx; i++) route.add(ordered.get(i));
        } else {
            for (int i = fromIdx - 1; i >= toIdx; i--) route.add(ordered.get(i));
        }
        return List.copyOf(route);
    }

    // read by the persistence adapter and the floor plan response for the deck drawing
    public String getAircraftType() {
        return aircraftType;
    }
    public List<Position> getPositions() {
        return positions;
    }
    public List<Position> getLeftSideOrder() { return leftSideOrder; }
    public List<Position> getRightSideOrder() { return rightSideOrder; }



}
