package dev.groundnote.service.media;

import org.springframework.web.multipart.MultipartFile;

public interface VirusScanPort {
    void scan(MultipartFile file);
}
