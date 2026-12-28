package com.verne.knowledge.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * KnowledgeDocumentContent
 *
 * @author Verne
 * @since 2026-12-28
 */
@Getter
@Setter
@Entity
@Table(name = "document_contents")
public class KnowledgeDocumentContent {
    @Id
    @Column(name = "document_id")
    private Long documentId;

    @Column(name = "extracted_text", nullable = false, columnDefinition = "TEXT")
    private String extractedText;

    @Column(name = "content_type")
    private String contentType;

    @Column(name = "character_count", nullable = false)
    private Integer characterCount;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb", nullable = false)
    private Map<String, Object> metadata = new HashMap<>();

    @Column(name = "parser_version")
    private String parserVersion;

    @Column(name = "parsed_at", nullable = false)
    private LocalDateTime parsedAt;

    @PrePersist
    protected void onCreate() {
        this.parsedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        this.parsedAt = LocalDateTime.now();
    }
}
