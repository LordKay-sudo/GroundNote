package dev.groundnote.service;

import dev.groundnote.ai.NoteStructuringPort;
import dev.groundnote.domain.FieldNote;
import dev.groundnote.domain.ProcessingStatus;
import dev.groundnote.domain.SyncState;
import dev.groundnote.security.SecurityUtils;
import dev.groundnote.dto.CreateNoteRequest;
import dev.groundnote.dto.NoteResponse;
import dev.groundnote.dto.StructuredNoteResult;
import dev.groundnote.dto.SyncBatchRequest;
import dev.groundnote.dto.SyncBatchResponse;
import dev.groundnote.dto.SyncNotePayload;
import dev.groundnote.exception.DuplicateClientIdException;
import dev.groundnote.exception.NoteNotFoundException;
import dev.groundnote.repository.FieldNoteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class FieldNoteService {

    private final FieldNoteRepository repository;
    private final NoteStructuringPort structuringPort;

    public FieldNoteService(FieldNoteRepository repository, NoteStructuringPort structuringPort) {
        this.repository = repository;
        this.structuringPort = structuringPort;
    }

    @Transactional(readOnly = true)
    public List<NoteResponse> listNotes() {
        return repository.findAllByOrderByCapturedAtDesc().stream()
                .map(NoteResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public NoteResponse getNote(UUID id) {
        return NoteResponse.from(findOrThrow(id));
    }

    @Transactional
    public NoteResponse createNote(CreateNoteRequest request) {
        if (repository.existsByClientId(request.clientId())) {
            throw new DuplicateClientIdException(request.clientId());
        }
        StructuredNoteResult structured = structuringPort.structureFromText(
                request.rawText(),
                request.locationLabel()
        );
        FieldNote note = mapNewNote(request, structured);
        note.setSyncState(SyncState.SYNCED);
        note.setProcessingStatus(ProcessingStatus.COMPLETED);
        note.setAiStructured(true);
        SecurityUtils.currentUser().ifPresent(user -> note.setCreatedBy(user.getId()));
        return NoteResponse.from(repository.save(note));
    }

    @Transactional
    public SyncBatchResponse syncBatch(SyncBatchRequest request) {
        List<NoteResponse> synced = new ArrayList<>();
        List<String> failed = new ArrayList<>();

        for (SyncNotePayload payload : request.notes()) {
            try {
                if (repository.existsByClientId(payload.clientId())) {
                    synced.add(NoteResponse.from(repository.findByClientId(payload.clientId()).orElseThrow()));
                    continue;
                }
                synced.add(createNote(payload.toCreateRequest()));
            } catch (Exception ex) {
                failed.add(payload.clientId());
            }
        }
        return new SyncBatchResponse(synced, failed);
    }

    @Transactional
    public void deleteNote(UUID id) {
        if (!repository.existsById(id)) {
            throw new NoteNotFoundException(id);
        }
        repository.deleteById(id);
    }

    private FieldNote mapNewNote(CreateNoteRequest request, StructuredNoteResult structured) {
        FieldNote note = new FieldNote();
        note.setClientId(request.clientId());
        note.setRawText(request.rawText());
        note.setTitle(structured.title());
        note.setSummary(structured.summary());
        note.setCategory(structured.category());
        note.setPriority(structured.priority());
        note.setActionItems(new ArrayList<>(structured.actionItems()));
        note.setLocationLabel(firstNonBlank(structured.locationLabel(), request.locationLabel()));
        note.setLatitude(request.latitude());
        note.setLongitude(request.longitude());
        note.setMediaType(request.mediaType());
        note.setCapturedAt(request.capturedAt() != null ? request.capturedAt() : Instant.now());
        return note;
    }

    public FieldNote applyStructured(FieldNote note, StructuredNoteResult structured) {
        note.setTitle(structured.title());
        note.setSummary(structured.summary());
        note.setCategory(structured.category());
        note.setPriority(structured.priority());
        note.setActionItems(new ArrayList<>(structured.actionItems()));
        if (structured.locationLabel() != null && !structured.locationLabel().isBlank()) {
            note.setLocationLabel(structured.locationLabel());
        }
        note.setAiStructured(true);
        return note;
    }

    public FieldNote findOrThrow(UUID id) {
        return repository.findById(id).orElseThrow(() -> new NoteNotFoundException(id));
    }

    public FieldNote save(FieldNote note) {
        return repository.save(note);
    }

    private static String firstNonBlank(String primary, String fallback) {
        if (primary != null && !primary.isBlank()) {
            return primary;
        }
        return fallback;
    }
}
