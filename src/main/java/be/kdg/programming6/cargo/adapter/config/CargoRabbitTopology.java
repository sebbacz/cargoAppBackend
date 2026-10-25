package be.kdg.programming6.cargo.adapter.config;

import be.kdg.programming6.common.events.DomainEvent;
import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tools.jackson.databind.json.JsonMapper;

@Configuration
public class CargoRabbitTopology {

    // partners -> shared partner exchange
    public static final String EXCHANGE = "partner-exchange";
    public static final String CPM = "cpm";

    public static final String QUEUE   = "afo.cargo.uld";
    private static final String ULD_ROUTING_KEY  = "cargo.uld";
    private static final String DEAD_LETTER_EXCHANGE = "afo.cargo.uld.dlx";
    private static final String DEAD_LETTER_QUEUE = QUEUE + ".dlq";

    private static final String SIMULATION_EXCHANGE = "afo";

    @Bean
    TopicExchange cargoEventsExchange() {
        return new TopicExchange(EXCHANGE);
    }

    @Bean
    Queue cargoUldQueue() {
        return QueueBuilder.durable(QUEUE).deadLetterExchange(DEAD_LETTER_EXCHANGE).build();
    }

    @Bean
    FanoutExchange cargoUldDeadLetterExchange() {
        return new FanoutExchange(DEAD_LETTER_EXCHANGE);
    }

    @Bean
    Queue cargoUldDeadLetterQueue() {
        return QueueBuilder.durable(DEAD_LETTER_QUEUE).build();
    }

    @Bean
    Binding cargoUldBinding() {
        return BindingBuilder.bind(cargoUldQueue()).to(new TopicExchange(SIMULATION_EXCHANGE)).with(ULD_ROUTING_KEY);
    }

    @Bean
    Binding cargoUldDeadLetterBinding() {
        return BindingBuilder.bind(cargoUldDeadLetterQueue()).to(cargoUldDeadLetterExchange());
    }


    @Bean
    JacksonJsonMessageConverter cargoMessageConverter(JsonMapper jsonMapper) {
        return new JacksonJsonMessageConverter(jsonMapper, DomainEvent.class.getPackageName());
    }


    @Bean
    RabbitTemplate cargoRabbitTemplate(ConnectionFactory connectionFactory, JacksonJsonMessageConverter cargoMessageConverter) {
        RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setMessageConverter(cargoMessageConverter);
        return rabbitTemplate;
    }
}
