package dev.groundnote.api;

import dev.groundnote.service.media.LocalMediaStorageService;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/v1/media")
public class MediaController {

    private final ObjectProvider<LocalMediaStorageService> localMedia;

    public MediaController(ObjectProvider<LocalMediaStorageService> localMedia) {
        this.localMedia = localMedia;
    }

    @GetMapping("/{storedName}")
    public ResponseEntity<Resource> get(@PathVariable String storedName) {
        LocalMediaStorageService storage = localMedia.getIfAvailable();
        if (storage == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Local media endpoint unavailable in S3 mode");
        }
        Resource resource = storage.load(storedName);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + storedName + "\"")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(resource);
    }
}
