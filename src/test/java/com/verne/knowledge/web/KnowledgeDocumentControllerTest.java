package com.verne.knowledge.web;

import com.verne.knowledge.controller.KnowledgeDocumentController;
import com.verne.knowledge.entity.KnowledgeDocument;
import com.verne.knowledge.enums.DocumentFileType;
import com.verne.knowledge.enums.DocumentStatus;
import com.verne.knowledge.service.KnowledgeDocumentService;
import com.verne.knowledge.web.error.GlobalExceptionHandler;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
/**
 * KnowledgeDocumentControllerTest
 *
 * @author Verne
 * @since 2026-12-24
 */
@WebMvcTest(KnowledgeDocumentController.class)
@Import(GlobalExceptionHandler.class)
public class KnowledgeDocumentControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private KnowledgeDocumentService documentService;

    // ==================== 200 / 201 正常响应 ====================
    @Test
    void getById_shouldReturn200AndDocumentResponse() throws Exception {
        KnowledgeDocument doc = sampleDocument(1L, "报销制度", "expense.pdf", DocumentFileType.PDF, DocumentStatus.INDEXED);
        when(documentService.findById(1L)).thenReturn(Optional.of(doc));

        mockMvc.perform(get("/api/documents/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("报销制度"))
                .andExpect(jsonPath("$.status").value("INDEXED"))
                .andExpect(jsonPath("$.deleted").doesNotExist());
    }

    @Test
    void page_shouldReturn200AndPagedResponse() throws Exception {
        KnowledgeDocument doc = sampleDocument(2L, "入职清单", "onboarding.txt", DocumentFileType.TXT, DocumentStatus.UPLOADED);
        Page<KnowledgeDocument> page = new PageImpl<>(List.of(doc));
        when(documentService.pageDocuments(eq("UPLOADED"), any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/api/documents").param("status", "UPLOADED"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(2))
                .andExpect(jsonPath("$.content[0].fileType").value("TXT"));
    }

    @Test
    void create_shouldReturn201AndTrimmedPayload() throws Exception {
        KnowledgeDocument saved = sampleDocument(10L, "安全指南", "security.pdf", DocumentFileType.PDF, DocumentStatus.UPLOADED);
        when(documentService.create(any(KnowledgeDocument.class))).thenReturn(saved);

        mockMvc.perform(post("/api/documents")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "  安全指南  ",
                                  "fileName": "  security.pdf  "
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.status").value("UPLOADED"));

        verify(documentService).create(any(KnowledgeDocument.class));
    }

    // ==================== 400 参数 / 枚举 / JSON 校验失败 ====================

    @Test
    void create_shouldReturn400WhenBlankFields() throws Exception {
        mockMvc.perform(post("/api/documents")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "   ",
                                  "fileName": ""
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.errors.length()").value(2));
    }

    @Test
    void create_shouldReturn400WhenInvalidEnumJson() throws Exception {
        mockMvc.perform(post("/api/documents")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "测试",
                                  "fileName": "a.pdf",
                                  "fileType": "UNKNOWN_TYPE"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("MALFORMED_REQUEST"));
    }

    @Test
    void getById_shouldReturn400WhenIdNotPositive() throws Exception {
        mockMvc.perform(get("/api/documents/0"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("CONSTRAINT_VIOLATION"));
    }

    @Test
    void updateStatus_shouldReturn400WhenServiceRejectsStatusString() throws Exception {
        when(documentService.updateStatus(1L, "BAD_STATUS"))
                .thenThrow(new IllegalArgumentException("Unknown document status: BAD_STATUS"));

        mockMvc.perform(patch("/api/documents/1/status").param("status", "BAD_STATUS"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_ARGUMENT"));
    }

    // ==================== 404 不存在或已软删除 ====================

    @Test
    void getById_shouldReturn404WhenNotFoundOrDeleted() throws Exception {
        when(documentService.findById(99L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/documents/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"));
    }

    @Test
    void updateStatus_shouldReturn404WhenDocumentMissing() throws Exception {
        when(documentService.updateStatus(99L, "PARSING"))
                .thenThrow(new NoSuchElementException("Document not found: 99"));

        mockMvc.perform(patch("/api/documents/99/status").param("status", "PARSING"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"));
    }

    // ==================== 409 非法状态流转 ====================

    @Test
    void updateStatus_shouldReturn409WhenTransitionInvalid() throws Exception {
        when(documentService.updateStatus(1L, "PARSING"))
                .thenThrow(new IllegalStateException("Invalid document status transition: INDEXED -> PARSING"));

        mockMvc.perform(patch("/api/documents/1/status").param("status", "PARSING"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("INVALID_STATE_TRANSITION"));
    }

    private KnowledgeDocument sampleDocument(
            Long id,
            String title,
            String fileName,
            DocumentFileType fileType,
            DocumentStatus status
    ) {
        KnowledgeDocument doc = new KnowledgeDocument();
        doc.setId(id);
        doc.setTitle(title);
        doc.setFileName(fileName);
        doc.setFileType(fileType);
        doc.setStatus(status);
        doc.setDeleted(false);
        doc.setCreatedAt(LocalDateTime.of(2026, 12, 1, 10, 0));
        doc.setUpdatedAt(LocalDateTime.of(2026, 12, 1, 10, 5));
        return doc;
    }
}
