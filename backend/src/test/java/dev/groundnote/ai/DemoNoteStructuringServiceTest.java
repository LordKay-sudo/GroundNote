package dev.groundnote.ai;

import dev.groundnote.domain.NoteCategory;
import dev.groundnote.domain.NotePriority;
import dev.groundnote.dto.StructuredNoteResult;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class DemoNoteStructuringServiceTest {

    private final DemoNoteStructuringService service = new DemoNoteStructuringService();

    @Test
    void structuresIncidentWithUrgentPriority() {
        StructuredNoteResult result = service.structureFromText(
                "URGENT: incident at gate 3. Worker slipped on wet floor.",
                "Site A"
        );

        assertThat(result.category()).isEqualTo(NoteCategory.INCIDENT);
        assertThat(result.priority()).isEqualTo(NotePriority.URGENT);
        assertThat(result.title()).isNotBlank();
        assertThat(result.actionItems()).isNotEmpty();
    }
}
