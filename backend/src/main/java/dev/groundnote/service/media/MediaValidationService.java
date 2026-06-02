package dev.groundnote.service.media;

import dev.groundnote.config.GroundnoteProperties;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.Set;

@Service
public class MediaValidationService {

    private static final Set<String> ALLOWED_TYPES = Set.of(
            MediaType.IMAGE_JPEG_VALUE,
            MediaType.IMAGE_PNG_VALUE,
            "image/webp",
            "audio/webm",
            "audio/mpeg",
            "audio/wav"
    );

    private final long maxBytes;

    public MediaValidationService(GroundnoteProperties properties) {
        this.maxBytes = properties.media().maxBytes();
    }

    public void validate(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Media file is required");
        }
        if (file.getSize() > maxBytes) {
            throw new IllegalArgumentException("File exceeds maximum allowed size");
        }
        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_TYPES.contains(contentType)) {
            throw new IllegalArgumentException("Unsupported media type: " + contentType);
        }
    }
}
