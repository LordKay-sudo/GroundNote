package dev.groundnote.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "groundnote")
public record GroundnoteProperties(
        Cors cors,
        Ai ai,
        Media media,
        Api api
) {
    public record Cors(String allowedOrigins) {}

    public record Ai(Provider provider) {
        public enum Provider {
            demo,
            openai
        }
    }

    public record Media(String storageDir) {}

    public record Api(String version) {}
}
