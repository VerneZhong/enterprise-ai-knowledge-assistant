-- =============================================
-- PostgreSQL Extensions
-- =============================================

CREATE EXTENSION IF NOT EXISTS vector;
CREATE EXTENSION IF NOT EXISTS pgcrypto;

-- =============================================
-- Spring AI Vector Store
-- =============================================

CREATE TABLE vector_store (
                              id        UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                              content   TEXT,
                              metadata  JSONB,
                              embedding VECTOR(1536)
);

-- HNSW index for cosine similarity search
CREATE INDEX vector_store_embedding_hnsw_idx
    ON vector_store
        USING hnsw (embedding vector_cosine_ops);

-- Metadata filtering index
CREATE INDEX vector_store_metadata_gin_idx
    ON vector_store
        USING gin (metadata);