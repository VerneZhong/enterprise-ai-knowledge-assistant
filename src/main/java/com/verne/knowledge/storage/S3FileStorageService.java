package com.verne.knowledge.storage;

import com.verne.knowledge.enums.DocumentFileType;
import com.verne.knowledge.util.FileUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.exception.SdkException;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.model.S3Exception;

import java.io.InputStream;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * S3FileStorageService
 *
 * @author Verne
 * @since 2026-12-25
 */
@Slf4j
@Service
@ConditionalOnProperty(name = "app.storage.provider", havingValue = "s3")
public class S3FileStorageService implements FileStorageService {

    private static final Set<String> DOCX_CONTENT_TYPES = Set.of(
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
            "application/octet-stream"
    );

    private final S3Client s3Client;
    private final String bucket;
    private final String prefix;
    private final long maxFileSizeBytes;

    public S3FileStorageService(
            S3Client s3Client,
            @Value("${app.storage.s3.bucket}") String bucket,
            @Value("${app.storage.s3.prefix:documents}") String prefix,
            @Value("${app.storage.max-file-size-bytes:20971520}") long maxFileSizeBytes
    ) {
        this.s3Client = s3Client;
        this.bucket = bucket;
        this.prefix = FileUtils.normalizePrefix(prefix);
        this.maxFileSizeBytes = maxFileSizeBytes;
    }

    @Override
    public StoredFile store(Long documentId, MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Uploaded file must not be empty");
        }
        if (file.getSize() > maxFileSizeBytes) {
            throw new IllegalArgumentException("File exceeds maximum allowed size: " + maxFileSizeBytes + " bytes");
        }

        String rawName = StringUtils.cleanPath(file.getOriginalFilename() == null ? "" : file.getOriginalFilename());
        String ext = FileUtils.extractExtension(rawName);
        DocumentFileType fileType = FileUtils.resolveAndValidateType(ext, file.getContentType());

        String objectKey = buildObjectKey(documentId, ext);
        String resolvedContentType = FileUtils.resolveContentType(fileType, file.getContentType());

        PutObjectRequest putRequest = PutObjectRequest.builder()
                .bucket(bucket)
                .key(objectKey)
                .contentType(resolvedContentType)
                .metadata(Map.of("document-id", String.valueOf(documentId)))
                .build();

        return null;
    }

    @Override
    public void deleteQuietly(String storageKey) {
        if (!StringUtils.hasText(storageKey)) {
            return;
        }
        try {
            DeleteObjectRequest deleteRequest = DeleteObjectRequest.builder()
                    .bucket(bucket)
                    .key(storageKey)
                    .build();
            s3Client.deleteObject(deleteRequest);
        } catch (SdkException ex) {
            log.warn("Failed to delete S3 object during cleanup, key={}", storageKey, ex);
        }
    }

    @Override
    public InputStream load(String storageKey) {
        if (!StringUtils.hasText(storageKey)) {
            throw new IllegalArgumentException("Storage key must not be empty");
        }

        GetObjectRequest request = GetObjectRequest.builder()
                .bucket(bucket)
                .key(storageKey)
                .build();

        try {
            return s3Client.getObject(request);
        } catch (S3Exception ex) {
            throw new IllegalStateException(
                    "Failed to load file from S3: " + storageKey,
                    ex
            );
        }
    }

    private String buildObjectKey(Long documentId, String ext) {
        String filePart = documentId + "/" + UUID.randomUUID() + "." + ext;
        return prefix.isEmpty() ? filePart : prefix + "/" + filePart;
    }

}
