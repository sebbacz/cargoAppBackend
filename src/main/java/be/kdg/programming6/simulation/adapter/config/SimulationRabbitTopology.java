package be.kdg.programming6.simulation.adapter.config;

import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tools.jackson.databind.json.JsonMapper;

@Configuration
public class SimulationRabbitTopology {

    public static final String EXCHANGE          = "afo";
    public static final String SSM_ROUTING_KEY   = "flights.ssm";
    public static final String ULD_ROUTING_KEY   = "cargo.uld";

    @Bean
    TopicExchange afoExchange() {
        return new TopicExchange(EXCHANGE);
    }


    @Bean
    JacksonJsonMessageConverter simulationMessageConverter(JsonMapper jsonMapper) {
        return new JacksonJsonMessageConverter(jsonMapper);
    }


    @Bean
    RabbitTemplate simulationRabbitTemplate(ConnectionFactory connectionFactory, JacksonJsonMessageConverter simulationMessageConverter) {
        RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setMessageConverter(simulationMessageConverter);
        return rabbitTemplate;
    }
}
