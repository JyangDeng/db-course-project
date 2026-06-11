CREATE DATABASE IF NOT EXISTS oj_system DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE oj_system;

CREATE TABLE IF NOT EXISTS users (
    user_id INT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    role VARCHAR(20) NOT NULL DEFAULT 'student',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS problems (
    problem_id INT PRIMARY KEY AUTO_INCREMENT,
    title VARCHAR(100) NOT NULL UNIQUE,
    description TEXT,
    difficulty VARCHAR(20) NOT NULL,
    time_limit INT NOT NULL DEFAULT 1000,
    memory_limit INT NOT NULL DEFAULT 65536,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_problems_difficulty (difficulty)
);

INSERT INTO users(username, password, role)
VALUES
    ('admin', 'admin123', 'admin'),
    ('student01', '123456', 'student')
ON DUPLICATE KEY UPDATE username = VALUES(username);

INSERT INTO problems(title, description, difficulty, time_limit, memory_limit)
VALUES
    ('A+B Problem', '输入两个整数，输出它们的和。', 'Easy', 1000, 65536),
    ('最长上升子序列', '给定一个整数序列，求最长上升子序列长度。', 'Medium', 1000, 65536),
    ('最短路径', '给定带权图，求指定起点到其他点的最短距离。', 'Hard', 2000, 131072)
ON DUPLICATE KEY UPDATE title = VALUES(title);
