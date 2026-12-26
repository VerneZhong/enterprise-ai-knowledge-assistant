-- =============================================
-- Knowledge Documents
-- =============================================

CREATE TABLE documents (
                           id           BIGSERIAL PRIMARY KEY,
                           title        VARCHAR(255) NOT NULL,
                           file_name    VARCHAR(255),
                           file_type    VARCHAR(64),
                           status       VARCHAR(32) NOT NULL DEFAULT 'DRAFT',
                           storage_path TEXT,
                           version      BIGINT NOT NULL DEFAULT 0,
                           created_at   TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                           updated_at   TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                           deleted      BOOLEAN NOT NULL DEFAULT FALSE
);

-- Active documents index
CREATE INDEX idx_documents_active_status_created
    ON documents (status, created_at DESC)
    WHERE deleted = FALSE;

-- Table and column comments
COMMENT ON TABLE documents IS '知识库文档主表';

COMMENT ON COLUMN documents.id IS '主键';
COMMENT ON COLUMN documents.title IS '文档标题';
COMMENT ON COLUMN documents.file_name IS '文件名';
COMMENT ON COLUMN documents.file_type IS '文件类型';
COMMENT ON COLUMN documents.status IS '处理状态';
COMMENT ON COLUMN documents.storage_path IS '文件存储路径';
COMMENT ON COLUMN documents.version IS '乐观锁版本号';
COMMENT ON COLUMN documents.created_at IS '创建时间';
COMMENT ON COLUMN documents.updated_at IS '更新时间';
COMMENT ON COLUMN documents.deleted IS '删除标识（false=正常，true=已删除）';