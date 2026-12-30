package com.verne.knowledge.storage;

import com.verne.knowledge.enums.DocumentFileType;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;

/**
 * 存储接口 FileStorageService
 *
 * @author Verne
 * @since 2026-12-25
 */
public interface FileStorageService {

    StoredFile store(Long documentId, MultipartFile file);

    void deleteQuietly(String storageKey);

    InputStream load(String storageKey);

    record StoredFile(
            String originalFileName,
            String storageKey,
            DocumentFileType fileType,
            long sizeBytes
    ) {
    }
}
