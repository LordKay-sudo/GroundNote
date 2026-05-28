package dev.groundnote.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.Instant;

public record CreateNoteRequest(
        @NotBlank @Size(max = 64) String clientId,
        @NotBlank @Size(max = 10000) String rawText,
        String locationLabel,
        Double latitude,
        Double longitude,
        String mediaType,
        Instant capturedAt
) {
}
