package dev.groundnote.service.media;

import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.Duration;

public interface MediaStoragePort {

    StoredMedia store(MultipartFile file) throws IOException;

    String signedUrl(String objectKey, Duration ttl);

    record StoredMedia(String objectKey, String contentType, String publicUrl) {}
}
