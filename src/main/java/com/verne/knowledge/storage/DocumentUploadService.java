package com.verne.knowledge.storage;


import com.verne.knowledge.entity.KnowledgeDocument;
import com.verne.knowledge.enums.DocumentStatus;
import com.verne.knowledge.repository.KnowledgeDocumentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.util.NoSuchElementException;

/**
 * 上传业务协调 DocumentUploadService
 *
 * @author Verne
 * @since 2026-12-25
 */
@Service
@RequiredArgsConstructor
public class DocumentUploadService {
    private final KnowledgeDocumentRepository repository;
    private final FileStorageService fileStorageService;

    @Transactional
    public KnowledgeDocument upload(Long documentId, MultipartFile file) {
        KnowledgeDocument doc = repository.findByIdAndDeletedFalse(documentId)
                .orElseThrow(() -> new NoSuchElementException("Document not found: " + documentId));

        if (doc.getStatus() == DocumentStatus.PARSING || doc.getStatus() == DocumentStatus.INDEXED) {
            throw new IllegalStateException("Cannot re-upload while document status is " + doc.getStatus());
        }
        String oldStorageKey = doc.getStoragePath();

        FileStorageService.StoredFile stored = fileStorageService.store(documentId, file);

        TransactionSynchronizationManager.registerSynchronization(
                new TransactionSynchronization() {

                    @Override
                    public void afterCommit() {
                        if (StringUtils.hasText(oldStorageKey)
                                && !oldStorageKey.equals(stored.storageKey())) {
                            fileStorageService.deleteQuietly(oldStorageKey);
                        }
                    }

                    @Override
                    public void afterCompletion(int status) {
                        if (status != STATUS_COMMITTED) {
                            fileStorageService.deleteQuietly(
                                    stored.storageKey());
                        }
                    }
                });


        doc.setFileName(stored.originalFileName());
        doc.setFileType(stored.fileType());
        doc.setStoragePath(stored.storageKey());
        doc.setStatus(DocumentStatus.UPLOADED);
        return repository.save(doc);

    }
}
