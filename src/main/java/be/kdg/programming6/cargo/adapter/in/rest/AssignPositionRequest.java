package be.kdg.programming6.cargo.adapter.in.rest;

public record AssignPositionRequest(String uldCode, String position) {

    public AssignPositionRequest {
        if (uldCode == null || uldCode.isBlank()) throw new IllegalArgumentException("uldCode can not be blank");
        if (position == null || position.isBlank()) throw new IllegalArgumentException("position must not be blank");
    }
}
