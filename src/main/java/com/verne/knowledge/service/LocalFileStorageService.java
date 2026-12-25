package com.verne.knowledge.service;

import com.verne.knowledge.enums.DocumentFileType;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.Set;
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
    private static final Set<String> DOCX_CONTENT_TYPES = Set.of(
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
            "application/octet-stream"
    );

    private final Path rootLocation;
    private final long maxFileSizeBytes;

    public LocalFileStorageService(@Value("${app.storage.local-dir:./storage/documents}") Path rootLocation,
                                  @Value("${app.storage.max-file-size-bytes:20971520}") long maxFileSizeBytes) {
        this.rootLocation = rootLocation;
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
        String ext = extractExtension(rawName);
        DocumentFileType fileType = resolveAndValidateType(ext, file.getContentType());

        Path docDir = rootLocation.resolve(String.valueOf(documentId)).normalize();
        ensureInsideRoot(docDir, rootLocation);

        String storedName = UUID.randomUUID() + "." + ext;
        Path target = docDir.resolve(storedName).normalize();
        ensureInsideRoot(target, docDir);

        try {
            Files.createDirectories(docDir);
            try (InputStream in = file.getInputStream()) {
                Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException ex) {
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
            // 补偿清理失败不影响主异常抛出
        }
    }


    private String extractExtension(String fileName) {
        int dot = fileName.lastIndexOf('.');
        if (dot < 0 || dot == fileName.length() - 1) {
            throw new IllegalArgumentException("File must have a valid extension (pdf or docx)");
        }
        return fileName.substring(dot + 1).toLowerCase(Locale.ROOT);
    }

    private DocumentFileType resolveAndValidateType(String ext, String contentType) {
        String normalizedCt = contentType == null ? "" : contentType.toLowerCase(Locale.ROOT);
        return switch (ext) {
            case "pdf" -> {
                if (!normalizedCt.isBlank()
                        && !"application/pdf".equals(normalizedCt)
                        && !"application/octet-stream".equals(normalizedCt)) {
                    throw new IllegalArgumentException("Invalid Content-Type for PDF: " + contentType);
                }
                yield DocumentFileType.PDF;
            }
            case "docx" -> {
                if (!normalizedCt.isBlank() && !DOCX_CONTENT_TYPES.contains(normalizedCt)) {
                    throw new IllegalArgumentException("Invalid Content-Type for DOCX: " + contentType);
                }
                yield DocumentFileType.DOCX;
            }
            default -> throw new IllegalArgumentException("Unsupported file type: ." + ext + " (only PDF and DOCX are allowed)");
        };
    }

    private void ensureInsideRoot(Path candidate, Path base) {
        if (!candidate.startsWith(base)) {
            throw new IllegalArgumentException("Invalid storage path");
        }
    }
}
