package dev.groundnote.service;

import dev.groundnote.ai.NoteStructuringPort;
import dev.groundnote.domain.FieldNote;
import dev.groundnote.domain.ProcessingStatus;
import dev.groundnote.domain.SyncState;
import dev.groundnote.dto.CreateNoteRequest;
import dev.groundnote.dto.NoteResponse;
import dev.groundnote.dto.StructuredNoteResult;
import dev.groundnote.exception.DuplicateClientIdException;
import dev.groundnote.messaging.NoteProcessingCoordinator;
import dev.groundnote.messaging.NoteProcessingMessage;
import dev.groundnote.repository.FieldNoteRepository;
import dev.groundnote.security.SecurityUtils;
import dev.groundnote.service.media.MediaStoragePort;
import dev.groundnote.service.media.MediaValidationService;
import dev.groundnote.service.media.VirusScanPort;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.Instant;

@Service
public class CaptureOrchestrationService {

    private final FieldNoteRepository repository;
    private final FieldNoteService noteService;
    private final NoteStructuringPort structuringPort;
    private final MediaStoragePort mediaStorage;
    private final MediaValidationService mediaValidation;
    private final VirusScanPort virusScanPort;
    private final NoteProcessingCoordinator processingCoordinator;

    public CaptureOrchestrationService(
            FieldNoteRepository repository,
            FieldNoteService noteService,
            NoteStructuringPort structuringPort,
            MediaStoragePort mediaStorage,
            MediaValidationService mediaValidation,
            VirusScanPort virusScanPort,
            NoteProcessingCoordinator processingCoordinator
    ) {
        this.repository = repository;
        this.noteService = noteService;
        this.structuringPort = structuringPort;
        this.mediaStorage = mediaStorage;
        this.mediaValidation = mediaValidation;
        this.virusScanPort = virusScanPort;
        this.processingCoordinator = processingCoordinator;
    }

    @Transactional
    public NoteResponse captureFromText(CreateNoteRequest request) {
        return noteService.createNote(request);
    }

    @Transactional
    public NoteResponse captureFromImage(
            String clientId,
            String supplementalText,
            String locationLabel,
            Double latitude,
            Double longitude,
            MultipartFile image,
            Instant capturedAt
    ) throws IOException {
        mediaValidation.validate(image);
        virusScanPort.scan(image);
        ensureUniqueClientId(clientId);

        MediaStoragePort.StoredMedia stored = mediaStorage.store(image);
        FieldNote note = createQueuedStub(
                clientId,
                supplementalText != null && !supplementalText.isBlank() ? supplementalText : "[Image capture pending structuring]",
                locationLabel,
                latitude,
                longitude,
                capturedAt,
                stored
        );
        repository.save(note);

        processingCoordinator.enqueue(new NoteProcessingMessage(
                note.getId(),
                clientId,
                "IMAGE",
                supplementalText,
                locationLabel,
                latitude,
                longitude
        ));
        return NoteResponse.from(note);
    }

    @Transactional
    public NoteResponse captureFromAudio(
            String clientId,
            String locationLabel,
            Double latitude,
            Double longitude,
            MultipartFile audio,
            Instant capturedAt
    ) throws IOException {
        mediaValidation.validate(audio);
        virusScanPort.scan(audio);
        ensureUniqueClientId(clientId);

        MediaStoragePort.StoredMedia stored = mediaStorage.store(audio);
        FieldNote note = createQueuedStub(
                clientId,
                "[Voice capture queued for transcription]",
                locationLabel,
                latitude,
                longitude,
                capturedAt,
                stored
        );
        repository.save(note);

        processingCoordinator.enqueue(new NoteProcessingMessage(
                note.getId(),
                clientId,
                "AUDIO",
                null,
                locationLabel,
                latitude,
                longitude
        ));
        return NoteResponse.from(note);
    }

    public StructuredNoteResult previewStructure(String rawText, String locationLabel) {
        return structuringPort.structureFromText(rawText, locationLabel);
    }

    public StructuredNoteResult previewStructureFromImage(
            Resource image,
            String mimeType,
            String supplementalText,
            String locationLabel
    ) {
        return structuringPort.structureFromImage(image, mimeType, supplementalText, locationLabel);
    }

    private FieldNote createQueuedStub(
            String clientId,
            String rawText,
            String locationLabel,
            Double latitude,
            Double longitude,
            Instant capturedAt,
            MediaStoragePort.StoredMedia stored
    ) {
        FieldNote note = new FieldNote();
        note.setClientId(clientId);
        note.setTitle("Processing…");
        note.setRawText(rawText);
        note.setSummary("Queued for AI structuring");
        note.setLocationLabel(locationLabel);
        note.setLatitude(latitude);
        note.setLongitude(longitude);
        note.setMediaObjectKey(stored.objectKey());
        note.setMediaUrl(stored.publicUrl());
        note.setMediaType(stored.contentType());
        note.setCapturedAt(capturedAt != null ? capturedAt : Instant.now());
        note.setSyncState(SyncState.PENDING);
        note.setProcessingStatus(ProcessingStatus.QUEUED);
        note.setAiStructured(false);
        SecurityUtils.currentUser().ifPresent(user -> note.setCreatedBy(user.getId()));
        return note;
    }

    private void ensureUniqueClientId(String clientId) {
        if (repository.existsByClientId(clientId)) {
            throw new DuplicateClientIdException(clientId);
        }
    }
}
