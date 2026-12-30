package com.verne.knowledge.enums;

/**
 * DocumentStatus
 *
 * @author Verne
 * @since 2026-12-24
 */
public enum DocumentStatus {
    // 文档已创建但未上传
    DRAFT,
    // 已上传
    UPLOADED,
    // 正在解析
    PARSING,
    // 文本解析完成
    PARSED,
    // 已完成向量索引
    INDEXED,
    // 处理失败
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