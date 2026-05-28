package dev.groundnote.dto;

public record HealthResponse(
        String status,
        String version,
        String aiProvider,
        boolean transcriptionAvailable
) {
}
