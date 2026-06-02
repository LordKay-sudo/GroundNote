package dev.groundnote.messaging;

import dev.groundnote.config.GroundnoteProperties;
import dev.groundnote.service.NoteProcessingService;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Component;

@Component
public class NoteProcessingCoordinator {

    private final GroundnoteProperties properties;
    private final NoteProcessingService processingService;
    private final ObjectProvider<NoteProcessingPublisher> publisher;

    public NoteProcessingCoordinator(
            GroundnoteProperties properties,
            NoteProcessingService processingService,
            ObjectProvider<NoteProcessingPublisher> publisher
    ) {
        this.properties = properties;
        this.processingService = processingService;
        this.publisher = publisher;
    }

    public void enqueue(NoteProcessingMessage message) {
        if (properties.messaging().enabled()) {
            publisher.getObject().publish(message);
            return;
        }
        processingService.process(message);
    }
}
