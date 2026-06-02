package dev.groundnote.service.media;

import dev.groundnote.config.GroundnoteProperties;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.UUID;

@Service
@ConditionalOnProperty(name = "groundnote.media.provider", havingValue = "local", matchIfMissing = true)
public class LocalMediaStorageService implements MediaStoragePort {

    private final Path root;

    public LocalMediaStorageService(GroundnoteProperties properties) throws IOException {
        this.root = Path.of(properties.media().storageDir());
        Files.createDirectories(root);
    }

    @Override
    public StoredMedia store(MultipartFile file) throws IOException {
        String extension = extensionFor(file.getContentType(), file.getOriginalFilename());
        String objectKey = UUID.randomUUID() + extension;
        Path target = root.resolve(objectKey);
        file.transferTo(target);
        return new StoredMedia(objectKey, file.getContentType(), "/api/v1/media/" + objectKey);
    }

    public Resource load(String objectKey) {
        Path path = root.resolve(objectKey).normalize();
        if (!path.startsWith(root) || !Files.exists(path)) {
            throw new IllegalArgumentException("Media not found: " + objectKey);
        }
        return new FileSystemResource(path);
    }

    @Override
    public String signedUrl(String objectKey, Duration ttl) {
        return "/api/v1/media/" + objectKey;
    }

    private static String extensionFor(String contentType, String originalFilename) {
        if (StringUtils.hasText(originalFilename) && originalFilename.contains(".")) {
            return originalFilename.substring(originalFilename.lastIndexOf('.'));
        }
        return ".bin";
    }
}
