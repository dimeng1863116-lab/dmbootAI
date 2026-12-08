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
