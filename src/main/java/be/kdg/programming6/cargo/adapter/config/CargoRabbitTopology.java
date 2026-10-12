package be.kdg.programming6.cargo.adapter.config;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CargoRabbitTopology {

    public static final String EXCHANGE  = "cargo.events";
    public static final String CPM       = "cargo.cpm";

    public static final String QUEUE              = "afo.cargo.uld";
    private static final String ULD_ROUTING_KEY   = "cargo.uld";
    private static final String DEAD_LETTER_EXCHANGE = "afo.cargo.uld.dlx";
    private static final String DEAD_LETTER_QUEUE = QUEUE + ".dlq";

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
        return BindingBuilder.bind(cargoUldQueue()).to(new TopicExchange("afo")).with(ULD_ROUTING_KEY);
    }

    @Bean
    Binding cargoUldDeadLetterBinding() {
        return BindingBuilder.bind(cargoUldDeadLetterQueue()).to(cargoUldDeadLetterExchange());
    }
}
