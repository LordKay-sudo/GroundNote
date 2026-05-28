package dev.groundnote.service;

import dev.groundnote.ai.NoteStructuringPort;
import dev.groundnote.ai.TranscriptionService;
import dev.groundnote.domain.FieldNote;
import dev.groundnote.domain.SyncState;
import dev.groundnote.dto.CreateNoteRequest;
import dev.groundnote.dto.NoteResponse;
import dev.groundnote.dto.StructuredNoteResult;
import dev.groundnote.exception.DuplicateClientIdException;
import dev.groundnote.repository.FieldNoteRepository;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.Instant;
import java.util.UUID;

@Service
public class CaptureOrchestrationService {

    private final FieldNoteRepository repository;
    private final FieldNoteService noteService;
    private final NoteStructuringPort structuringPort;
    private final MediaStorageService mediaStorage;
    private final ObjectProvider<TranscriptionService> transcriptionService;

    public CaptureOrchestrationService(
            FieldNoteRepository repository,
            FieldNoteService noteService,
            NoteStructuringPort structuringPort,
            MediaStorageService mediaStorage,
            ObjectProvider<TranscriptionService> transcriptionService
    ) {
        this.repository = repository;
        this.noteService = noteService;
        this.structuringPort = structuringPort;
        this.mediaStorage = mediaStorage;
        this.transcriptionService = transcriptionService;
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
        ensureUniqueClientId(clientId);
        MediaStorageService.StoredMedia stored = mediaStorage.store(image);

        StructuredNoteResult structured = structuringPort.structureFromImage(
                image.getResource(),
                image.getContentType(),
                supplementalText,
                locationLabel
        );

        CreateNoteRequest request = new CreateNoteRequest(
                clientId,
                combineText(supplementalText, structured.summary()),
                locationLabel,
                latitude,
                longitude,
                image.getContentType(),
                capturedAt
        );

        FieldNote note = mapBase(request, structured);
        note.setMediaUrl(stored.publicUrl());
        note.setMediaType(stored.contentType());
        note.setSyncState(SyncState.SYNCED);
        return NoteResponse.from(repository.save(note));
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
        ensureUniqueClientId(clientId);
        MediaStorageService.StoredMedia stored = mediaStorage.store(audio);

        String transcript = transcriptionService.getIfAvailable() != null
                ? transcriptionService.getObject().transcribe(audio.getResource())
                : "[demo] Voice note captured — enable openai profile for transcription.";

        StructuredNoteResult structured = structuringPort.structureFromText(transcript, locationLabel);

        CreateNoteRequest request = new CreateNoteRequest(
                clientId,
                transcript,
                locationLabel,
                latitude,
                longitude,
                audio.getContentType(),
                capturedAt
        );

        FieldNote note = mapBase(request, structured);
        note.setMediaUrl(stored.publicUrl());
        note.setMediaType(stored.contentType());
        note.setSyncState(SyncState.SYNCED);
        return NoteResponse.from(repository.save(note));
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

    private FieldNote mapBase(CreateNoteRequest request, StructuredNoteResult structured) {
        FieldNote note = new FieldNote();
        note.setClientId(request.clientId());
        note.setRawText(request.rawText());
        noteService.applyStructured(note, structured);
        note.setLatitude(request.latitude());
        note.setLongitude(request.longitude());
        note.setCapturedAt(request.capturedAt() != null ? request.capturedAt() : Instant.now());
        note.setAiStructured(true);
        return note;
    }

    private void ensureUniqueClientId(String clientId) {
        if (repository.existsByClientId(clientId)) {
            throw new DuplicateClientIdException(clientId);
        }
    }

    private static String combineText(String supplemental, String summary) {
        if (supplemental == null || supplemental.isBlank()) {
            return summary;
        }
        return supplemental.strip() + "\n\n" + summary;
    }
}
