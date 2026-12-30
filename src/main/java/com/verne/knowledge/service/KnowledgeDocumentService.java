package com.verne.knowledge.service;

import com.verne.knowledge.entity.KnowledgeDocument;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

/**
 * KnowledgeDocumentService
 *
 * @author Verne
 * @since 2026-12-24
 */
public interface KnowledgeDocumentService {
    KnowledgeDocument create(KnowledgeDocument document);

    Optional<KnowledgeDocument> findById(Long id);

    Page<KnowledgeDocument> pageDocuments(String status, Pageable pageable);

    KnowledgeDocument update(Long id, KnowledgeDocument patch);

    KnowledgeDocument updateStatus(Long id, String status);

    void softDelete(Long id);
}
