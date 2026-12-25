package com.verne.knowledge.service;

import com.verne.knowledge.enums.DocumentFileType;

import java.io.InputStream;
import java.util.List;

/**
 * 解析器抽象 DocumentParser
 *
 * @author Verne
 * @since 2026-12-25
 */
public interface DocumentParser {
    boolean supports(DocumentFileType fileType);

    ParsedDocument parse(InputStream inputStream, String fileName);

    record ParsedDocument(
            String fullText,
            List<ParsedPage> pages
    ) {
    }

    record ParsedPage(
            int pageNumber,
            String text
    ) {
    }
}
