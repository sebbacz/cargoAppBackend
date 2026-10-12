package be.kdg.programming6.simulation.adapter.out;

import be.kdg.programming6.simulation.adapter.config.SimulationRabbitTopology;
import be.kdg.programming6.simulation.domain.SsmRecord;
import be.kdg.programming6.simulation.port.out.SsmPublisherPort;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import java.time.DayOfWeek;
import java.util.List;

@Component
class SsmRabbitPublisherAdapter implements SsmPublisherPort {

    private final RabbitTemplate rabbitTemplate;

    SsmRabbitPublisherAdapter(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    @Override
    public void publish(SsmRecord record) {
        SsmAmqpPayload payload = new SsmAmqpPayload(
                record.flightNumber(),
                record.departureAirport(),
                record.arrivalAirport(),
                record.periodStart().toString(),
                record.periodEnd().toString(),
                record.operatingDays().stream().map(DayOfWeek::name).sorted().toList(),
                record.scheduledDepartureTime().toString(),
                record.scheduledArrivalTime().toString(),
                record.aircraftRegistration()
        );
        rabbitTemplate.convertAndSend(
                SimulationRabbitTopology.EXCHANGE,
                SimulationRabbitTopology.SSM_ROUTING_KEY,
                payload
        );
    }

    private record SsmAmqpPayload(
            String flightNumber,
            String departureAirport,
            String arrivalAirport,
            String periodStart,
            String periodEnd,
            List<String> operatingDays,
            String scheduledDepartureTime,
            String scheduledArrivalTime,
            String aircraftRegistration
    ) {}
}
