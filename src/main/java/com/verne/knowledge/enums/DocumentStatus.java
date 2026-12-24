package com.verne.knowledge.enums;

/**
 * DocumentStatus
 *
 * @author Verne
 * @since 2026-12-24
 */
public enum DocumentStatus {
    // 已上传 / 待处理
    UPLOADED,
    // 解析与向量化中
    PARSING,
    // 已入库可检索
    INDEXED,
    // 处理失败
    FAILED;

    public boolean canTransitionTo(DocumentStatus target) {
        return switch (this) {
            case UPLOADED -> target == PARSING || target == FAILED;
            case PARSING -> target == INDEXED || target == FAILED;
            case FAILED -> target == PARSING;
            case INDEXED -> false;
        };
    }
}