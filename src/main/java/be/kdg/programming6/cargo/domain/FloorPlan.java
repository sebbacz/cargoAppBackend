package be.kdg.programming6.cargo.domain;

import java.util.*;


public class FloorPlan {

    // I, N, O, Q omitted to avoid visual ambiguity with numbers
    private static final List<String> ROW_ORDER =
            List.of("C","D","E","F","G","H","J","K","L","M","P","R","S","T","U");

    // cargo door is always at position RL on B747-400F main deck
    private static final Position CARGO_DOOR = new Position("RL");

    private final String aircraftType;
    private final Set<Position> positions;
    private final List<Position> leftSideOrder;
    private final List<Position> rightSideOrder;

    private FloorPlan(String aircraftType, Set<Position> positions,
                      List<Position> leftSideOrder, List<Position> rightSideOrder) {
        this.aircraftType = aircraftType;
        this.positions = Collections.unmodifiableSet(positions);
        this.leftSideOrder = Collections.unmodifiableList(leftSideOrder);
        this.rightSideOrder = Collections.unmodifiableList(rightSideOrder);
    }

    public static FloorPlan boeing747400MainDeck() {
        Set<Position> positions = new LinkedHashSet<>();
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

    public boolean hasPosition(Position position) {
        return positions.contains(position);
    }

    public Position cargoDoorPosition() {
        return CARGO_DOOR;
    }

    //detect whether a through-loaded ULD blocks the offloading route of a local ULD
    public List<Position> routeToDoor(Position from) {
        if (from.isNose()) {
            return List.of(new Position("CL"), new Position("CR"));
        }
        if (from.isTail()) {
            return List.of(new Position("UL"), new Position("UR"));
        }
        return switch (from.side()) {
            case LEFT -> routeAlongSide(leftSideOrder, from, CARGO_DOOR);
            case RIGHT -> {
                Position rr = new Position("RR");
                List<Position> toRR = routeAlongSide(rightSideOrder, from, rr);
                // include RR and then RL (the crossing)
                List<Position> route = new ArrayList<>(toRR);
                if (!route.contains(rr)) route.add(rr);
                route.add(CARGO_DOOR);
                yield Collections.unmodifiableList(route);
            }
            case SINGLE -> List.of();
        };
    }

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
        return Collections.unmodifiableList(route);
    }

    public String aircraftType() { return aircraftType; }
    public Set<Position> positions() { return positions; }
    public List<Position> leftSideOrder() { return leftSideOrder; }
    public List<Position> rightSideOrder() { return rightSideOrder; }
}
