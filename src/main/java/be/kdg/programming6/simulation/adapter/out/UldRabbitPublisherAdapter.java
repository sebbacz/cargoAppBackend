package be.kdg.programming6.simulation.adapter.out;

import org.springframework.context.annotation.Profile;
import be.kdg.programming6.simulation.adapter.config.SimulationRabbitTopology;
import be.kdg.programming6.simulation.domain.UldRecord;
import be.kdg.programming6.simulation.port.out.UldPublisherPort;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

// disabled in production
@Profile("!prod")
@Component
class UldRabbitPublisherAdapter implements UldPublisherPort {

    private final RabbitTemplate rabbitTemplate;

    UldRabbitPublisherAdapter(RabbitTemplate simulationRabbitTemplate) {
        this.rabbitTemplate = simulationRabbitTemplate;
    }

    @Override
    public void publish(UldRecord record) {
        UldMessage msg= new UldMessage(
                record.flightNumber(),
                record.scheduledDepartureDate().getDayOfMonth(),
                record.departureAirport(),
                record.uldCode(),
                record.weightKg(),
                record.destination()
        );
        rabbitTemplate.convertAndSend(
                SimulationRabbitTopology.EXCHANGE,
                SimulationRabbitTopology.ULD_ROUTING_KEY,
                msg
        );
    }

    private record UldMessage(
            String flightNumber,
            int dayOfMonth,
            String departureAirport,
            String uldCode,
            double weightKg,
            String destination
    ) {}
}
