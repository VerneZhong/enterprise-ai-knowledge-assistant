package com.verne.knowledge.service;

import com.verne.knowledge.entity.KnowledgeDocument;
import com.verne.knowledge.parser.DocumentParser;
import com.verne.knowledge.parser.ParsedDocument;
import com.verne.knowledge.storage.FileStorageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.InputStream;

/**
 * KnowledgeDocumentProcessingService
 *
 * @author Verne
 * @since 2026-12-30
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class KnowledgeDocumentProcessingService {
    private final KnowledgeDocumentProcessingTransactionService transactionService;
    private final FileStorageService fileStorageService;
    private final DocumentParser documentParser;

    public void process(Long documentId) {

        KnowledgeDocument doc =
                transactionService.startProcessing(documentId);

        try (InputStream inputStream =
                     fileStorageService.load(doc.getStoragePath())) {

            ParsedDocument parsed = documentParser.parse(
                    inputStream,
                    doc.getFileName()
            );

            transactionService.completeProcessing(
                    documentId,
                    parsed
            );

            log.info(
                    "Document parsing completed. documentId={}, characters={}",
                    documentId,
                    parsed.characterCount()
            );

        } catch (Exception ex) {

            log.error(
                    "Document processing failed. documentId={}",
                    documentId,
                    ex
            );

            transactionService.markFailed(documentId);

            throw new IllegalStateException(
                    "Document processing failed: " + documentId,
                    ex
            );
        }
    }
}
