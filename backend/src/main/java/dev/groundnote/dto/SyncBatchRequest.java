package dev.groundnote.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record SyncBatchRequest(
        @NotEmpty List<@Valid SyncNotePayload> notes
) {
}
