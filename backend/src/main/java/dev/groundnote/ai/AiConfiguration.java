package dev.groundnote.ai;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConditionalOnProperty(prefix = "groundnote.ai", name = "provider", havingValue = "openai")
public class AiConfiguration {

    @Bean
    ChatClient structuringChatClient(ChatModel chatModel) {
        return ChatClient.builder(chatModel).build();
    }
}
