package com.verne.knowledge.util;

import com.verne.knowledge.enums.DocumentFileType;
import org.springframework.util.StringUtils;

import java.nio.file.Path;
import java.util.Locale;
import java.util.Set;

/**
 * FileUtils
 *
 * @author Verne
 * @since 2026-12-25
 */
public class FileUtils {

    private static final Set<String> DOCX_CONTENT_TYPES = Set.of(
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
            "application/octet-stream"
    );

    public static String normalizePrefix(String rawPrefix) {
        if (!StringUtils.hasText(rawPrefix)) {
            return "";
        }
        return rawPrefix.replaceAll("^/+|/+$", "");
    }

    public static String extractExtension(String fileName) {
        int dot = fileName.lastIndexOf('.');
        if (dot < 0 || dot == fileName.length() - 1) {
            throw new IllegalArgumentException("File must have a valid extension (pdf or docx)");
        }
        return fileName.substring(dot + 1).toLowerCase(Locale.ROOT);
    }

    public static DocumentFileType resolveAndValidateType(String ext, String contentType) {
        String normalizedCt = contentType == null ? "" : contentType.toLowerCase(Locale.ROOT);
        return switch (ext) {
            case "pdf" -> {
                if (!normalizedCt.isBlank()
                        && !"application/pdf".equals(normalizedCt)
                        && !"application/octet-stream".equals(normalizedCt)) {
                    throw new IllegalArgumentException("Invalid Content-Type for PDF: " + contentType);
                }
                yield DocumentFileType.PDF;
            }
            case "docx" -> {
                if (!normalizedCt.isBlank() && !DOCX_CONTENT_TYPES.contains(normalizedCt)) {
                    throw new IllegalArgumentException("Invalid Content-Type for DOCX: " + contentType);
                }
                yield DocumentFileType.DOCX;
            }
            default -> throw new IllegalArgumentException("Unsupported file type: ." + ext + " (only PDF and DOCX are allowed)");
        };
    }

    public static void ensureInsideRoot(Path candidate, Path base) {
        if (!candidate.startsWith(base)) {
            throw new IllegalArgumentException("Invalid storage path");
        }
    }

    public static String resolveContentType(DocumentFileType fileType, String contentType) {
        if (StringUtils.hasText(contentType)) {
            return contentType;
        }
        return switch (fileType) {
            case PDF -> "application/pdf";
            case DOCX -> "application/vnd.openxmlformats-officedocument.wordprocessingml.document";
            default -> "application/octet-stream";
        };
    }
}
