-- dmbootAI 基础脚手架建表脚本（PostgreSQL）
-- 与 entity 包下的基础表一一对应；可重复执行（IF NOT EXISTS）。
CREATE TABLE IF NOT EXISTS sys_user (
    id          BIGSERIAL PRIMARY KEY,
    username    VARCHAR(64)  NOT NULL UNIQUE,
    password    VARCHAR(255) NOT NULL,
    nickname    VARCHAR(64),
    email       VARCHAR(128),
    status      INTEGER      NOT NULL DEFAULT 1,
    created_at  TIMESTAMP,
    created_by  VARCHAR(64),
    updated_at  TIMESTAMP,
    updated_by  VARCHAR(64),
    del_flag    INTEGER      NOT NULL DEFAULT 0
);
-- 已有库升级兼容：email 列后加（新建库上面已含，此句幂等无副作用）
ALTER TABLE sys_user ADD COLUMN IF NOT EXISTS email VARCHAR(128);

CREATE TABLE IF NOT EXISTS sys_role (
    id          BIGSERIAL PRIMARY KEY,
    role_name   VARCHAR(64)  NOT NULL,
    role_key    VARCHAR(64)  NOT NULL UNIQUE,
    created_at  TIMESTAMP,
    created_by  VARCHAR(64),
    updated_at  TIMESTAMP,
    updated_by  VARCHAR(64),
    del_flag    INTEGER      NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS sys_permission (
    id          BIGSERIAL PRIMARY KEY,
    parent_id   BIGINT       NOT NULL DEFAULT 0,
    name        VARCHAR(64)  NOT NULL,
    type        INTEGER      NOT NULL DEFAULT 2,
    perms       VARCHAR(128),
    path        VARCHAR(255),
    component   VARCHAR(255),
    created_at  TIMESTAMP,
    created_by  VARCHAR(64),
    updated_at  TIMESTAMP,
    updated_by  VARCHAR(64),
    del_flag    INTEGER      NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS sys_user_role (
    user_id     BIGINT NOT NULL,
    role_id     BIGINT NOT NULL,
    PRIMARY KEY (user_id, role_id)
);

CREATE TABLE IF NOT EXISTS sys_role_permission (
    role_id       BIGINT NOT NULL,
    permission_id BIGINT NOT NULL,
    PRIMARY KEY (role_id, permission_id)
);

CREATE TABLE IF NOT EXISTS audit_log (
    id          BIGSERIAL PRIMARY KEY,
    username    VARCHAR(64),
    role        VARCHAR(64),
    action      VARCHAR(128) NOT NULL,
    target      VARCHAR(255),
    details     TEXT,
    status      VARCHAR(16)  NOT NULL DEFAULT '成功',
    created_at  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- ============================================================
-- Day 1（2026-12-09）：AI 中台 + 绿色建筑业务包 建表
-- 口径（见 day1-scaffold-notes-2026-12-08.md）：
--  * 业务实体表带 BaseEntity 五列（created_at/created_by/updated_at/updated_by/del_flag）；
--  * 追加型表 ai_chat_message / ai_token_usage 只追加审计：仅 created_at，
--    不逻辑删除、不带 updated_*（消息重试走 retry_of_message_id 新行，会话归档隐藏历史）；
--  * 向量列维度钉死 1024（方舟 embedding 请求传 dimensions:1024）；
--    pgvector 可用时建 vector(1024) + HNSW 余弦索引，不可用时自动退化 REAL[]，
--    Day 7 走应用内余弦（见 sql/00-pgvector-check.sql 与 sql/03-pgvector-fallback.sql）。
-- 本段可重复执行：CREATE TABLE/INDEX IF NOT EXISTS + DO 块幂等加列。
-- ============================================================

-- pgvector：尝试安装，失败不中断（退化 REAL[]，下方 DO 块按扩展是否存在决定列类型）
DO $$
BEGIN
    BEGIN
        CREATE EXTENSION IF NOT EXISTS vector;
        RAISE NOTICE 'pgvector: extension vector is available';
    EXCEPTION WHEN OTHERS THEN
        RAISE NOTICE 'pgvector: CREATE EXTENSION failed (%), falling back to REAL[]', SQLERRM;
    END;
END $$;

CREATE TABLE IF NOT EXISTS ai_domain_config (
    id                  BIGSERIAL PRIMARY KEY,
    domain_id           VARCHAR(64)  NOT NULL UNIQUE,
    name                VARCHAR(128) NOT NULL,
    description         VARCHAR(512),
    enabled             INTEGER      NOT NULL DEFAULT 1,
    default_model_tier  VARCHAR(16)  NOT NULL DEFAULT 'fast',
    text2sql_enabled    INTEGER      NOT NULL DEFAULT 0,
    config_json         TEXT,
    created_at          TIMESTAMP,
    created_by          VARCHAR(64),
    updated_at          TIMESTAMP,
    updated_by          VARCHAR(64),
    del_flag            INTEGER      NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS ai_knowledge_doc (
    id              BIGSERIAL PRIMARY KEY,
    domain_id       VARCHAR(64)  NOT NULL,
    title           VARCHAR(255) NOT NULL,
    source_type     VARCHAR(32)  NOT NULL DEFAULT 'upload',
    file_name       VARCHAR(255),
    file_size       BIGINT,
    content_hash    VARCHAR(128),
    status          VARCHAR(32)  NOT NULL DEFAULT 'pending',
    chunk_count     INTEGER      NOT NULL DEFAULT 0,
    error_message   TEXT,
    created_at      TIMESTAMP,
    created_by      VARCHAR(64),
    updated_at      TIMESTAMP,
    updated_by      VARCHAR(64),
    del_flag        INTEGER      NOT NULL DEFAULT 0
);
CREATE INDEX IF NOT EXISTS idx_ai_knowledge_doc_domain ON ai_knowledge_doc (domain_id, status);

CREATE TABLE IF NOT EXISTS ai_knowledge_chunk (
    id              BIGSERIAL PRIMARY KEY,
    doc_id          BIGINT       NOT NULL,
    domain_id       VARCHAR(64)  NOT NULL,
    chunk_index     INTEGER      NOT NULL,
    content         TEXT         NOT NULL,
    embedding_model VARCHAR(128),
    token_count     INTEGER,
    char_count      INTEGER,
    created_at      TIMESTAMP,
    created_by      VARCHAR(64),
    updated_at      TIMESTAMP,
    updated_by      VARCHAR(64),
    del_flag        INTEGER      NOT NULL DEFAULT 0
);
-- embedding 列：pgvector 可用 -> vector(1024)；不可用 -> REAL[]（幂等：已存在则跳过）
DO $$
BEGIN
    IF EXISTS (SELECT 1 FROM pg_extension WHERE extname = 'vector') THEN
        ALTER TABLE ai_knowledge_chunk ADD COLUMN IF NOT EXISTS embedding vector(1024);
        CREATE INDEX IF NOT EXISTS idx_ai_knowledge_chunk_embedding
            ON ai_knowledge_chunk USING hnsw (embedding vector_cosine_ops);
        RAISE NOTICE 'pgvector: ai_knowledge_chunk.embedding = vector(1024) + HNSW index';
    ELSE
        ALTER TABLE ai_knowledge_chunk ADD COLUMN IF NOT EXISTS embedding REAL[];
        RAISE NOTICE 'pgvector unavailable: ai_knowledge_chunk.embedding = REAL[] (Day 7 app-side cosine)';
    END IF;
END $$;
CREATE UNIQUE INDEX IF NOT EXISTS uk_ai_knowledge_chunk_doc_idx
    ON ai_knowledge_chunk (doc_id, chunk_index) WHERE del_flag = 0;
CREATE INDEX IF NOT EXISTS idx_ai_knowledge_chunk_domain ON ai_knowledge_chunk (domain_id);

CREATE TABLE IF NOT EXISTS ai_chat_session (
    id              BIGSERIAL PRIMARY KEY,
    domain_id       VARCHAR(64)  NOT NULL,
    user_id         BIGINT,
    username        VARCHAR(64),
    title           VARCHAR(255),
    status          VARCHAR(32)  NOT NULL DEFAULT 'active',
    last_message_at TIMESTAMP,
    created_at      TIMESTAMP,
    created_by      VARCHAR(64),
    updated_at      TIMESTAMP,
    updated_by      VARCHAR(64),
    del_flag        INTEGER      NOT NULL DEFAULT 0
);
CREATE INDEX IF NOT EXISTS idx_ai_chat_session_user ON ai_chat_session (user_id, domain_id, last_message_at);

-- 追加型：只追加不修改、不逻辑删除（重试 = 新行 + retry_of_message_id 对账）
CREATE TABLE IF NOT EXISTS ai_chat_message (
    id                  BIGSERIAL PRIMARY KEY,
    session_id          BIGINT       NOT NULL,
    role                VARCHAR(16)  NOT NULL,
    content             TEXT,
    tool_calls          TEXT,
    tool_result         TEXT,
    render_type         VARCHAR(16),
    model_tier          VARCHAR(16),
    model_name          VARCHAR(128),
    status              VARCHAR(16)  NOT NULL DEFAULT 'done',
    retry_of_message_id BIGINT,
    prompt_tokens       INTEGER,
    completion_tokens   INTEGER,
    created_at          TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX IF NOT EXISTS idx_ai_chat_message_session ON ai_chat_message (session_id, id);

-- 追加型审计：每次模型调用一行（含兜底/缓存标记），永不删除
CREATE TABLE IF NOT EXISTS ai_token_usage (
    id                BIGSERIAL PRIMARY KEY,
    domain_id         VARCHAR(64),
    session_id        BIGINT,
    message_id        BIGINT,
    user_id           BIGINT,
    username          VARCHAR(64),
    provider          VARCHAR(32),
    model_name        VARCHAR(128),
    model_tier        VARCHAR(16),
    prompt_tokens     INTEGER      NOT NULL DEFAULT 0,
    completion_tokens INTEGER      NOT NULL DEFAULT 0,
    total_tokens      INTEGER      NOT NULL DEFAULT 0,
    latency_ms        BIGINT,
    cache_hit         INTEGER      NOT NULL DEFAULT 0,
    fallback          INTEGER      NOT NULL DEFAULT 0,
    fallback_reason   VARCHAR(255),
    status            VARCHAR(16)  NOT NULL DEFAULT 'success',
    error_code        VARCHAR(64),
    created_at        TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX IF NOT EXISTS idx_ai_token_usage_time ON ai_token_usage (created_at, domain_id);

CREATE TABLE IF NOT EXISTS bld_energy_record (
    id                BIGSERIAL PRIMARY KEY,
    building_id       VARCHAR(64)   NOT NULL,
    building_name     VARCHAR(128),
    record_time       TIMESTAMP     NOT NULL,
    hvac_kwh          NUMERIC(14,3) NOT NULL DEFAULT 0,
    lighting_kwh      NUMERIC(14,3) NOT NULL DEFAULT 0,
    power_kwh         NUMERIC(14,3) NOT NULL DEFAULT 0,
    other_kwh         NUMERIC(14,3) NOT NULL DEFAULT 0,
    total_kwh         NUMERIC(14,3) NOT NULL DEFAULT 0,
    baseline_kwh      NUMERIC(14,3),
    optimized_kwh     NUMERIC(14,3),
    electricity_price NUMERIC(10,4),
    carbon_factor     NUMERIC(10,4),
    created_at        TIMESTAMP,
    created_by        VARCHAR(64),
    updated_at        TIMESTAMP,
    updated_by        VARCHAR(64),
    del_flag          INTEGER       NOT NULL DEFAULT 0
);
CREATE UNIQUE INDEX IF NOT EXISTS uk_bld_energy_building_time
    ON bld_energy_record (building_id, record_time) WHERE del_flag = 0;
CREATE INDEX IF NOT EXISTS idx_bld_energy_time ON bld_energy_record (building_id, record_time);

CREATE TABLE IF NOT EXISTS bld_env_record (
    id                  BIGSERIAL PRIMARY KEY,
    building_id         VARCHAR(64)  NOT NULL,
    building_name       VARCHAR(128),
    floor               VARCHAR(32),
    zone                VARCHAR(64),
    record_time         TIMESTAMP    NOT NULL,
    outdoor_temp        NUMERIC(6,2),
    indoor_temp         NUMERIC(6,2),
    humidity            NUMERIC(6,2),
    co2_ppm             NUMERIC(8,1),
    pm25                NUMERIC(8,2),
    tvoc                NUMERIC(8,3),
    pmv                 NUMERIC(5,2),
    fresh_air_valve_pct NUMERIC(5,2),
    created_at          TIMESTAMP,
    created_by          VARCHAR(64),
    updated_at          TIMESTAMP,
    updated_by          VARCHAR(64),
    del_flag            INTEGER      NOT NULL DEFAULT 0
);
CREATE UNIQUE INDEX IF NOT EXISTS uk_bld_env_building_zone_time
    ON bld_env_record (building_id, floor, zone, record_time) WHERE del_flag = 0;
CREATE INDEX IF NOT EXISTS idx_bld_env_time ON bld_env_record (building_id, record_time);
