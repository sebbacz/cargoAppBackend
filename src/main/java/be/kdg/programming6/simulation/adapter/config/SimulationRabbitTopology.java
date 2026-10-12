package be.kdg.programming6.simulation.adapter.config;

import org.springframework.amqp.core.TopicExchange;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SimulationRabbitTopology {

    public static final String EXCHANGE          = "afo";
    public static final String SSM_ROUTING_KEY   = "flights.ssm";
    public static final String ULD_ROUTING_KEY   = "cargo.uld";

    @Bean
    TopicExchange afoExchange() {
        return new TopicExchange(EXCHANGE);
    }
}
