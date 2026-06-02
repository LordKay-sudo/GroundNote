package dev.groundnote.messaging;

import dev.groundnote.config.GroundnoteProperties;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "groundnote.messaging.enabled", havingValue = "true")
public class NoteProcessingPublisher {

    private final RabbitTemplate rabbitTemplate;
    private final GroundnoteProperties properties;

    public NoteProcessingPublisher(RabbitTemplate rabbitTemplate, GroundnoteProperties properties) {
        this.rabbitTemplate = rabbitTemplate;
        this.properties = properties;
    }

    public void publish(NoteProcessingMessage message) {
        rabbitTemplate.convertAndSend(
                properties.messaging().exchange(),
                properties.messaging().routingKey(),
                message
        );
    }
}
