package com.verne.knowledge.repository;

import com.verne.knowledge.entity.KnowledgeDocument;
import com.verne.knowledge.enums.DocumentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;

/**
 * KnowledgeDocumentRepository
 *
 * @author Verne
 * @since 2026-12-24
 */
public interface KnowledgeDocumentRepository extends JpaRepository<KnowledgeDocument, Long> ,
        JpaSpecificationExecutor<KnowledgeDocument> {

    Optional<KnowledgeDocument> findByIdAndDeletedFalse(Long id);

    Page<KnowledgeDocument> findByStatusAndDeletedFalse(DocumentStatus statusEnum, Pageable pageable);

    Page<KnowledgeDocument> findByDeletedFalse(Pageable pageable);
}
