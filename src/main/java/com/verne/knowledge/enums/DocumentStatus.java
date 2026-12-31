package com.verne.knowledge.enums;

/**
 * DocumentStatus
 *
 * @author Verne
 * @since 2026-12-24
 */
public enum DocumentStatus {
    // ドキュメント作成済み、まだアップロードされていない状態
    DRAFT,
    // ドキュメントがアップロードされ、処理待ちの状態
    UPLOADED,
    // ドキュメントの解析中
    PARSING,
    // ドキュメントの解析が完了し、テキスト抽出や要約生成などの処理が完了した状態
    PARSED,
    // ドキュメントのベクトルインデックスが完了した状態
    INDEXED,
    // ドキュメントの処理が失敗した状態
    FAILED;

    public boolean canTransitionTo(DocumentStatus target) {
        if (target == null || this == target) {
            return false;
        }

        return switch (this) {
            case DRAFT -> target == UPLOADED;
            case UPLOADED -> target == PARSING || target == FAILED;
            case PARSING -> target == PARSED || target == FAILED;
            case PARSED -> target == INDEXED || target == FAILED;
            case FAILED -> target == PARSING;
            case INDEXED -> false;
        };
    }
}