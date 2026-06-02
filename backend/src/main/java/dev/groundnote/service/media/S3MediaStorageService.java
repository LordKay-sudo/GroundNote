package dev.groundnote.service.media;

import dev.groundnote.config.GroundnoteProperties;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.S3Configuration;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;

import java.io.IOException;
import java.net.URI;
import java.time.Duration;
import java.util.UUID;

@Service
@ConditionalOnProperty(name = "groundnote.media.provider", havingValue = "s3")
public class S3MediaStorageService implements MediaStoragePort {

    private final S3Client s3Client;
    private final S3Presigner presigner;
    private final String bucket;

    public S3MediaStorageService(GroundnoteProperties properties) {
        GroundnoteProperties.Media media = properties.media();
        this.bucket = media.bucket();
        var credentials = StaticCredentialsProvider.create(
                AwsBasicCredentials.create(media.accessKey(), media.secretKey())
        );
        var s3Config = S3Configuration.builder().pathStyleAccessEnabled(true).build();
        var endpoint = URI.create(media.endpoint());
        this.s3Client = S3Client.builder()
                .region(Region.of(media.region()))
                .credentialsProvider(credentials)
                .endpointOverride(endpoint)
                .serviceConfiguration(s3Config)
                .build();
        this.presigner = S3Presigner.builder()
                .region(Region.of(media.region()))
                .credentialsProvider(credentials)
                .endpointOverride(endpoint)
                .serviceConfiguration(s3Config)
                .build();
    }

    @Override
    public StoredMedia store(MultipartFile file) throws IOException {
        String objectKey = UUID.randomUUID() + extensionFor(file.getOriginalFilename());
        PutObjectRequest request = PutObjectRequest.builder()
                .bucket(bucket)
                .key(objectKey)
                .contentType(file.getContentType())
                .build();
        s3Client.putObject(request, RequestBody.fromInputStream(file.getInputStream(), file.getSize()));
        String signed = signedUrl(objectKey, Duration.ofHours(1));
        return new StoredMedia(objectKey, file.getContentType(), signed);
    }

    @Override
    public String signedUrl(String objectKey, Duration ttl) {
        var presignRequest = GetObjectPresignRequest.builder()
                .signatureDuration(ttl)
                .getObjectRequest(GetObjectRequest.builder().bucket(bucket).key(objectKey).build())
                .build();
        return presigner.presignGetObject(presignRequest).url().toString();
    }

    private static String extensionFor(String originalFilename) {
        if (StringUtils.hasText(originalFilename) && originalFilename.contains(".")) {
            return originalFilename.substring(originalFilename.lastIndexOf('.'));
        }
        return ".bin";
    }
}
