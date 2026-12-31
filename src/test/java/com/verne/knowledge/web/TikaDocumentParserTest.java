package com.verne.knowledge.web;

import com.verne.knowledge.parser.DocumentParser;
import com.verne.knowledge.parser.ParsedDocument;
import com.verne.knowledge.parser.TikaDocumentParser;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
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
    void shouldExtractTextFromPdf() throws IOException {

        Path filePath = Path.of("src/test/resources/sample.pdf");
        String fileName = filePath.getFileName().toString();

        ParsedDocument result = parser.parse(Files.newInputStream(filePath), fileName);

        assertThat(result.text()).isNotBlank();
        assertThat(result.contentType()).contains("pdf");
        assertThat(result.characterCount()).isGreaterThan(0);
    }

    @Test
    void shouldExtractTextFromDocx() throws IOException {

        Path filePath = Path.of("src/test/resources/sample.docx");
        String fileName = filePath.getFileName().toString();

        ParsedDocument result = parser.parse(Files.newInputStream(filePath), fileName);

        assertThat(result.text()).isNotBlank();
        assertThat(result.contentType()).contains("wordprocessingml");
    }

}
