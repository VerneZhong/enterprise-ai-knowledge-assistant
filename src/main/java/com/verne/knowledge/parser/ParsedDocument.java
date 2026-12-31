package com.verne.knowledge.parser;

import java.util.Map;

/**
 * ParsedDocument 解析結果の定義を統一する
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
