package dev.groundnote.service;

import dev.groundnote.config.GroundnoteProperties;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

@Service
public class MediaStorageService {

    private final Path root;

    public MediaStorageService(GroundnoteProperties properties) throws IOException {
        this.root = Path.of(properties.media().storageDir());
        Files.createDirectories(root);
    }

    public StoredMedia store(MultipartFile file) throws IOException {
        String extension = extensionFor(file.getContentType(), file.getOriginalFilename());
        String storedName = UUID.randomUUID() + extension;
        Path target = root.resolve(storedName);
        file.transferTo(target);
        return new StoredMedia(storedName, file.getContentType(), "/api/v1/media/" + storedName);
    }

    public Resource load(String storedName) {
        Path path = root.resolve(storedName).normalize();
        if (!path.startsWith(root) || !Files.exists(path)) {
            throw new IllegalArgumentException("Media not found: " + storedName);
        }
        return new FileSystemResource(path);
    }

    private static String extensionFor(String contentType, String originalFilename) {
        if (StringUtils.hasText(originalFilename) && originalFilename.contains(".")) {
            return originalFilename.substring(originalFilename.lastIndexOf('.'));
        }
        if (MediaType.IMAGE_PNG_VALUE.equals(contentType)) {
            return ".png";
        }
        if (MediaType.IMAGE_JPEG_VALUE.equals(contentType)) {
            return ".jpg";
        }
        if ("audio/webm".equals(contentType) || "audio/mpeg".equals(contentType)) {
            return ".webm";
        }
        return ".bin";
    }

    public record StoredMedia(String storedName, String contentType, String publicUrl) {}
}
