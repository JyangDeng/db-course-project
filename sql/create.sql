-- ============================================================
-- 编程竞赛评测系统 · 建库脚本（唯一 DDL 权威来源）
-- 环境：MySQL 5.7+ / 8.0+
-- 顺序：先执行本脚本，再执行 sql/init.sql
-- 注意：脚本会 DROP 并重建 oj_system，只用于开发环境
-- ============================================================

SET NAMES utf8mb4;

DROP DATABASE IF EXISTS oj_system;
CREATE DATABASE oj_system
    DEFAULT CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE oj_system;

-- ------------------------------------------------------------
-- 1. 用户表
-- ------------------------------------------------------------
CREATE TABLE users (
    user_id    INT AUTO_INCREMENT PRIMARY KEY,
    username   VARCHAR(50)  NOT NULL,
    password   VARCHAR(255) NOT NULL COMMENT '演示用明文口令；生产环境必须存加盐哈希',
    email      VARCHAR(100) NULL,
    role       VARCHAR(20)  NOT NULL DEFAULT 'student' COMMENT 'student / admin',
    created_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_users_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户信息表';

-- ------------------------------------------------------------
-- 2. 比赛表（依赖 users）
-- ------------------------------------------------------------
CREATE TABLE contests (
    contest_id  INT AUTO_INCREMENT PRIMARY KEY,
    title       VARCHAR(100) NOT NULL,
    description TEXT         NULL,
    start_time  DATETIME     NOT NULL,
    end_time    DATETIME     NOT NULL,
    creator_id  INT          NOT NULL,
    created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    KEY idx_contests_creator (creator_id),
    KEY idx_contests_time (start_time, end_time),
    CONSTRAINT fk_contests_creator FOREIGN KEY (creator_id)
        REFERENCES users (user_id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='比赛信息表';

-- ------------------------------------------------------------
-- 3. 用户-比赛报名表（依赖 users、contests）
--    用联合唯一键在数据库层防止重复报名，
--    不依赖「应用层先查再插」——那在并发下会漏。
-- ------------------------------------------------------------
CREATE TABLE user_contests (
    id         INT AUTO_INCREMENT PRIMARY KEY,
    user_id    INT      NOT NULL,
    contest_id INT      NOT NULL,
    join_time  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_user_contest (user_id, contest_id),
    CONSTRAINT fk_uc_user FOREIGN KEY (user_id)
        REFERENCES users (user_id) ON DELETE CASCADE,
    CONSTRAINT fk_uc_contest FOREIGN KEY (contest_id)
        REFERENCES contests (contest_id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户报名比赛关系表';

-- ------------------------------------------------------------
-- 4. 题目表
--    created_by 用 ON DELETE SET NULL：作者注销后题目必须保留，
--    这与报名表用 CASCADE 的语义不同，是有意区分的。
-- ------------------------------------------------------------
CREATE TABLE problems (
    problem_id   INT AUTO_INCREMENT PRIMARY KEY,
    title        VARCHAR(100) NOT NULL,
    description  TEXT         NULL,
    difficulty   VARCHAR(20)  NOT NULL DEFAULT 'Easy' COMMENT 'Easy / Medium / Hard',
    time_limit   INT          NOT NULL DEFAULT 1000   COMMENT '时间限制（毫秒）',
    memory_limit INT          NOT NULL DEFAULT 65536  COMMENT '内存限制（KB）',
    created_by   INT          NULL,
    created_at   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_problems_title (title),
    KEY idx_problems_difficulty (difficulty),
    CONSTRAINT fk_problems_author FOREIGN KEY (created_by)
        REFERENCES users (user_id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='题目信息表';

-- ------------------------------------------------------------
-- 5. 提交记录表
-- ------------------------------------------------------------
CREATE TABLE submissions (
    submission_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id       INT         NOT NULL,
    problem_id    INT         NOT NULL,
    code          LONGTEXT    NOT NULL,
    language      VARCHAR(20) NOT NULL,
    status        VARCHAR(20) NOT NULL DEFAULT 'Pending'
                  COMMENT 'Pending / Accepted / Wrong Answer / Time Limit Exceeded / Compile Error',
    exec_time_ms  INT         NULL,
    memory_kb     INT         NULL,
    submit_time   DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    KEY idx_submissions_user_time (user_id, submit_time),
    KEY idx_submissions_problem_status (problem_id, status),
    CONSTRAINT fk_submissions_user FOREIGN KEY (user_id)
        REFERENCES users (user_id) ON DELETE CASCADE,
    CONSTRAINT fk_submissions_problem FOREIGN KEY (problem_id)
        REFERENCES problems (problem_id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='代码提交记录表';

-- ------------------------------------------------------------
-- 6. 判题结果表（按测试点存）
--    submissions 存「这次提交的总状态」，
--    judgements 存「每个测试点的结果」。
--    单测试点时两者可以合并，但多测试点必须拆表，
--    否则一个提交要存 N 组结果，只能拼字符串或加 N 列。
--    原始测试数据（输入/期望输出）不入库：体积大且涉及题目泄漏。
-- ------------------------------------------------------------
CREATE TABLE judgements (
    judgement_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    submission_id BIGINT      NOT NULL,
    test_case_id  INT         NULL COMMENT '测试点序号',
    status        VARCHAR(20) NOT NULL,
    exec_time_ms  INT         NULL,
    memory_kb     INT         NULL,
    message       TEXT        NULL COMMENT '编译错误信息或首个差异摘要',
    judged_at     DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    KEY idx_judgements_submission (submission_id, test_case_id),
    CONSTRAINT fk_judgements_submission FOREIGN KEY (submission_id)
        REFERENCES submissions (submission_id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='详细判题结果表（每测试点一条）';

-- ------------------------------------------------------------
-- 7. 视图：用户排行榜
--    COUNT(DISTINCT ...) 保证同一题多次 AC 只计一次；
--    外层查询用 LEFT JOIN，零提交用户也会出现（0 题）。
-- ------------------------------------------------------------
CREATE OR REPLACE VIEW user_rank_view AS
SELECT
    u.user_id,
    u.username,
    COUNT(DISTINCT CASE WHEN s.status = 'Accepted' THEN s.problem_id END) AS solved_count,
    COALESCE(SUM(CASE WHEN s.status = 'Accepted' THEN s.exec_time_ms END), 0) AS total_exec_ms
FROM users u
LEFT JOIN submissions s ON s.user_id = u.user_id
GROUP BY u.user_id, u.username;

-- ------------------------------------------------------------
-- 8. 视图：题目通过率
--    通过率口径固定在视图里，避免应用层各处写法不一致。
--    NULLIF 处理「零提交」，COALESCE 把 NULL 归零。
-- ------------------------------------------------------------
CREATE OR REPLACE VIEW problem_statistics_view AS
SELECT
    p.problem_id,
    p.title,
    p.difficulty,
    COUNT(s.submission_id) AS total_submit,
    COALESCE(SUM(s.status = 'Accepted'), 0) AS accepted_submit,
    COALESCE(
        ROUND(
            COALESCE(SUM(s.status = 'Accepted'), 0) / NULLIF(COUNT(s.submission_id), 0),
            4
        ),
        0
    ) AS pass_rate
FROM problems p
LEFT JOIN submissions s ON s.problem_id = p.problem_id
GROUP BY p.problem_id, p.title, p.difficulty;
