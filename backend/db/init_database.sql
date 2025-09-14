-- 创建数据库和表结构
-- 使用方法: mysql -u root -p < init_database.sql

-- 创建数据库
CREATE DATABASE IF NOT EXISTS todoapp CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 使用数据库
USE todoapp;

-- 创建待办事项表
CREATE TABLE IF NOT EXISTS todos (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(255) NOT NULL COMMENT '待办事项标题',
    description TEXT COMMENT '待办事项描述',
    completed BOOLEAN DEFAULT FALSE COMMENT '是否完成',
    priority INT DEFAULT 0 COMMENT '优先级：0-低，1-中，2-高',
    due_date DATETIME NULL COMMENT '截止日期',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_completed (completed),
    INDEX idx_priority (priority),
    INDEX idx_due_date (due_date),
    INDEX idx_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='待办事项表';

-- 插入示例数据
INSERT INTO todos (title, description, completed, priority, due_date) VALUES
('学习React', '完成React基础教程', FALSE, 1, '2024-12-31 23:59:59'),
('编写API文档', '为Todo应用编写完整的API文档', FALSE, 2, '2024-12-25 18:00:00'),
('代码审查', '审查团队成员的代码提交', TRUE, 1, '2024-12-20 17:00:00'),
('部署应用', '将应用部署到生产环境', FALSE, 2, '2024-12-30 12:00:00'),
('数据库优化', '优化数据库查询性能', FALSE, 0, NULL);

-- 显示创建结果
SELECT 'Database and tables created successfully!' as message;
SELECT COUNT(*) as total_todos FROM todos;
SELECT * FROM todos;
