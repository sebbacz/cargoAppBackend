package be.kdg.programming6.simulation.adapter.out;

import org.springframework.context.annotation.Profile;
import be.kdg.programming6.simulation.adapter.config.SimulationRabbitTopology;
import be.kdg.programming6.simulation.domain.SsmRecord;
import be.kdg.programming6.simulation.port.out.SsmPublisherPort;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

// disabled in production
@Profile("!prod")
@Component
class SsmRabbitPublisherAdapter implements SsmPublisherPort {

    private final RabbitTemplate rabbitTemplate;

    SsmRabbitPublisherAdapter(RabbitTemplate simulationRabbitTemplate) {
        this.rabbitTemplate = simulationRabbitTemplate;
    }


    @Override
    public void publish(SsmRecord record) {
        rabbitTemplate.convertAndSend(SimulationRabbitTopology.EXCHANGE, SimulationRabbitTopology.SSM_ROUTING_KEY, record);
    }
}
