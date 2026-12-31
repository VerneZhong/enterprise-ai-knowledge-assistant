package com.verne.knowledge.controller;

import com.verne.knowledge.service.KnowledgeDocumentProcessingService;
import com.verne.knowledge.storage.DocumentUploadService;
import com.verne.knowledge.web.dto.CreateDocumentRequest;
import com.verne.knowledge.web.dto.DocumentResponse;
import com.verne.knowledge.web.dto.UpdateDocumentRequest;
import com.verne.knowledge.entity.KnowledgeDocument;
import com.verne.knowledge.service.KnowledgeDocumentService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.NoSuchElementException;

/**
 * KnowledgeDocumentController
 *
 * @author Verne
 * @since 2026-12-24
 */
@Validated
@RestController
@RequestMapping("/api/documents")
@RequiredArgsConstructor
public class KnowledgeDocumentController {
    private final KnowledgeDocumentService documentService;
    private final DocumentUploadService documentUploadService;
    private final KnowledgeDocumentProcessingService documentProcessingService;

    /**
     * ドキュメントを作成する
     *
     * @param request 作成リクエスト
     * @return 作成された知識ドキュメントの応答
     */
    @PostMapping
    public ResponseEntity<DocumentResponse> create(@Valid @RequestBody CreateDocumentRequest request) {
        KnowledgeDocument doc = new KnowledgeDocument();
        doc.setTitle(request.title());

        KnowledgeDocument saved = documentService.create(doc);
        return ResponseEntity.status(HttpStatus.CREATED).body(DocumentResponse.from(saved));
    }

    /**
     * 知識ドキュメントを ID で取得する
     *
     * @param id 知識ドキュメント ID
     * @return 知識ドキュメントの応答
     */
    @GetMapping("/{id}")
    public DocumentResponse getById(@PathVariable @Positive(message = "id must be positive") Long id) {
        KnowledgeDocument doc = documentService.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Document not found: " + id));
        return DocumentResponse.from(doc);
    }

    /**
     * 知識ドキュメントのページングを取得する
     *
     * @param status   知識ドキュメントのステータス（オプション）
     * @param pageable ぺージング情報（ページ番号、ページサイズ、ソート順など）
     * @return 知識ドキュメントのページング応答
     */
    @GetMapping
    public Page<DocumentResponse> page(
            @RequestParam(required = false) String status,
            @PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        return documentService.pageDocuments(status, pageable).map(DocumentResponse::from);
    }

    /**
     * 知識ドキュメントを更新する
     *
     * @param id      知識ドキュメント ID
     * @param request 更新リクエスト
     * @return 更新された知識ドキュメントの応答
     */
    @PutMapping("/{id}")
    public DocumentResponse update(
            @PathVariable @Positive(message = "id must be positive") Long id,
            @Valid @RequestBody UpdateDocumentRequest request
    ) {
        KnowledgeDocument patch = new KnowledgeDocument();
        patch.setTitle(request.title() == null ? null : request.title().trim());
        return DocumentResponse.from(documentService.update(id, patch));
    }

    /**
     * 更新知識ドキュメントのステータス
     *
     * @param id     知識ドキュメント ID
     * @param status 新のステータス
     * @return 更新された知識ドキュメントの応答
     */
    @PatchMapping("/{id}/status")
    public DocumentResponse updateStatus(
            @PathVariable @Positive(message = "id must be positive") Long id,
            @RequestParam @NotBlank(message = "status must not be blank") String status
    ) {
        return DocumentResponse.from(documentService.updateStatus(id, status));
    }

    /**
     * 知識ドキュメントを削除する（ソフトデリート）
     *
     * @param id 知識ドキュメント ID
     * @return 无内容応答
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable @Positive Long id) {
        documentService.softDelete(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * アップロードされたファイルを知識ドキュメントに関連付ける
     *
     * @param id   知識ドキュメント ID
     * @param file アップロードするファイル
     * @return 上传後の知識ドキュメント応答
     */
    @PostMapping(value = "/{id}/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public DocumentResponse upload(
            @PathVariable @Positive(message = "id must be positive") Long id,
            @RequestParam("file") MultipartFile file
    ) {
        return DocumentResponse.from(documentUploadService.upload(id, file));
    }

    /**
     * 知識ドキュメントを処理する（例：テキスト抽出、要約生成など）
     *
     * @param id 知識ドキュメント ID
     * @return 無内容応答
     */
    @PostMapping("/{id}/process")
    public ResponseEntity<Void> process(@PathVariable @Positive Long id) {
        documentProcessingService.process(id);
        return ResponseEntity.accepted().build();
    }
}
