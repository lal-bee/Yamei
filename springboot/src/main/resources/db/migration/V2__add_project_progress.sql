-- 项目表添加进度相关字段
ALTER TABLE project 
ADD COLUMN progress INT DEFAULT 0 COMMENT '项目进度',
ADD COLUMN progress_description VARCHAR(500) DEFAULT NULL COMMENT '项目进度描述',
ADD COLUMN progress_update_time DATETIME DEFAULT NULL COMMENT '进度更新时间';

-- 创建项目进度记录表
CREATE TABLE IF NOT EXISTS project_progress (
    id INT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    project_id INT NOT NULL COMMENT '项目ID',
    project_name VARCHAR(100) NOT NULL COMMENT '项目名称',
    progress INT NOT NULL COMMENT '进度百分比',
    description VARCHAR(500) DEFAULT NULL COMMENT '进度描述',
    create_time DATETIME NOT NULL COMMENT '创建时间',
    creator_id INT NOT NULL COMMENT '创建者ID',
    creator_name VARCHAR(50) NOT NULL COMMENT '创建者姓名',
    INDEX idx_project_id (project_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='项目进度记录表';

-- 创建项目评论表
CREATE TABLE IF NOT EXISTS project_comment (
    id INT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    project_id INT NOT NULL COMMENT '项目ID',
    user_id INT NOT NULL COMMENT '评论用户ID',
    content VARCHAR(1000) NOT NULL COMMENT '评论内容',
    create_time DATETIME NOT NULL COMMENT '评论时间',
    parent_id INT DEFAULT NULL COMMENT '父评论ID',
    type INT DEFAULT 1 COMMENT '评论类型(1:导师评论,2:学生回复)',
    INDEX idx_project_id (project_id),
    INDEX idx_user_id (user_id),
    INDEX idx_parent_id (parent_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='项目评论表'; 