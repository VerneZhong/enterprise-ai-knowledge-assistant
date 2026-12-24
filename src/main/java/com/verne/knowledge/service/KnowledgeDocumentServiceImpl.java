package com.verne.knowledge.service;

/**
 * KnowledgeDocumentServiceImpl
 *
 * @author Verne
 * @since 2026-12-24
 */

import com.verne.knowledge.entity.KnowledgeDocument;
import com.verne.knowledge.enums.DocumentFileType;
import com.verne.knowledge.enums.DocumentStatus;
import com.verne.knowledge.repository.KnowledgeDocumentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.NoSuchElementException;
import java.util.Optional;

/**
 * KnowledgeDocumentServiceImpl
 *
 * @author Verne
 * @since 2026-12-24
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class KnowledgeDocumentServiceImpl implements KnowledgeDocumentService {
    private final KnowledgeDocumentRepository repository;

    @Override
    @Transactional
    public KnowledgeDocument create(KnowledgeDocument document) {
        if (document == null) {
            throw new IllegalArgumentException("document must not be null");
        }

        document.setId(null);
        document.setDeleted(false);
        document.setStatus(DocumentStatus.UPLOADED);

        if (document.getFileType() == null) {
            document.setFileType(DocumentFileType.fromExtension(extractExtension(document.getFileName())));
        }

        return repository.save(document);
    }

    @Override
    public Optional<KnowledgeDocument> findById(Long id) {
        return repository.findByIdAndDeletedFalse(id);
    }

    @Override
    public Page<KnowledgeDocument> pageDocuments(String status, Pageable pageable) {
        DocumentStatus statusEnum = parseOptionalStatus(status);
        if (statusEnum == null) {
            return repository.findByDeletedFalse(pageable);
        }
        return repository.findByStatusAndDeletedFalse(statusEnum, pageable);
    }

    @Override
    @Transactional
    public KnowledgeDocument update(Long id, KnowledgeDocument patch) {
        if (patch == null) {
            throw new IllegalArgumentException("patch must not be null");
        }

        KnowledgeDocument existing = getActiveDocument(id);

        if (patch.getTitle() != null) {
            existing.setTitle(patch.getTitle());
        }
        if (patch.getFileName() != null) {
            existing.setFileName(patch.getFileName());
        }
        if (patch.getFileType() != null) {
            existing.setFileType(patch.getFileType());
        }
        if (patch.getStatus() != null && patch.getStatus() != existing.getStatus()) {
            validateAndApplyTransition(existing, patch.getStatus());
        }

        return repository.save(existing);
    }

    @Override
    @Transactional
    public KnowledgeDocument updateStatus(Long id, String status) {
        DocumentStatus targetStatus = parseRequiredStatus(status);
        KnowledgeDocument existing = getActiveDocument(id);

        if (existing.getStatus() == targetStatus) {
            return existing;
        }

        validateAndApplyTransition(existing, targetStatus);
        return repository.save(existing);
    }

    @Override
    @Transactional
    public void softDelete(Long id) {
        KnowledgeDocument existing = getActiveDocument(id);
        existing.setDeleted(true);
        repository.save(existing);
    }

    private KnowledgeDocument getActiveDocument(Long id) {
        return repository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new NoSuchElementException("Document not found: " + id));
    }

    private void validateAndApplyTransition(KnowledgeDocument existing, DocumentStatus targetStatus) {
        DocumentStatus currentStatus = existing.getStatus();
        if (currentStatus == null) {
            throw new IllegalStateException("Current document status is null for id: " + existing.getId());
        }
        if (!currentStatus.canTransitionTo(targetStatus)) {
            throw new IllegalStateException(
                    "Invalid document status transition: " + currentStatus + " -> " + targetStatus
            );
        }
        existing.setStatus(targetStatus);
    }

    private DocumentStatus parseOptionalStatus(String status) {
        if (status == null || status.isBlank()) {
            return null;
        }
        return parseRequiredStatus(status);
    }

    private DocumentStatus parseRequiredStatus(String status) {
        if (status == null || status.isBlank()) {
            throw new IllegalArgumentException("status must not be blank");
        }
        try {
            return DocumentStatus.valueOf(status.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("Unknown document status: " + status, ex);
        }
    }

    private String extractExtension(String fileName) {
        if (fileName == null || fileName.isBlank()) {
            return null;
        }
        int dotIndex = fileName.lastIndexOf('.');
        if (dotIndex < 0 || dotIndex == fileName.length() - 1) {
            return null;
        }
        return fileName.substring(dotIndex + 1);
    }
}
