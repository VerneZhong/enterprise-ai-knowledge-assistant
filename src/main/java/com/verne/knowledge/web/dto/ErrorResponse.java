package com.verne.knowledge.web.dto;

import java.time.Instant;
import java.util.List;

/**
 * ErrorResponse
 *
 * @author Verne
 * @since 2026-12-24
 */
public record ErrorResponse(
        int status,
        String code,
        String message,
        String path,
        Instant timestamp,
        List<FieldErrorDetail> errors
) {
    public record FieldErrorDetail(String field, String message) {}
}
