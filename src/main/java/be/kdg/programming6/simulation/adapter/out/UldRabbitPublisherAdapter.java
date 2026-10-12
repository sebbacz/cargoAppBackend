package be.kdg.programming6.simulation.adapter.out;

import be.kdg.programming6.simulation.adapter.config.SimulationRabbitTopology;
import be.kdg.programming6.simulation.domain.UldRecord;
import be.kdg.programming6.simulation.port.out.UldPublisherPort;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
class UldRabbitPublisherAdapter implements UldPublisherPort {

    private final RabbitTemplate rabbitTemplate;

    UldRabbitPublisherAdapter(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    @Override
    public void publish(UldRecord record) {
        UldAmqpPayload payload = new UldAmqpPayload(
                record.flightNumber(),
                record.scheduledDepartureDate().toString(),
                record.departureAirport(),
                record.uldCode(),
                record.weightKg(),
                record.destination()
        );
        rabbitTemplate.convertAndSend(
                SimulationRabbitTopology.EXCHANGE,
                SimulationRabbitTopology.ULD_ROUTING_KEY,
                payload
        );
    }

    private record UldAmqpPayload(
            String flightNumber,
            String scheduledDepartureDate,
            String departureAirport,
            String uldCode,
            double weightKg,
            String destination
    ) {}
}
