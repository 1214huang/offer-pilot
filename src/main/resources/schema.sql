-- 用户表：登录账号、密码哈希、技能库
CREATE TABLE IF NOT EXISTS app_user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    -- 用户名唯一，注册时查重
    username VARCHAR(64) NOT NULL UNIQUE,
    -- BCrypt 哈希后的密码，不存明文
    password_hash VARCHAR(128) NOT NULL,
    -- 逗号分隔的技能，例如 Java,Spring Boot,MySQL
    skills CLOB,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- JD 匹配记录：每做一次匹配保存一条
CREATE TABLE IF NOT EXISTS jd_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    -- 所属用户，用来做数据隔离
    user_id BIGINT NOT NULL,
    title VARCHAR(128) NOT NULL,
    -- 原始 JD 文本
    raw_text CLOB NOT NULL,
    -- 命中的技能，逗号分隔
    hit_skills CLOB,
    -- 缺失的技能，逗号分隔
    missing_skills CLOB,
    -- 匹配分 0-100
    score INT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_jd_record_user ON jd_record(user_id);

-- 简历诊断记录：每次诊断自动保存，支持历史回看和分数对比
CREATE TABLE IF NOT EXISTS resume_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    -- 所属用户，用来做数据隔离
    user_id BIGINT NOT NULL,
    target_title VARCHAR(128),
    score INT NOT NULL,
    matched_count INT NOT NULL DEFAULT 0,
    missing_count INT NOT NULL DEFAULT 0,
    -- 完整诊断结果 JSON，方便原样回看和导出
    result_json CLOB NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_resume_record_user ON resume_record(user_id);

-- 投递记录：公司、岗位、状态、日期
CREATE TABLE IF NOT EXISTS apply_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    -- 可关联某次 JD 匹配，也可以为空
    jd_id BIGINT,
    company VARCHAR(128) NOT NULL,
    position VARCHAR(128) NOT NULL,
    -- 0 投递 / 1 笔试 / 2 面试 / 3 Offer / 4 拒绝
    status INT NOT NULL,
    applied_at DATE NOT NULL,
    note VARCHAR(255),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_apply_record_user ON apply_record(user_id);
CREATE INDEX IF NOT EXISTS idx_apply_record_status ON apply_record(user_id, status);
