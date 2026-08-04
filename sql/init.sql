-- 康平路数据库系统：用户表初始化脚本（PostgreSQL）
-- 先创建数据库：CREATE DATABASE kangpinglu;

CREATE TABLE IF NOT EXISTS users (
    id          BIGSERIAL PRIMARY KEY,
    username    VARCHAR(64)  NOT NULL,
    password    VARCHAR(100) NOT NULL,
    nickname    VARCHAR(64),
    email       VARCHAR(128),
    phone       VARCHAR(32),
    role        VARCHAR(32)  NOT NULL DEFAULT '普通用户',
    create_time TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted     SMALLINT     NOT NULL DEFAULT 0
);

COMMENT ON TABLE users IS '用户表';
COMMENT ON COLUMN users.id IS '主键';
COMMENT ON COLUMN users.username IS '登录名';
COMMENT ON COLUMN users.password IS 'BCrypt 加密后的密码';
COMMENT ON COLUMN users.nickname IS '昵称';
COMMENT ON COLUMN users.email IS '邮箱';
COMMENT ON COLUMN users.phone IS '手机号';
COMMENT ON COLUMN users.role IS '角色：管理员/录入员/只读/普通用户';
COMMENT ON COLUMN users.deleted IS '逻辑删除标记：0-未删除，1-已删除';

CREATE INDEX IF NOT EXISTS idx_users_username ON users (username);
