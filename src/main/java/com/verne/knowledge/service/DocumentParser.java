package com.verne.knowledge.service;

import java.nio.file.Path;
import java.util.Map;

/**
 * 解析器抽象 DocumentParser
 *
 * @author Verne
 * @since 2026-12-25
 */
public interface DocumentParser {
    ParsedDocument parse(Path filePath);

    record ParsedDocument(
            String text,
            String contentType,
            Map<String, Object> metadata
    ) {
    }
}
