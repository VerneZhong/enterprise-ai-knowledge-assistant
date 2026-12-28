package com.verne.knowledge.parser;

import lombok.extern.slf4j.Slf4j;
import org.apache.tika.exception.TikaException;
import org.apache.tika.io.TikaInputStream;
import org.apache.tika.metadata.Metadata;
import org.apache.tika.metadata.TikaCoreProperties;
import org.apache.tika.parser.AutoDetectParser;
import org.apache.tika.parser.ParseContext;
import org.apache.tika.sax.BodyContentHandler;
import org.springframework.stereotype.Component;
import org.xml.sax.SAXException;

import java.io.IOException;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

/**
 * TikaDocumentParser 使用 Apache Tika 解析文档内容，支持多种文档格式。
 *
 * @author Verne
 * @since 2026-12-28
 */
@Slf4j
@Component
public class TikaDocumentParser implements DocumentParser {

    // AutoDetectParser 是 Tika 提供的一个自动检测文件类型并解析的解析器
    private final AutoDetectParser parser = new AutoDetectParser();

    @Override
    public ParsedDocument parse(Path filePath) {
        if (filePath == null) {
            throw new IllegalArgumentException("filePath must not be null");
        }

        // 创建 Metadata 对象，用于存储文档的元数据
        Metadata metadata = new Metadata();

        // 帮助Tika识别文件类型
        metadata.set(TikaCoreProperties.RESOURCE_NAME_KEY, filePath.getFileName().toString());

        // -1 表示不限制提取文本的字符数
        BodyContentHandler handler = new BodyContentHandler(-1);

        // 使用 TikaInputStream 读取文件内容，并进行解析
        try (TikaInputStream input = TikaInputStream.get(filePath)) {

            parser.parse(input, handler, metadata, new ParseContext());

            String text = handler.toString().trim();

            if (text.isBlank()) {
                throw new IllegalStateException(
                        "No text content extracted from file: " + filePath
                );
            }

            String contentType = metadata.get(Metadata.CONTENT_TYPE);

            Map<String, Object> metadataMap = extractMetadata(metadata);

            return new ParsedDocument(text, contentType, metadataMap, text.length());

        } catch (IOException | SAXException | TikaException ex) {
            log.error("Failed to parse document: {}", filePath, ex);
            throw new IllegalStateException("Failed to parse document: " + filePath, ex);
        }
    }

    private Map<String, Object> extractMetadata(Metadata metadata) {
        // 将Metadata转换为Map<String, Object>
        Map<String, Object> metadataMap = new HashMap<>();

        for (String name : metadata.names()) {
            String[] values = metadata.getValues(name);
            if (values.length == 1) {
                metadataMap.put(name, values[0]);
            } else {
                metadataMap.put(name, values);
            }
        }
        return metadataMap;
    }
}
