package com.verne.knowledge.web.dto;

import com.verne.knowledge.enums.DocumentFileType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * CreateDocumentRequest
 *
 * @author Verne
 * @since 2026-12-24
 */
public record CreateDocumentRequest(
        @NotBlank(message = "title must not be blank")
        @Size(max = 255, message = "title must be at most 255 characters")
        String title,
        @NotBlank(message = "fileName must not be blank")
        @Size(max = 255, message = "fileName must be at most 255 characters")
        String fileName,
        DocumentFileType fileType) {
}
