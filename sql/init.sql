-- ============================================================
-- 演示数据（在执行 create.sql 之后运行）
-- 使用显式主键 + ON DUPLICATE KEY UPDATE，保证可重复执行
-- ============================================================

USE oj_system;

-- ------------------------------------------------------------
-- 用户
-- ------------------------------------------------------------
INSERT INTO users (user_id, username, password, email, role) VALUES
    (1, 'admin',     'admin123', 'admin@example.com',   'admin'),
    (2, 'student01', '123456',   'student01@example.com', 'student')
ON DUPLICATE KEY UPDATE
    password = VALUES(password),
    email    = VALUES(email),
    role     = VALUES(role);

-- ------------------------------------------------------------
-- 题目
-- ------------------------------------------------------------
INSERT INTO problems (problem_id, title, description, difficulty, time_limit, memory_limit, created_by) VALUES
    (1, 'A+B Problem', '输入两个整数，输出它们的和。', 'Easy', 1000, 65536, 1),
    (2, '最长上升子序列', '给定一个整数序列，求最长上升子序列长度。', 'Medium', 1000, 65536, 1),
    (3, '最短路径', '给定带权图，求指定起点到其他点的最短距离。', 'Hard', 2000, 131072, 1)
ON DUPLICATE KEY UPDATE
    description  = VALUES(description),
    difficulty   = VALUES(difficulty),
    time_limit   = VALUES(time_limit),
    memory_limit = VALUES(memory_limit),
    created_by   = VALUES(created_by);

-- ------------------------------------------------------------
-- 比赛与报名
-- ------------------------------------------------------------
INSERT INTO contests (contest_id, title, description, start_time, end_time, creator_id) VALUES
    (1, '2026 春季算法赛', '数据库课程设计演示用比赛', '2026-03-01 09:00:00', '2026-03-01 12:00:00', 1)
ON DUPLICATE KEY UPDATE
    title       = VALUES(title),
    description = VALUES(description),
    start_time  = VALUES(start_time),
    end_time    = VALUES(end_time),
    creator_id  = VALUES(creator_id);

INSERT INTO user_contests (user_id, contest_id) VALUES
    (2, 1)
ON DUPLICATE KEY UPDATE
    user_id = VALUES(user_id);

-- ------------------------------------------------------------
-- 提交记录：让排行榜和通过率有数据可看
-- ------------------------------------------------------------
INSERT INTO submissions
    (submission_id, user_id, problem_id, code, language, status, exec_time_ms, memory_kb, submit_time)
VALUES
    (1, 2, 1, 'a, b = map(int, input().split())\nprint(a + b)', 'Python', 'Accepted',      120, 2560, '2026-06-10 10:00:00'),
    (2, 2, 2, 'print(0)',                                       'Python', 'Wrong Answer',   88, 2048, '2026-06-10 10:05:00'),
    (3, 1, 1, '#include <stdio.h>\nint main(){int a,b;scanf("%d%d",&a,&b);printf("%d",a+b);}', 'C++', 'Accepted', 96, 2048, '2026-06-10 10:10:00')
ON DUPLICATE KEY UPDATE
    status       = VALUES(status),
    exec_time_ms = VALUES(exec_time_ms),
    memory_kb    = VALUES(memory_kb),
    submit_time  = VALUES(submit_time);

-- ------------------------------------------------------------
-- 判题明细：提交 2 在第 3 个测试点答案错误
-- ------------------------------------------------------------
INSERT INTO judgements
    (judgement_id, submission_id, test_case_id, status, exec_time_ms, memory_kb, message)
VALUES
    (1, 1, 1, 'Accepted',     120, 2560, NULL),
    (2, 2, 1, 'Accepted',      88, 2048, NULL),
    (3, 2, 2, 'Accepted',      90, 2048, NULL),
    (4, 2, 3, 'Wrong Answer',  91, 2048, 'expected 4, got 0')
ON DUPLICATE KEY UPDATE
    status       = VALUES(status),
    exec_time_ms = VALUES(exec_time_ms),
    memory_kb    = VALUES(memory_kb),
    message      = VALUES(message);
