-- 1. 建表（storagePath 置于 status 之后，类型为 TEXT）
CREATE TABLE documents (
                           id             BIGSERIAL    PRIMARY KEY,
                           title          VARCHAR(255) NOT NULL,
                           file_name      VARCHAR(255) NOT NULL,
                           file_type      VARCHAR(64)  NOT NULL,
                           status         VARCHAR(32)  NOT NULL,
                           storage_path  TEXT         NOT NULL DEFAULT '',
                           created_at     TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
                           updated_at     TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
                           deleted        BOOLEAN      NOT NULL DEFAULT FALSE
);

-- 2. 索引
CREATE INDEX idx_documents_active_status_created
    ON documents (status, created_at DESC)
    WHERE deleted = FALSE;

ALTER TABLE documents
    ADD COLUMN version BIGINT NOT NULL DEFAULT 0;

-- 3. 表与字段注释
COMMENT ON TABLE documents IS '知识库文档主表';
COMMENT ON COLUMN documents.id IS '主键';
COMMENT ON COLUMN documents.title IS '文档标题';
COMMENT ON COLUMN documents.file_name IS '文件名';
COMMENT ON COLUMN documents.file_type IS '文件类型';
COMMENT ON COLUMN documents.status IS '处理状态';
COMMENT ON COLUMN documents.storage_path IS '文件存储路径';
COMMENT ON COLUMN documents.created_at IS '创建时间';
COMMENT ON COLUMN documents.updated_at IS '更新时间';
COMMENT ON COLUMN documents.deleted IS '删除标识（false=正常，true=已删除）';
COMMENT ON COLUMN documents.version IS '版本号';

-- 4. 插入 12 条测试数据（含正常状态、失败状态、已删除记录）
INSERT INTO documents (
    title,
    file_name,
    file_type,
    status,
    storage_path,
    created_at,
    updated_at,
    deleted
)
VALUES
    ('2026年员工报销制度', 'expense-policy-2026.pdf', 'PDF', 'INDEXED', '/docs/2026/policy/expense-policy-2026.pdf', NOW() - INTERVAL '10 days', NOW() - INTERVAL '9 days', FALSE),
    ('IT资产领用与归还规范', 'it-asset-guide.docx', 'DOCX', 'INDEXED', '/docs/2026/it/it-asset-guide.docx', NOW() - INTERVAL '9 days', NOW() - INTERVAL '8 days', FALSE),
    ('知识库接入排障手册', 'rag-troubleshooting.md', 'MD', 'INDEXED', '/docs/2026/kb/rag-troubleshooting.md', NOW() - INTERVAL '8 days', NOW() - INTERVAL '7 days', FALSE),
    ('Q4销售指标明细表', 'q4-sales-metrics.xlsx', 'XLSX', 'PARSING', '/docs/2026/sales/q4-sales-metrics.xlsx', NOW() - INTERVAL '3 days', NOW() - INTERVAL '2 hours', FALSE),
    ('客服工单导出样本', 'tickets-sample.csv', 'CSV', 'PARSING', '/docs/2026/support/tickets-sample.csv', NOW() - INTERVAL '2 days', NOW() - INTERVAL '30 minutes', FALSE),
    ('新员工入职培训清单', 'onboarding-checklist.txt', 'TXT', 'UPLOADED', '/docs/2026/hr/onboarding-checklist.txt', NOW() - INTERVAL '1 day', NOW() - INTERVAL '1 day', FALSE),
    ('法务合同模板V3', 'contract-v3.pdf', 'PDF', 'UPLOADED', '/docs/2026/legal/contract-v3.pdf', NOW() - INTERVAL '6 hours', NOW() - INTERVAL '6 hours', FALSE),
    ('加密财务年报（待解锁）', 'annual-report-encrypted.pdf', 'PDF', 'FAILED', '/docs/2026/finance/annual-report-encrypted.pdf', NOW() - INTERVAL '4 days', NOW() - INTERVAL '3 days', FALSE),
    ('损坏的旧版架构图说明', 'legacy-arch-notes.docx', 'DOCX', 'FAILED', '/docs/2026/arch/legacy-arch-notes.docx', NOW() - INTERVAL '5 days', NOW() - INTERVAL '4 days', FALSE),
    ('历史差旅补贴标准', 'travel-2024.pdf', 'PDF', 'INDEXED', '/docs/archive/2024/travel-2024.pdf', NOW() - INTERVAL '30 days', NOW() - INTERVAL '25 days', TRUE),
    ('废弃接口联调记录', 'api-debug-old.txt', 'TXT', 'FAILED', '/docs/archive/dev/api-debug-old.txt', NOW() - INTERVAL '20 days', NOW() - INTERVAL '18 days', TRUE),
    ('未命名草稿文件', 'draft-01.md', 'MD', 'UPLOADED', '/docs/drafts/draft-01.md', NOW() - INTERVAL '12 days', NOW() - INTERVAL '12 days', TRUE);

-- 2. 若 SQL 中显式指定了 id，执行下面这句校准序列（当前未指定 id，仅作备用参考）
SELECT setval(pg_get_serial_sequence('documents', 'id'), COALESCE((SELECT MAX(id) FROM documents), 1), TRUE);


-- 1. 启用 pgvector 扩展（视数据库权限，部分托管库需提前在控制台开启）
CREATE EXTENSION IF NOT EXISTS vector;
CREATE EXTENSION IF NOT EXISTS pgcrypto;

-- 2. Spring AI PgVectorStore 默认表结构
CREATE TABLE IF NOT EXISTS vector_store (
                                            id        UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                                            content   TEXT,
                                            metadata  JSONB,
                                            embedding VECTOR(1536) -- 按实际 Embedding 模型维度修改，如 1024 / 1536 / 3072
);

-- 3. 向量检索索引（HNSW 适合召回率与查询延迟平衡；数据量极小时也可先不建或用 IVFFlat）
CREATE INDEX IF NOT EXISTS vector_store_embedding_hnsw_idx
    ON vector_store
        USING hnsw (embedding vector_cosine_ops);

-- 4. metadata 常用过滤索引（如按 document_id、file_name、page 筛选）
CREATE INDEX IF NOT EXISTS vector_store_metadata_gin_idx
    ON vector_store
        USING gin (metadata);

select * from vector_store;