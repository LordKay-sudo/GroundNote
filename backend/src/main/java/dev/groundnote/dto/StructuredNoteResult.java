package dev.groundnote.dto;

import dev.groundnote.domain.NoteCategory;
import dev.groundnote.domain.NotePriority;

import java.util.List;

public record StructuredNoteResult(
        String title,
        String summary,
        NoteCategory category,
        NotePriority priority,
        List<String> actionItems,
        String locationLabel
) {
}
