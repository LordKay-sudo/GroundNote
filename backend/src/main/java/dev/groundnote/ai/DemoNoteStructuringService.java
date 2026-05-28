package dev.groundnote.ai;

import dev.groundnote.config.GroundnoteProperties;
import dev.groundnote.domain.NoteCategory;
import dev.groundnote.domain.NotePriority;
import dev.groundnote.dto.StructuredNoteResult;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Service
@ConditionalOnProperty(prefix = "groundnote.ai", name = "provider", havingValue = "demo", matchIfMissing = true)
public class DemoNoteStructuringService implements NoteStructuringPort {

    @Override
    public StructuredNoteResult structureFromText(String rawText, String locationHint) {
        String normalized = rawText == null ? "" : rawText.trim();
        String lower = normalized.toLowerCase(Locale.ROOT);

        NoteCategory category = inferCategory(lower);
        NotePriority priority = inferPriority(lower);
        String title = buildTitle(normalized, category);
        String summary = normalized.length() > 220 ? normalized.substring(0, 217) + "..." : normalized;
        List<String> actions = extractActionItems(normalized);

        return new StructuredNoteResult(
                title,
                summary.isBlank() ? "Empty field note." : summary,
                category,
                priority,
                actions,
                locationHint
        );
    }

    @Override
    public StructuredNoteResult structureFromImage(Resource image, String mimeType, String supplementalText, String locationHint) {
        String base = supplementalText == null || supplementalText.isBlank()
                ? "Field photo captured for review. Describe findings in follow-up if needed."
                : supplementalText;
        String enriched = base + " [demo mode: image analysis simulated from filename/size]";
        return structureFromText(enriched, locationHint);
    }

    private static NoteCategory inferCategory(String lower) {
        if (containsAny(lower, "incident", "accident", "injury", "emergency")) {
            return NoteCategory.INCIDENT;
        }
        if (containsAny(lower, "inspect", "audit", "checklist", "compliance")) {
            return NoteCategory.INSPECTION;
        }
        if (containsAny(lower, "repair", "maintain", "broken", "fix")) {
            return NoteCategory.MAINTENANCE;
        }
        if (containsAny(lower, "observe", "noticed", "spotted")) {
            return NoteCategory.OBSERVATION;
        }
        return NoteCategory.GENERAL;
    }

    private static NotePriority inferPriority(String lower) {
        if (containsAny(lower, "urgent", "critical", "immediate", "asap")) {
            return NotePriority.URGENT;
        }
        if (containsAny(lower, "high priority", "escalate", "severe")) {
            return NotePriority.HIGH;
        }
        if (containsAny(lower, "low priority", "minor", "when possible")) {
            return NotePriority.LOW;
        }
        return NotePriority.MEDIUM;
    }

    private static String buildTitle(String text, NoteCategory category) {
        if (text.isBlank()) {
            return category.name().charAt(0) + category.name().substring(1).toLowerCase(Locale.ROOT) + " note";
        }
        String firstLine = text.lines().findFirst().orElse(text);
        String title = firstLine.length() > 72 ? firstLine.substring(0, 69) + "..." : firstLine;
        return title.isBlank() ? "Field note" : title;
    }

    private static List<String> extractActionItems(String text) {
        List<String> items = new ArrayList<>();
        for (String line : text.split("\\R")) {
            String trimmed = line.strip();
            if (trimmed.matches("(?i)^(-|\\*|\\d+\\.)\\s+.+")) {
                items.add(trimmed.replaceFirst("(?i)^(-|\\*|\\d+\\.)\\s+", ""));
            } else if (trimmed.toLowerCase(Locale.ROOT).startsWith("action:")) {
                items.add(trimmed.substring(7).strip());
            }
            if (items.size() >= 5) {
                break;
            }
        }
        if (items.isEmpty() && !text.isBlank()) {
            items.add("Review and confirm structured fields with site lead.");
        }
        return items;
    }

    private static boolean containsAny(String haystack, String... needles) {
        for (String needle : needles) {
            if (haystack.contains(needle)) {
                return true;
            }
        }
        return false;
    }
}
