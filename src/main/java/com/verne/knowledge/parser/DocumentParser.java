package com.verne.knowledge.parser;

import java.nio.file.Path;

/**
 * DocumentParser 定义统一的文档解析接口，支持多种文档格式的解析。
 *
 * @author Verne
 * @since 2026-12-28
 */
public interface DocumentParser {
    /**
     * 解析文档文件，返回解析结果。
     *
     * @param filePath 文档文件路径
     * @return 解析结果
     */
    ParsedDocument parse(Path filePath);
}
