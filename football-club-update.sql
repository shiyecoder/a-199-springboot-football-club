-- ============================================================
-- 足球俱乐部管理系统 增量更新脚本
-- 运行方式: 在已有 football_club 数据库上执行
-- ============================================================
USE football_club;

-- ============================================================
-- 1. 公告表新增字段：置顶、指定用户
-- ============================================================
ALTER TABLE announcement ADD COLUMN pinned INT DEFAULT 0 COMMENT '是否置顶: 0-否 1-是' AFTER view_count;
ALTER TABLE announcement ADD COLUMN target_user_ids VARCHAR(500) DEFAULT NULL COMMENT '指定可见用户ID列表(逗号分隔)' AFTER pinned;

-- ============================================================
-- 2. 公告评论表
-- ============================================================
CREATE TABLE IF NOT EXISTS announcement_comment (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '评论ID',
    announcement_id BIGINT NOT NULL COMMENT '公告ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    content TEXT NOT NULL COMMENT '评论内容',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_announcement_id (announcement_id)
) COMMENT '公告评论表';

-- ============================================================
-- 3. 订单表新增物流单号字段
-- ============================================================
ALTER TABLE orders ADD COLUMN tracking_no VARCHAR(100) DEFAULT NULL COMMENT '物流单号' AFTER pay_method;

-- ============================================================
-- 4. 赛事报名表
-- ============================================================
CREATE TABLE IF NOT EXISTS match_registration (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '报名ID',
    match_id BIGINT NOT NULL COMMENT '赛事ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    status TINYINT DEFAULT 0 COMMENT '状态: 0-已报名 1-已确认 2-已取消',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    UNIQUE KEY uk_match_user (match_id, user_id)
) COMMENT '赛事报名表';

-- ============================================================
-- 5. 系统操作日志表
-- ============================================================
CREATE TABLE IF NOT EXISTS sys_log (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '日志ID',
    user_id BIGINT COMMENT '操作用户ID',
    username VARCHAR(50) COMMENT '操作用户名',
    operation VARCHAR(200) COMMENT '操作描述',
    method VARCHAR(200) COMMENT '请求方法',
    params VARCHAR(500) COMMENT '请求参数',
    ip VARCHAR(50) COMMENT 'IP地址',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
    INDEX idx_create_time (create_time)
) COMMENT '系统操作日志表';

-- ============================================================
-- 6. 新增菜单：操作日志
-- ============================================================
INSERT INTO sys_menu (id, menu_name, parent_id, order_num, path, component, icon, visible) VALUES
(33, '操作日志', 2, 4, '/system/log', 'system/Log', 'Document', 1);

-- 管理员添加操作日志菜单权限
INSERT INTO sys_role_menu (role_id, menu_id) VALUES (1, 33);
