package dev.groundnote.service.media;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
@ConditionalOnProperty(name = "groundnote.media.virus-scan-enabled", havingValue = "false", matchIfMissing = true)
public class NoOpVirusScanService implements VirusScanPort {

    @Override
    public void scan(MultipartFile file) {
        // Hook point: integrate ClamAV or cloud AV scanner here.
    }
}
