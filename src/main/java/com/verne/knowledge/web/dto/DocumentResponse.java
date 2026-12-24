package com.verne.knowledge.web.dto;

import com.verne.knowledge.entity.KnowledgeDocument;
import com.verne.knowledge.enums.DocumentFileType;
import com.verne.knowledge.enums.DocumentStatus;

import java.time.LocalDateTime;

/**
 * DocumentResponse
 *
 * @author Verne
 * @since 2026-12-24
 */
public record DocumentResponse(
        Long id,
        String title,
        String fileName,
        DocumentFileType fileType,
        DocumentStatus status,
        LocalDateTime createdAt,
        LocalDateTime updatedAt) {

    public static DocumentResponse from(KnowledgeDocument doc) {
        return new DocumentResponse(
                doc.getId(),
                doc.getTitle(),
                doc.getFileName(),
                doc.getFileType(),
                doc.getStatus(),
                doc.getCreatedAt(),
                doc.getUpdatedAt()
        );
    }
}
