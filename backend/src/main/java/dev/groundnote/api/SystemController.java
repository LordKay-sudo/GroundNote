package dev.groundnote.api;

import dev.groundnote.config.GroundnoteProperties;
import dev.groundnote.dto.HealthResponse;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/system")
public class SystemController {

    private final GroundnoteProperties properties;
    private final ObjectProvider<dev.groundnote.ai.TranscriptionService> transcriptionService;

    public SystemController(
            GroundnoteProperties properties,
            ObjectProvider<dev.groundnote.ai.TranscriptionService> transcriptionService
    ) {
        this.properties = properties;
        this.transcriptionService = transcriptionService;
    }

    @GetMapping("/health")
    public HealthResponse health() {
        return new HealthResponse(
                "UP",
                properties.api().version(),
                properties.ai().provider().name(),
                transcriptionService.getIfAvailable() != null
        );
    }
}
