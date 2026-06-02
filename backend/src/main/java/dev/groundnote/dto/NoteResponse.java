package dev.groundnote.dto;

import dev.groundnote.domain.FieldNote;
import dev.groundnote.domain.NoteCategory;
import dev.groundnote.domain.NotePriority;
import dev.groundnote.domain.ProcessingStatus;
import dev.groundnote.domain.SyncState;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record NoteResponse(
        UUID id,
        String clientId,
        String title,
        String rawText,
        String summary,
        NoteCategory category,
        NotePriority priority,
        List<String> actionItems,
        String locationLabel,
        Double latitude,
        Double longitude,
        String mediaUrl,
        String mediaType,
        SyncState syncState,
        ProcessingStatus processingStatus,
        String processingError,
        boolean aiStructured,
        Instant capturedAt,
        Instant createdAt,
        Instant updatedAt
) {
    public static NoteResponse from(FieldNote note) {
        return new NoteResponse(
                note.getId(),
                note.getClientId(),
                note.getTitle(),
                note.getRawText(),
                note.getSummary(),
                note.getCategory(),
                note.getPriority(),
                List.copyOf(note.getActionItems()),
                note.getLocationLabel(),
                note.getLatitude(),
                note.getLongitude(),
                note.getMediaUrl(),
                note.getMediaType(),
                note.getSyncState(),
                note.getProcessingStatus(),
                note.getProcessingError(),
                note.isAiStructured(),
                note.getCapturedAt(),
                note.getCreatedAt(),
                note.getUpdatedAt()
        );
    }
}
