package com.verne.knowledge.web;

import com.verne.knowledge.enums.DocumentFileType;
import com.verne.knowledge.storage.FileStorageService;
import com.verne.knowledge.storage.LocalFileStorageService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;

/**
 * LocalFileStorageServiceIntegrationTest
 *
 * @author Verne
 * @since 2026-12-25
 */
public class LocalFileStorageServiceIntegrationTest {
    @TempDir
    Path tempDir;

    @Test
    void storeAndDelete_shouldWriteRealFileOnDisk() {
        LocalFileStorageService storage = new LocalFileStorageService(
                tempDir,
                20L * 1024 * 1024
        );

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "guide.pdf",
                "application/pdf",
                "%PDF-1.4 real test content".getBytes()
        );

        FileStorageService.StoredFile stored = storage.store(100L, file);
        Path savedPath = tempDir.resolve(stored.storageKey());

        assertThat(stored.fileType()).isEqualTo(DocumentFileType.PDF);
        assertThat(Files.exists(savedPath)).isTrue();

        storage.deleteQuietly(stored.storageKey());
        assertThat(Files.exists(savedPath)).isFalse();
    }

    @Test
    void store_shouldRejectUnsupportedExtensionWithoutWritingFile() throws IOException {
        LocalFileStorageService storage = new LocalFileStorageService(
                tempDir,
                20L * 1024 * 1024
        );

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "notes.txt",
                "text/plain",
                "hello".getBytes()
        );

        assertThatThrownBy(() -> storage.store(100L, file))
                .isInstanceOf(IllegalArgumentException.class);
        assertThat(Files.list(tempDir).count()).isEqualTo(0);
    }
}
