package com.verne.knowledge.storage;

import com.verne.knowledge.enums.DocumentFileType;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;

/**
 * ストレージインターフェース FileStorageService
 *
 * @author Verne
 * @since 2026-12-25
 */
public interface FileStorageService {

    /**
     * ドキュメントファイルをストレージに保存する
     *
     * @param documentId ドキュメントID
     * @param file       アップロードされたファイル
     * @return 保存されたファイルの情報
     */
    StoredFile store(Long documentId, MultipartFile file);

    /**
     * ストレージからドキュメントファイルを削除する
     *
     * @param storageKey ストレージキー
     */
    void deleteQuietly(String storageKey);

    /**
     * ストレージからドキュメントファイルを読み込む
     *
     * @param storageKey ストレージキー
     * @return ドキュメントファイルの入力ストリーム
     */
    InputStream load(String storageKey);

    /**
     * ストレージに保存されたファイルの情報を表すレコード
     *
     * @param originalFileName 元のファイル名
     * @param storageKey       ストレージキー
     * @param fileType         ファイルタイプ
     * @param sizeBytes        ファイルサイズ（バイト単位）
     */
    record StoredFile(
            String originalFileName,
            String storageKey,
            DocumentFileType fileType,
            long sizeBytes
    ) {
    }
}
