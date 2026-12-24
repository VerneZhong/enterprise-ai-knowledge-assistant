package com.verne.knowledge.web.dto;

import com.verne.knowledge.enums.DocumentFileType;
import com.verne.knowledge.enums.DocumentStatus;
import jakarta.validation.constraints.Size;

/**
 * UpdateDocumentRequest
 *
 * @author Verne
 * @since 2026-12-24
 */
public record UpdateDocumentRequest(
        @Size(min = 1, max = 255, message = "title must be between 1 and 255 characters")
        String title,
        @Size(min = 1, max = 255, message = "fileName must be between 1 and 255 characters")
        String fileName,
        DocumentFileType fileType,
        DocumentStatus status) {
}
