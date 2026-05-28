package dev.groundnote.dto;

import java.util.List;

public record SyncBatchResponse(
        List<NoteResponse> synced,
        List<String> failedClientIds
) {
}
