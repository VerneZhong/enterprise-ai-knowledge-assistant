-- =============================================
-- Document Contents
-- =============================================

CREATE TABLE document_contents
(
    document_id     BIGINT PRIMARY KEY,
    extracted_text  TEXT      NOT NULL,
    content_type    VARCHAR(255),
    character_count INTEGER   NOT NULL DEFAULT 0,
    metadata        JSONB     NOT NULL DEFAULT '{}'::jsonb,
    parser_version  VARCHAR(32),
    parsed_at       TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_document_contents_document
        FOREIGN KEY (document_id)
            REFERENCES documents (id)
            ON DELETE CASCADE,

    CONSTRAINT chk_document_contents_character_count
        CHECK (character_count >= 0)
);

-- Table and column comments
COMMENT ON TABLE document_contents IS '文档解析内容表';
COMMENT ON COLUMN document_contents.document_id IS '关联文档ID';
COMMENT ON COLUMN document_contents.extracted_text IS 'Tika提取的原始文本';
COMMENT ON COLUMN document_contents.content_type IS '解析识别的MIME类型';
COMMENT ON COLUMN document_contents.character_count IS '提取文本的字符数量';
COMMENT ON COLUMN document_contents.metadata IS '文档解析元数据（JSON格式）';
COMMENT ON COLUMN document_contents.parser_version IS '解析器版本';
COMMENT ON COLUMN document_contents.parsed_at IS '解析完成时间';