package com.verne.knowledge.enums;

/**
 * DocumentFileType
 *
 * @author Verne
 * @since 2026-12-24
 */

/**
 * DocumentFileType
 *
 * @author Verne
 * @since 2026-12-24
 */
public enum DocumentFileType {
    PDF,
    DOCX,
    MD,
    TXT,
    XLSX,
    CSV,
    OTHER;

    public static DocumentFileType fromExtension(String ext) {
        if (ext == null || ext.isBlank()) {
            return OTHER;
        }
        return switch (ext.trim().toUpperCase()) {
            case "PDF" -> PDF;
            case "DOCX", "DOC" -> DOCX;
            case "MD", "MARKDOWN" -> MD;
            case "TXT" -> TXT;
            case "XLSX", "XLS" -> XLSX;
            case "CSV" -> CSV;
            default -> OTHER;
        };
    }
}
