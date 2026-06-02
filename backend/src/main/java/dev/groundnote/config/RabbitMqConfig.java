package dev.groundnote.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConditionalOnProperty(name = "groundnote.messaging.enabled", havingValue = "true")
public class RabbitMqConfig {

    @Bean
    JacksonJsonMessageConverter jacksonJsonMessageConverter() {
        return new JacksonJsonMessageConverter();
    }

    @Bean
    RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory, JacksonJsonMessageConverter converter) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(converter);
        return template;
    }

    @Bean
    DirectExchange noteExchange(GroundnoteProperties properties) {
        return new DirectExchange(properties.messaging().exchange(), true, false);
    }

    @Bean
    Queue noteProcessingQueue(GroundnoteProperties properties) {
        return QueueBuilder.durable(properties.messaging().queue())
                .withArgument("x-dead-letter-exchange", "")
                .withArgument("x-dead-letter-routing-key", properties.messaging().dlq())
                .build();
    }

    @Bean
    Queue noteProcessingDlq(GroundnoteProperties properties) {
        return QueueBuilder.durable(properties.messaging().dlq()).build();
    }

    @Bean
    Binding noteProcessingBinding(Queue noteProcessingQueue, DirectExchange noteExchange, GroundnoteProperties properties) {
        return BindingBuilder.bind(noteProcessingQueue).to(noteExchange).with(properties.messaging().routingKey());
    }
}
