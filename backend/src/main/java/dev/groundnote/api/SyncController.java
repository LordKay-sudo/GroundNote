package dev.groundnote.api;

import dev.groundnote.dto.SyncBatchRequest;
import dev.groundnote.dto.SyncBatchResponse;
import dev.groundnote.service.FieldNoteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/sync")
@Tag(name = "Sync")
public class SyncController {

    private final FieldNoteService noteService;

    public SyncController(FieldNoteService noteService) {
        this.noteService = noteService;
    }

    @PostMapping("/batch")
    @Operation(summary = "Idempotent batch sync from offline outbox")
    public SyncBatchResponse syncBatch(@Valid @RequestBody SyncBatchRequest request) {
        return noteService.syncBatch(request);
    }
}
