package dev.groundnote.ai;

import dev.groundnote.dto.StructuredNoteResult;
import org.springframework.core.io.Resource;

public interface NoteStructuringPort {

    StructuredNoteResult structureFromText(String rawText, String locationHint);

    StructuredNoteResult structureFromImage(Resource image, String mimeType, String supplementalText, String locationHint);
}
