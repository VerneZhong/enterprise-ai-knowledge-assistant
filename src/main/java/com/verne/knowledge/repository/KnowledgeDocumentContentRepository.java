package com.verne.knowledge.repository;

import com.verne.knowledge.entity.KnowledgeDocumentContent;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * KnowledgeDocumentContentRepository
 *
 * @author Verne
 * @since 2026-12-30
 */
public interface KnowledgeDocumentContentRepository extends JpaRepository<KnowledgeDocumentContent, Long> {
}
