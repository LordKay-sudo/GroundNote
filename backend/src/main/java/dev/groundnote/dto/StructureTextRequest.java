package dev.groundnote.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record StructureTextRequest(
        @NotBlank @Size(max = 10000) String rawText,
        String locationLabel
) {
}
