package dev.groundnote.messaging;

import dev.groundnote.service.NoteProcessingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "groundnote.messaging.enabled", havingValue = "true")
public class NoteProcessingListener {

    private static final Logger log = LoggerFactory.getLogger(NoteProcessingListener.class);

    private final NoteProcessingService processingService;

    public NoteProcessingListener(NoteProcessingService processingService) {
        this.processingService = processingService;
    }

    @RabbitListener(queues = "${groundnote.messaging.queue}")
    public void onMessage(NoteProcessingMessage message) {
        log.info("Processing note job {}", message.noteId());
        processingService.process(message);
    }
}
