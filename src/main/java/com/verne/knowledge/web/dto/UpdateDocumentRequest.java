package com.verne.knowledge.web.dto;

import jakarta.validation.constraints.Size;

/**
 * UpdateDocumentRequest
 *
 * @author Verne
 * @since 2026-12-24
 */
public record UpdateDocumentRequest(
        @Size(min = 1, max = 255, message = "title must be between 1 and 255 characters")
        String title) {
}
