package com.verne.knowledge.parser;

import lombok.extern.slf4j.Slf4j;
import org.apache.tika.exception.TikaException;
import org.apache.tika.metadata.Metadata;
import org.apache.tika.metadata.TikaCoreProperties;
import org.apache.tika.parser.AutoDetectParser;
import org.apache.tika.parser.ParseContext;
import org.apache.tika.sax.BodyContentHandler;
import org.springframework.stereotype.Component;
import org.xml.sax.SAXException;

import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

/**
 * TikaDocumentParser Apache Tikaを使用してドキュメントの内容を解析する。多様なドキュメント形式に対応している。
 *
 * @author Verne
 * @since 2026-12-28
 */
@Slf4j
@Component
public class TikaDocumentParser implements DocumentParser {

    // AutoDetectParserは、Tikaが提供する、ファイルの種類を自動検出し、解析を行うパーサーです。
    private final AutoDetectParser parser = new AutoDetectParser();

    @Override
    public ParsedDocument parse(InputStream inputStream, String fileName) {
        if (inputStream == null) {
            throw new IllegalArgumentException("inputStream must not be null");
        }

        // ドキュメントのメタデータを格納するためのMetadataオブジェクトを作成する
        Metadata metadata = new Metadata();

        // Tikaによるファイルタイプの識別を支援する
        metadata.set(TikaCoreProperties.RESOURCE_NAME_KEY, fileName);

        // -1 は、抽出するテキストの文字数に制限がないことを示します。
        BodyContentHandler handler = new BodyContentHandler(-1);

        // TikaInputStreamを使用してファイルの内容を読み込み、解析を行う
        try {

            parser.parse(inputStream, handler, metadata, new ParseContext());

            String text = handler.toString().trim();

            if (text.isBlank()) {
                throw new IllegalStateException(
                        "No text content extracted from file: " + fileName
                );
            }

            String contentType = metadata.get(Metadata.CONTENT_TYPE);

            Map<String, Object> metadataMap = extractMetadata(metadata);

            return new ParsedDocument(text, contentType, metadataMap, text.length());

        } catch (IOException | SAXException | TikaException ex) {
            log.error("Failed to parse document: {}", fileName, ex);
            throw new IllegalStateException("Failed to parse document: " + fileName, ex);
        }
    }

    private Map<String, Object> extractMetadata(Metadata metadata) {
        // メタデータをMap<String, Object>に変換する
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
