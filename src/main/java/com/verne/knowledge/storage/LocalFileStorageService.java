package com.verne.knowledge.storage;

import com.verne.knowledge.enums.DocumentFileType;
import com.verne.knowledge.util.FileUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.*;
import java.util.UUID;

/**
 * LocalFileStorageService
 *
 * @author Verne
 * @since 2026-12-25
 */
@Service
@ConditionalOnProperty(name = "app.storage.provider", havingValue = "local", matchIfMissing = true)
public class LocalFileStorageService implements FileStorageService {


    private final Path rootLocation;
    private final long maxFileSizeBytes;

    public LocalFileStorageService(@Value("${app.storage.local-dir:./storage/documents}") Path rootLocation,
                                   @Value("${app.storage.max-file-size-bytes:20971520}") long maxFileSizeBytes) {
        this.rootLocation = rootLocation
                .toAbsolutePath()
                .normalize();
        this.maxFileSizeBytes = maxFileSizeBytes;
    }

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

        Path docDir = rootLocation.resolve(String.valueOf(documentId)).normalize();
        FileUtils.ensureInsideRoot(docDir, rootLocation);

        String storedName = UUID.randomUUID() + "." + ext;
        Path target = docDir.resolve(storedName).normalize();
        FileUtils.ensureInsideRoot(target, docDir);

        try {
            Files.createDirectories(docDir);
            try (InputStream in = file.getInputStream()) {
                Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException ex) {
            // ファイルのコピーに失敗した際、残存ファイルをクリーンアップする
            try {
                Files.deleteIfExists(target);
            } catch (IOException cleanupException) {
                ex.addSuppressed(cleanupException);
            }
            throw new IllegalStateException("Failed to save uploaded file for document " + documentId, ex);
        }

        return new StoredFile(rawName, target.toString(), fileType, file.getSize());
    }

    public void deleteQuietly(String storedPath) {
        if (!StringUtils.hasText(storedPath)) {
            return;
        }
        try {
            Path path = Paths.get(storedPath).toAbsolutePath().normalize();
            if (path.startsWith(rootLocation)) {
                Files.deleteIfExists(path);
            }
        } catch (IOException ignored) {
            // 補償処理の失敗は、主例外のスローに影響しない。
        }
    }

    @Override
    public InputStream load(String storageKey) {
        if (!StringUtils.hasText(storageKey)) {
            throw new IllegalArgumentException("Storage key must not be empty");
        }

        Path path = rootLocation.resolve(storageKey).normalize();

        FileUtils.ensureInsideRoot(path, rootLocation);

        try {
            return Files.newInputStream(path);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to load file: " + storageKey, e);
        }
    }

}
