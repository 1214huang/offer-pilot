-- 演示账号：demo / demo123456
INSERT INTO app_user (username, password_hash, skills, created_at) VALUES
('demo', '$2a$10$RXBslQSDGVkzJgeEanLQcee6BR6QKt7jlVA/H5YKaxcor55V0lsUe', 'Java,Spring Boot,MySQL,Redis', CURRENT_TIMESTAMP);

-- 一条岗位匹配历史
INSERT INTO jd_record (user_id, title, raw_text, hit_skills, missing_skills, score, created_at) VALUES
(1, 'Java 后端开发实习生',
 '负责后端服务开发，要求熟悉 Java、Spring Boot、MySQL、Redis，了解 Kafka、Docker、微服务，有高并发经验。',
 'Java,Spring Boot,MySQL',
 'Redis,Kafka,Docker,微服务,高并发',
 60, CURRENT_TIMESTAMP);

-- 三条投递记录：日期相对当前时间生成，打开看板时本周节奏和趋势始终有数据
INSERT INTO apply_record (user_id, jd_id, company, position, status, applied_at, note, created_at, updated_at) VALUES
(1, 1, '字节跳动', 'Java 后端实习', 1, DATEADD('DAY', -1, CURRENT_DATE), '官网投递', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(1, 1, '腾讯', '后台开发实习', 2, DATEADD('DAY', -6, CURRENT_DATE), '一面', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(1, 1, '美团', 'Java 开发实习', 3, DATEADD('DAY', -12, CURRENT_DATE), 'Offer', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);
