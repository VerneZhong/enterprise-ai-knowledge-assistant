package com.verne.knowledge.web;

import com.verne.knowledge.parser.DocumentParser;
import com.verne.knowledge.parser.ParsedDocument;
import com.verne.knowledge.parser.TikaDocumentParser;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

/**
 * TikaDocumentParserTest
 *
 * @author Verne
 * @since 2026-12-28
 */
public class TikaDocumentParserTest {
    private final DocumentParser parser = new TikaDocumentParser();

    @Test
    void shouldExtractTextFromPdf() {

        Path filePath = Path.of("src/test/resources/sample.pdf");

        ParsedDocument result = parser.parse(filePath);

        assertThat(result.text()).isNotBlank();
        assertThat(result.contentType()).contains("pdf");
        assertThat(result.characterCount()).isGreaterThan(0);
    }

    @Test
    void shouldExtractTextFromDocx() {

        Path filePath = Path.of("src/test/resources/sample.docx");

        ParsedDocument result = parser.parse(filePath);

        assertThat(result.text()).isNotBlank();
        assertThat(result.contentType()).contains("wordprocessingml");
    }

}
