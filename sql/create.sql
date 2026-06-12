-- ============================================================
-- 编程竞赛评测数据库系统 - 修正版建库脚本
-- 适用环境: MySQL 5.7+ / 8.0+
-- ============================================================

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- 1. 创建数据库
-- ----------------------------
DROP DATABASE IF EXISTS oj_system;
CREATE DATABASE oj_system
    DEFAULT CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE oj_system;

-- ----------------------------
-- 2. 用户表 (先创建父表)
-- ----------------------------
DROP TABLE IF EXISTS users;
CREATE TABLE users (
    user_id INT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(255) NOT NULL COMMENT '密码(加密后)',
    email VARCHAR(100) COMMENT '邮箱',
    role ENUM('user', 'admin') DEFAULT 'user' COMMENT '角色',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户信息表';

-- ----------------------------
-- 3. 比赛表 (依赖 users 表)
-- ----------------------------
DROP TABLE IF EXISTS contests;
CREATE TABLE contests (
    contest_id INT PRIMARY KEY AUTO_INCREMENT COMMENT '比赛ID',
    title VARCHAR(100) NOT NULL COMMENT '比赛标题',
    description TEXT COMMENT '比赛描述',
    start_time DATETIME NOT NULL COMMENT '开始时间',
    end_time DATETIME NOT NULL COMMENT '结束时间',
    creator_id INT NOT NULL COMMENT '创建者ID',
    -- 外键约束：创建者必须是 users 表中存在的用户
    CONSTRAINT fk_contest_creator FOREIGN KEY (creator_id) REFERENCES users(user_id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='比赛信息表';

-- ----------------------------
-- 4. 用户-比赛关联表 (最后创建，依赖 users 和 contests)
-- ----------------------------
DROP TABLE IF EXISTS user_contests;
CREATE TABLE user_contests (
    id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT NOT NULL COMMENT '用户ID',
    contest_id INT NOT NULL COMMENT '比赛ID',
    join_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '加入时间',
    -- 外键约束：用户ID必须存在于 users 表
    CONSTRAINT fk_uc_user FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    -- 外键约束：比赛ID必须存在于 contests 表
    CONSTRAINT fk_uc_contest FOREIGN KEY (contest_id) REFERENCES contests(contest_id) ON DELETE CASCADE,
    -- 联合唯一索引，防止同一个用户重复报名同一场比赛
    UNIQUE KEY uk_user_contest (user_id, contest_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户报名比赛关系表';

-- ==================== 5. 题目表 (Problems) ====================
DROP TABLE IF EXISTS problems;
CREATE TABLE problems (
    problem_id INT PRIMARY KEY AUTO_INCREMENT COMMENT '题目ID',
    title VARCHAR(100) NOT NULL COMMENT '题目标题',
    description TEXT COMMENT '题目描述',
    input_description TEXT COMMENT '输入描述',
    output_description TEXT COMMENT '输出描述',
    difficulty INT DEFAULT 0 COMMENT '难度系数(0-100)',
    time_limit_ms INT DEFAULT 1000 COMMENT '时间限制(毫秒)',
    memory_limit_kb INT DEFAULT 256000 COMMENT '内存限制(KB)',
    sample_input TEXT COMMENT '样例输入',
    sample_output TEXT COMMENT '样例输出',
    hint TEXT COMMENT '提示',
    is_public BOOLEAN DEFAULT TRUE COMMENT '是否公开可见',
    created_by INT COMMENT '创建者ID',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    -- 外键约束：指向创建者
    CONSTRAINT fk_problem_author FOREIGN KEY (created_by) REFERENCES users(user_id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='题目信息表';

-- ==================== 6. 提交记录表 (Submissions) ====================
DROP TABLE IF EXISTS submissions;
CREATE TABLE submissions (
    submission_id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '提交ID',
    problem_id INT NOT NULL COMMENT '题目ID',
    user_id INT NOT NULL COMMENT '提交用户ID',
    language VARCHAR(20) NOT NULL COMMENT '编程语言(e.g., C++, Java, Python)',
    code LONGTEXT NOT NULL COMMENT '用户提交的源代码',
    submit_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '提交时间',
    status VARCHAR(20) DEFAULT 'Pending' COMMENT '总状态(Pending, Accepted, Compile Error等)',
    exec_time_ms INT COMMENT '运行耗时(毫秒)',
    memory_kb INT COMMENT '占用内存(KB)',
    -- 外键约束
    CONSTRAINT fk_sub_problem FOREIGN KEY (problem_id) REFERENCES problems(problem_id) ON DELETE CASCADE,
    CONSTRAINT fk_sub_user FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='代码提交记录表';

-- ==================== 7. 判题结果表 (Judgements) - 针对多测试点 ====================
-- 注：如果一次提交只跑一个测试点，这张表可以和 Submissions 合并；
-- 但为了支持多测试点(Multi-testcases)，单独建表是更标准的做法。
DROP TABLE IF EXISTS judgements;
CREATE TABLE judgements (
    judgement_id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '判题ID',
    submission_id BIGINT NOT NULL COMMENT '关联的提交ID',
    test_case_id INT COMMENT '测试点序号(如果不存具体用例信息，仅作序号用)',
    status VARCHAR(20) NOT NULL COMMENT '测试结果(Accepted, Wrong Answer, Time Limit Exceeded等)',
    input_data LONGTEXT COMMENT '运行时使用的输入数据(可选)',
    expected_output LONGTEXT COMMENT '期望的标准输出(可选)',
    actual_output LONGTEXT COMMENT '程序的实际输出(可选)',
    error_output LONGTEXT COMMENT '程序的错误输出/编译错误(可选)',
    exec_time_ms INT COMMENT '该测试点的耗时',
    memory_kb INT COMMENT '该测试点的内存占用',
    cpu_usage FLOAT COMMENT 'CPU使用率(可选)',
    judgement_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '判题时间',
    -- 外键约束
    CONSTRAINT fk_jud_submission FOREIGN KEY (submission_id) REFERENCES submissions(submission_id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='详细判题结果表(每个测试点一条记录)';

-- ==================== 8. 排行榜/统计视图 (可选但推荐) ====================
-- 这是一个视图，方便直接查询用户的过题数和总罚时
CREATE OR REPLACE VIEW user_rank_view AS
SELECT
    u.user_id,
    u.username,
    COUNT(DISTINCT s.problem_id) AS solved_count,
    SUM(s.exec_time_ms) AS total_time_ms
FROM users u
LEFT JOIN submissions s ON u.user_id = s.user_id AND s.status = 'Accepted'
GROUP BY u.user_id, u.username
ORDER BY solved_count DESC, total_time_ms ASC;

-- 开启外键检查
SET FOREIGN_KEY_CHECKS = 1;