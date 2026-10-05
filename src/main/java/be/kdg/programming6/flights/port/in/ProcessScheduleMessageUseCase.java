package be.kdg.programming6.flights.port.in;

import java.util.List;

// duplicate records must not create duplicate flights or FLMs
public interface ProcessScheduleMessageUseCase {
    void process(List<ScheduleRecord> records);
}
