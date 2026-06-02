package dev.groundnote.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "groundnote")
public record GroundnoteProperties(
        Cors cors,
        Ai ai,
        Media media,
        Api api,
        Security security,
        Messaging messaging,
        Observability observability
) {
    public GroundnoteProperties {
        cors = cors != null ? cors : new Cors("http://localhost:4200");
        ai = ai != null ? ai : new Ai(Ai.Provider.demo);
        media = media != null ? media : defaultMedia();
        api = api != null ? api : new Api("0.2.0");
        security = security != null ? security : defaultSecurity();
        messaging = messaging != null ? messaging : defaultMessaging();
        observability = observability != null ? observability : new Observability("");
    }

    private static Media defaultMedia() {
        return new Media(
                "local",
                System.getProperty("java.io.tmpdir") + "/groundnote-media",
                "groundnote-media",
                "us-east-1",
                "http://localhost:9000",
                "minioadmin",
                "minioadmin",
                26_214_400L,
                false
        );
    }

    private static Security defaultSecurity() {
        return new Security(new Security.Jwt("change-me-groundnote-dev-secret-key-min-32-chars", 480));
    }

    private static Messaging defaultMessaging() {
        return new Messaging(
                false,
                "groundnote.note.exchange",
                "groundnote.note.processing",
                "note.process",
                "groundnote.note.processing.dlq"
        );
    }

    public record Cors(String allowedOrigins) {}

    public record Ai(Provider provider) {
        public enum Provider {
            demo,
            openai
        }
    }

    public record Media(
            String provider,
            String storageDir,
            String bucket,
            String region,
            String endpoint,
            String accessKey,
            String secretKey,
            long maxBytes,
            boolean virusScanEnabled
    ) {}

    public record Api(String version) {}

    public record Security(Jwt jwt) {
        public record Jwt(String secret, long expirationMinutes) {}
    }

    public record Messaging(boolean enabled, String exchange, String queue, String routingKey, String dlq) {}

    public record Observability(String sentryDsn) {}
}
