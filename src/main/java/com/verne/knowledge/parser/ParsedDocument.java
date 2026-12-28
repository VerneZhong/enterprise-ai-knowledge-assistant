package com.verne.knowledge.parser;

import java.util.Map;

/**
 * ParsedDocument 定义统一解析结果
 *
 * @author Verne
 * @since 2026-12-28
 */
public record ParsedDocument(
        String text,
        String contentType,
        Map<String, Object> metadata,
        int characterCount) {
}
