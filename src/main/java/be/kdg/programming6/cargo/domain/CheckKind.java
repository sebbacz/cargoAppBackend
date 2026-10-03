package be.kdg.programming6.cargo.domain;


public enum CheckKind {
    // flight cannot depart with a hard failure
    HARD,
    // warns but allows finalisation
    SOFT
}
