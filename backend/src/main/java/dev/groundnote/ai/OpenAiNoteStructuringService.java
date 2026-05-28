package dev.groundnote.ai;

import dev.groundnote.dto.StructuredNoteResult;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.content.Media;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.util.MimeType;
import org.springframework.util.MimeTypeUtils;
import org.springframework.util.StringUtils;

@Service
@ConditionalOnProperty(prefix = "groundnote.ai", name = "provider", havingValue = "openai")
public class OpenAiNoteStructuringService implements NoteStructuringPort {

    private static final String SYSTEM_PROMPT = """
            You structure messy field notes into operational records for inspectors and coordinators.
            Return concise, factual JSON fields only. Infer category and priority from tone and keywords.
            Categories: GENERAL, INSPECTION, INCIDENT, MAINTENANCE, OBSERVATION.
            Priorities: LOW, MEDIUM, HIGH, URGENT.
            actionItems: up to 5 short imperative tasks; empty list if none.
            """;

    private final ChatClient chatClient;

    public OpenAiNoteStructuringService(@Qualifier("structuringChatClient") ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    @Override
    public StructuredNoteResult structureFromText(String rawText, String locationHint) {
        String userPrompt = buildUserPrompt(rawText, locationHint, null);
        return chatClient.prompt()
                .system(SYSTEM_PROMPT)
                .user(userPrompt)
                .call()
                .entity(StructuredNoteResult.class);
    }

    @Override
    public StructuredNoteResult structureFromImage(Resource image, String mimeType, String supplementalText, String locationHint) {
        MimeType resolved = StringUtils.hasText(mimeType) ? MimeType.valueOf(mimeType) : MimeTypeUtils.IMAGE_JPEG;
        String userText = buildUserPrompt(supplementalText, locationHint, "Use the attached field photo as primary evidence.");

        return chatClient.prompt()
                .system(SYSTEM_PROMPT)
                .user(user -> user.text(userText).media(new Media(resolved, image)))
                .call()
                .entity(StructuredNoteResult.class);
    }

    private static String buildUserPrompt(String rawText, String locationHint, String extra) {
        StringBuilder builder = new StringBuilder();
        if (StringUtils.hasText(extra)) {
            builder.append(extra).append("\n\n");
        }
        builder.append("Raw note:\n").append(rawText == null ? "" : rawText);
        if (StringUtils.hasText(locationHint)) {
            builder.append("\n\nLocation hint: ").append(locationHint);
        }
        return builder.toString();
    }
}
