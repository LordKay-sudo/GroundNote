package dev.groundnote.api;

import dev.groundnote.dto.CreateNoteRequest;
import dev.groundnote.dto.NoteResponse;
import dev.groundnote.dto.StructureTextRequest;
import dev.groundnote.dto.StructuredNoteResult;
import dev.groundnote.service.CaptureOrchestrationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.Instant;

@RestController
@RequestMapping("/api/v1/ai")
@Tag(name = "AI")
public class AiController {

    private final CaptureOrchestrationService captureService;

    public AiController(CaptureOrchestrationService captureService) {
        this.captureService = captureService;
    }

    @PostMapping("/structure")
    @Operation(summary = "Preview structured fields without persisting")
    public StructuredNoteResult structurePreview(@Valid @RequestBody StructureTextRequest request) {
        return captureService.previewStructure(request.rawText(), request.locationLabel());
    }

    @PostMapping(value = "/capture/text", consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public NoteResponse captureText(@Valid @RequestBody CreateNoteRequest request) {
        return captureService.captureFromText(request);
    }

    @PostMapping(value = "/capture/image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Multimodal capture: image + optional caption")
    public NoteResponse captureImage(
            @RequestParam String clientId,
            @RequestPart MultipartFile image,
            @RequestParam(required = false) String supplementalText,
            @RequestParam(required = false) String locationLabel,
            @RequestParam(required = false) Double latitude,
            @RequestParam(required = false) Double longitude,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant capturedAt
    ) throws IOException {
        return captureService.captureFromImage(
                clientId, supplementalText, locationLabel, latitude, longitude, image, capturedAt
        );
    }

    @PostMapping(value = "/capture/audio", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Voice capture: transcribe (openai profile) then structure")
    public NoteResponse captureAudio(
            @RequestParam String clientId,
            @RequestPart MultipartFile audio,
            @RequestParam(required = false) String locationLabel,
            @RequestParam(required = false) Double latitude,
            @RequestParam(required = false) Double longitude,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant capturedAt
    ) throws IOException {
        return captureService.captureFromAudio(
                clientId, locationLabel, latitude, longitude, audio, capturedAt
        );
    }
}
