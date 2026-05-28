package dev.groundnote.api;

import dev.groundnote.dto.CreateNoteRequest;
import dev.groundnote.dto.NoteResponse;
import dev.groundnote.service.CaptureOrchestrationService;
import dev.groundnote.service.FieldNoteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/notes")
@Tag(name = "Notes")
public class NoteController {

    private final FieldNoteService noteService;
    private final CaptureOrchestrationService captureService;

    public NoteController(FieldNoteService noteService, CaptureOrchestrationService captureService) {
        this.noteService = noteService;
        this.captureService = captureService;
    }

    @GetMapping
    @Operation(summary = "List all structured field notes")
    public List<NoteResponse> list() {
        return noteService.listNotes();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get note by server id")
    public NoteResponse get(@PathVariable UUID id) {
        return noteService.getNote(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create note from raw text (AI structuring applied)")
    public NoteResponse create(@Valid @RequestBody CreateNoteRequest request) {
        return captureService.captureFromText(request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete note")
    public void delete(@PathVariable UUID id) {
        noteService.deleteNote(id);
    }
}
