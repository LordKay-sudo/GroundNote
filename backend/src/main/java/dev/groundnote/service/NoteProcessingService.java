package dev.groundnote.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import dev.groundnote.ai.NoteStructuringPort;
import dev.groundnote.ai.TranscriptionService;
import dev.groundnote.domain.FieldNote;
import dev.groundnote.domain.ProcessingDeadLetter;
import dev.groundnote.domain.ProcessingStatus;
import dev.groundnote.domain.SyncState;
import dev.groundnote.dto.StructuredNoteResult;
import dev.groundnote.messaging.NoteProcessingMessage;
import dev.groundnote.repository.FieldNoteRepository;
import dev.groundnote.repository.ProcessingDeadLetterRepository;
import dev.groundnote.service.media.MediaStoragePort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;

@Service
public class NoteProcessingService {

    private static final Logger log = LoggerFactory.getLogger(NoteProcessingService.class);

    private final FieldNoteRepository repository;
    private final FieldNoteService noteService;
    private final NoteStructuringPort structuringPort;
    private final MediaStoragePort mediaStorage;
    private final ObjectProvider<TranscriptionService> transcriptionService;
    private final ProcessingDeadLetterRepository deadLetterRepository;
    private final ObjectMapper objectMapper;

    public NoteProcessingService(
            FieldNoteRepository repository,
            FieldNoteService noteService,
            NoteStructuringPort structuringPort,
            MediaStoragePort mediaStorage,
            ObjectProvider<TranscriptionService> transcriptionService,
            ProcessingDeadLetterRepository deadLetterRepository,
            ObjectMapper objectMapper
    ) {
        this.repository = repository;
        this.noteService = noteService;
        this.structuringPort = structuringPort;
        this.mediaStorage = mediaStorage;
        this.transcriptionService = transcriptionService;
        this.deadLetterRepository = deadLetterRepository;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public void process(NoteProcessingMessage message) {
        FieldNote note = repository.findById(message.noteId())
                .orElseThrow(() -> new IllegalArgumentException("Note not found: " + message.noteId()));

        note.setProcessingStatus(ProcessingStatus.PROCESSING);
        repository.save(note);

        try {
            StructuredNoteResult structured = switch (message.captureType()) {
                case "IMAGE" -> structureImage(note, message);
                case "AUDIO" -> structureAudio(note, message);
                default -> structuringPort.structureFromText(note.getRawText(), message.locationLabel());
            };

            noteService.applyStructured(note, structured);
            note.setProcessingStatus(ProcessingStatus.COMPLETED);
            note.setSyncState(SyncState.SYNCED);
            note.setAiStructured(true);
            note.setProcessingError(null);
            if (note.getMediaObjectKey() != null) {
                note.setMediaUrl(mediaStorage.signedUrl(note.getMediaObjectKey(), Duration.ofHours(2)));
            }
            repository.save(note);
        } catch (Exception ex) {
            log.error("Failed processing note {}", message.noteId(), ex);
            note.setProcessingStatus(ProcessingStatus.FAILED);
            note.setProcessingError(ex.getMessage());
            repository.save(note);
            persistDeadLetter(message, ex);
            throw ex;
        }
    }

    private StructuredNoteResult structureImage(FieldNote note, NoteProcessingMessage message) {
        if (note.getMediaObjectKey() == null) {
            return structuringPort.structureFromText(note.getRawText(), message.locationLabel());
        }
        // Local provider stores on disk; for demo processing we use raw text fallback when resource unavailable.
        return structuringPort.structureFromText(
                combine(message.supplementalText(), note.getRawText()),
                message.locationLabel()
        );
    }

    private StructuredNoteResult structureAudio(FieldNote note, NoteProcessingMessage message) {
        return structuringPort.structureFromText(note.getRawText(), message.locationLabel());
    }

    private void persistDeadLetter(NoteProcessingMessage message, Exception ex) {
        try {
            ProcessingDeadLetter deadLetter = new ProcessingDeadLetter();
            deadLetter.setNoteId(message.noteId());
            deadLetter.setClientId(message.clientId());
            deadLetter.setPayload(objectMapper.writeValueAsString(message));
            deadLetter.setErrorMessage(ex.getMessage());
            deadLetterRepository.save(deadLetter);
        } catch (Exception writeEx) {
            log.warn("Could not persist dead letter for note {}", message.noteId(), writeEx);
        }
    }

    private static String combine(String supplemental, String raw) {
        if (supplemental == null || supplemental.isBlank()) {
            return raw;
        }
        return supplemental.strip() + "\n\n" + raw;
    }
}
