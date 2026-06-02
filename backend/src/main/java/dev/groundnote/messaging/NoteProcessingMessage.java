package dev.groundnote.messaging;

import java.util.UUID;

public record NoteProcessingMessage(
        UUID noteId,
        String clientId,
        String captureType,
        String supplementalText,
        String locationLabel,
        Double latitude,
        Double longitude
) {}
