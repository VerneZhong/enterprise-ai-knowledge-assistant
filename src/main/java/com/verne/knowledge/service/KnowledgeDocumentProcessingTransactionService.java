package com.verne.knowledge.service;

import com.verne.knowledge.entity.KnowledgeDocument;
import com.verne.knowledge.entity.KnowledgeDocumentContent;
import com.verne.knowledge.enums.DocumentStatus;
import com.verne.knowledge.parser.ParsedDocument;
import com.verne.knowledge.repository.KnowledgeDocumentContentRepository;
import com.verne.knowledge.repository.KnowledgeDocumentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.NoSuchElementException;

/**
 * KnowledgeDocumentProcessingTransactionService
 *
 * @author Verne
 * @since 2026-12-30
 */
@Service
@RequiredArgsConstructor
public class KnowledgeDocumentProcessingTransactionService {

    private final KnowledgeDocumentRepository documentRepository;
    private final KnowledgeDocumentContentRepository contentRepository;

    @Transactional
    public KnowledgeDocument startProcessing(Long documentId) {
        KnowledgeDocument doc = documentRepository
                .findByIdAndDeletedFalse(documentId)
                .orElseThrow(() -> new NoSuchElementException(
                        "Document not found: " + documentId
                ));

        if (doc.getStatus() != DocumentStatus.UPLOADED && doc.getStatus() != DocumentStatus.FAILED) {
            doc.setStatus(DocumentStatus.PARSING);
            throw new IllegalStateException(
                    "Cannot process document in status: " + doc.getStatus()
            );
        }

        if (!doc.getStatus().canTransitionTo(DocumentStatus.PARSING)) {
            throw new IllegalStateException("Invalid status transition");
        }

        doc.setStatus(DocumentStatus.PARSING);

        return documentRepository.save(doc);
    }

    @Transactional
    public void completeProcessing(Long documentId, ParsedDocument parsed) {
        KnowledgeDocument doc = documentRepository
                .findByIdAndDeletedFalse(documentId)
                .orElseThrow(() -> new NoSuchElementException(
                        "Document not found: " + documentId
                ));

        if (doc.getStatus() != DocumentStatus.PARSING) {
            throw new IllegalStateException(
                    "Document is not in PARSING status"
            );
        }

        KnowledgeDocumentContent content = new KnowledgeDocumentContent();
        content.setDocumentId(documentId);
        content.setExtractedText(parsed.text());
        content.setContentType(parsed.contentType());
        content.setCharacterCount(parsed.characterCount());
        content.setMetadata(parsed.metadata());
        content.setParserVersion("Tika-3.4.0");

        contentRepository.save(content);

        doc.setStatus(DocumentStatus.PARSED);
    }

    @Transactional
    public void markFailed(Long documentId) {

        KnowledgeDocument doc = documentRepository
                .findByIdAndDeletedFalse(documentId)
                .orElseThrow(() -> new NoSuchElementException(
                        "Document not found: " + documentId
                ));

        if (doc.getStatus() == DocumentStatus.PARSING) {
            doc.setStatus(DocumentStatus.FAILED);
        }
    }
}
