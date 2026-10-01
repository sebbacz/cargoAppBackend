package be.kdg.programming6.cargo.port.in;

// duplicate ULD codes on the same flight are ignored and logged, not thrown
public interface ProcessUldMessageUseCase {
    void process(UldRecord record);
}
