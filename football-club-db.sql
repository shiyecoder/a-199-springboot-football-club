-- ============================================================
-- 足球俱乐部管理系统 数据库初始化脚本
-- 数据库: football_club
-- ============================================================

DROP DATABASE IF EXISTS football_club;
CREATE DATABASE football_club DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE football_club;

-- ============================================================
-- 1. 用户表 (sys_user)
-- ============================================================
CREATE TABLE sys_user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(100) NOT NULL COMMENT '密码',
    real_name VARCHAR(50) COMMENT '真实姓名',
    avatar VARCHAR(255) COMMENT '头像路径',
    gender TINYINT DEFAULT 0 COMMENT '性别: 0-未知 1-男 2-女',
    phone VARCHAR(20) COMMENT '手机号',
    email VARCHAR(100) COMMENT '邮箱',
    role_id BIGINT COMMENT '角色ID',
    status TINYINT DEFAULT 1 COMMENT '状态: 0-禁用 1-正常 2-待审核 3-审核拒绝',
    is_member TINYINT DEFAULT 0 COMMENT '是否会员: 0-否 1-是',
    member_expire_time DATETIME COMMENT '会员到期时间',
    balance DECIMAL(10,2) DEFAULT 0.00 COMMENT '账户余额',
    pay_password VARCHAR(100) COMMENT '支付密码(MD5加密)',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) COMMENT '用户表';

-- ============================================================
-- 2. 角色表 (sys_role)
-- ============================================================
CREATE TABLE sys_role (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '角色ID',
    role_name VARCHAR(50) NOT NULL COMMENT '角色名称',
    role_key VARCHAR(50) NOT NULL UNIQUE COMMENT '角色标识',
    description VARCHAR(200) COMMENT '角色描述',
    status TINYINT DEFAULT 1 COMMENT '状态: 0-禁用 1-正常',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) COMMENT '角色表';

-- ============================================================
-- 3. 菜单表 (sys_menu)
-- ============================================================
CREATE TABLE sys_menu (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '菜单ID',
    menu_name VARCHAR(50) NOT NULL COMMENT '菜单名称',
    parent_id BIGINT DEFAULT 0 COMMENT '父菜单ID',
    order_num INT DEFAULT 0 COMMENT '排序',
    path VARCHAR(200) COMMENT '路由路径',
    component VARCHAR(200) COMMENT '组件路径',
    icon VARCHAR(100) COMMENT '菜单图标',
    visible TINYINT DEFAULT 1 COMMENT '是否可见: 0-隐藏 1-显示',
    status TINYINT DEFAULT 1 COMMENT '状态: 0-禁用 1-正常',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) COMMENT '菜单表';

-- ============================================================
-- 4. 角色菜单关联表 (sys_role_menu)
-- ============================================================
CREATE TABLE sys_role_menu (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    role_id BIGINT NOT NULL COMMENT '角色ID',
    menu_id BIGINT NOT NULL COMMENT '菜单ID',
    UNIQUE KEY uk_role_menu (role_id, menu_id)
) COMMENT '角色菜单关联表';

-- ============================================================
-- 5. 球员表 (player)
-- ============================================================
CREATE TABLE player (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '球员ID',
    user_id BIGINT COMMENT '关联用户ID',
    name VARCHAR(50) NOT NULL COMMENT '球员姓名',
    jersey_number INT COMMENT '球衣号码',
    position VARCHAR(30) COMMENT '场上位置',
    age INT COMMENT '年龄',
    height DECIMAL(5,2) COMMENT '身高(cm)',
    weight DECIMAL(5,2) COMMENT '体重(kg)',
    nationality VARCHAR(50) COMMENT '国籍',
    photo VARCHAR(255) COMMENT '球员照片',
    status TINYINT DEFAULT 1 COMMENT '状态: 0-离队 1-在队 2-受伤',
    join_date DATE COMMENT '加入日期',
    contract_end_date DATE COMMENT '合同到期日期',
    description TEXT COMMENT '球员简介',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) COMMENT '球员表';

-- ============================================================
-- 6. 教练表 (coach)
-- ============================================================
CREATE TABLE coach (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '教练ID',
    user_id BIGINT COMMENT '关联用户ID',
    name VARCHAR(50) NOT NULL COMMENT '教练姓名',
    speciality VARCHAR(100) COMMENT '擅长领域',
    certificate VARCHAR(100) COMMENT '资质证书',
    experience INT COMMENT '执教年限',
    photo VARCHAR(255) COMMENT '教练照片',
    phone VARCHAR(20) COMMENT '联系电话',
    status TINYINT DEFAULT 1 COMMENT '状态: 0-离职 1-在职',
    description TEXT COMMENT '教练简介',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) COMMENT '教练表';

-- ============================================================
-- 7. 训练计划表 (training_plan)
-- ============================================================
CREATE TABLE training_plan (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '计划ID',
    title VARCHAR(100) NOT NULL COMMENT '训练主题',
    coach_id BIGINT COMMENT '教练ID',
    training_date DATE COMMENT '训练日期',
    start_time VARCHAR(20) COMMENT '开始时间',
    end_time VARCHAR(20) COMMENT '结束时间',
    location VARCHAR(100) COMMENT '训练地点',
    type VARCHAR(50) COMMENT '训练类型',
    content TEXT COMMENT '训练内容',
    status TINYINT DEFAULT 0 COMMENT '状态: 0-待开始 1-进行中 2-已完成 3-已取消',
    max_players INT DEFAULT 20 COMMENT '最大参训人数',
    current_players INT DEFAULT 0 COMMENT '当前报名人数',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) COMMENT '训练计划表';

-- ============================================================
-- 8. 训练报名表 (training_registration)
-- ============================================================
CREATE TABLE training_registration (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    training_id BIGINT NOT NULL COMMENT '训练计划ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    status TINYINT DEFAULT 0 COMMENT '状态: 0-已报名 1-已签到 2-已取消',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '报名时间',
    UNIQUE KEY uk_training_user (training_id, user_id)
) COMMENT '训练报名表';

-- ============================================================
-- 9. 赛事公告表 (announcement)
-- ============================================================
CREATE TABLE announcement (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '公告ID',
    title VARCHAR(200) NOT NULL COMMENT '公告标题',
    content TEXT COMMENT '公告内容',
    type VARCHAR(30) COMMENT '公告类型: match-赛事 notice-通知 news-新闻',
    cover_image VARCHAR(255) COMMENT '封面图片',
    author_id BIGINT COMMENT '发布人ID',
    status TINYINT DEFAULT 0 COMMENT '状态: 0-草稿 1-待审核 2-已发布 3-已拒绝 4-已下架',
    view_count INT DEFAULT 0 COMMENT '浏览次数',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) COMMENT '赛事公告表';

-- ============================================================
-- 10. 商品分类表 (goods_category)
-- ============================================================
CREATE TABLE goods_category (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '分类ID',
    name VARCHAR(50) NOT NULL COMMENT '分类名称',
    sort INT DEFAULT 0 COMMENT '排序',
    status TINYINT DEFAULT 1 COMMENT '状态: 0-禁用 1-正常',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) COMMENT '商品分类表';

-- ============================================================
-- 11. 商品表 (goods)
-- ============================================================
CREATE TABLE goods (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '商品ID',
    name VARCHAR(100) NOT NULL COMMENT '商品名称',
    category_id BIGINT COMMENT '分类ID',
    price DECIMAL(10,2) NOT NULL COMMENT '商品价格',
    member_price DECIMAL(10,2) COMMENT '会员价格',
    stock INT DEFAULT 0 COMMENT '库存数量',
    sales INT DEFAULT 0 COMMENT '销售数量',
    image VARCHAR(255) COMMENT '商品图片',
    description TEXT COMMENT '商品描述',
    status TINYINT DEFAULT 1 COMMENT '状态: 0-下架 1-上架',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) COMMENT '商品表';

-- ============================================================
-- 12. 订单表 (orders)
-- ============================================================
CREATE TABLE orders (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '订单ID',
    order_no VARCHAR(50) NOT NULL UNIQUE COMMENT '订单编号',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    total_amount DECIMAL(10,2) NOT NULL COMMENT '订单总金额',
    status TINYINT DEFAULT 0 COMMENT '状态: 0-待付款 1-已付款 2-已发货 3-已完成 4-已取消',
    address VARCHAR(255) COMMENT '收货地址',
    phone VARCHAR(20) COMMENT '联系电话',
    receiver VARCHAR(50) COMMENT '收货人',
    remark VARCHAR(255) COMMENT '订单备注',
    pay_time DATETIME COMMENT '支付时间',
    pay_method VARCHAR(20) DEFAULT 'balance' COMMENT '支付方式: balance-余额支付',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) COMMENT '订单表';

-- ============================================================
-- 13. 订单详情表 (order_item)
-- ============================================================
CREATE TABLE order_item (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    order_id BIGINT NOT NULL COMMENT '订单ID',
    goods_id BIGINT NOT NULL COMMENT '商品ID',
    goods_name VARCHAR(100) COMMENT '商品名称',
    goods_image VARCHAR(255) COMMENT '商品图片',
    price DECIMAL(10,2) COMMENT '商品单价',
    quantity INT DEFAULT 1 COMMENT '购买数量',
    subtotal DECIMAL(10,2) COMMENT '小计金额'
) COMMENT '订单详情表';

-- ============================================================
-- 14. 会员充值记录表 (member_recharge)
-- ============================================================
CREATE TABLE member_recharge (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    amount DECIMAL(10,2) NOT NULL COMMENT '充值金额',
    duration INT NOT NULL COMMENT '充值时长(月)',
    pay_status TINYINT DEFAULT 1 COMMENT '支付状态: 0-未支付 1-已支付',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) COMMENT '会员充值记录表';

-- ============================================================
-- 初始化角色数据
-- ============================================================
INSERT INTO sys_role (id, role_name, role_key, description, create_time) VALUES
(1, '管理员', 'admin', '系统管理员，拥有所有权限', '2025-06-15 09:00:00'),
(2, '教练', 'coach', '俱乐部教练，管理训练相关功能', '2025-06-15 09:05:00'),
(3, '普通用户', 'user', '普通注册用户', '2025-06-15 09:10:00');

-- ============================================================
-- 初始化菜单数据
-- ============================================================
INSERT INTO sys_menu (id, menu_name, parent_id, order_num, path, component, icon, visible) VALUES
(1, '首页', 0, 1, '/dashboard', 'Dashboard', 'House', 1),
(2, '系统管理', 0, 2, '/system', NULL, 'Setting', 1),
(3, '用户管理', 2, 1, '/system/user', 'system/User', 'User', 1),
(4, '角色管理', 2, 2, '/system/role', 'system/Role', 'UserFilled', 1),
(5, '菜单管理', 2, 3, '/system/menu', 'system/Menu', 'Menu', 1),
(6, '球员管理', 0, 3, '/player', NULL, 'Football', 1),
(7, '球员列表', 6, 1, '/player/list', 'player/List', 'List', 1),
(8, '教练管理', 0, 4, '/coach', NULL, 'Avatar', 1),
(9, '教练列表', 8, 1, '/coach/list', 'coach/List', 'List', 1),
(10, '训练管理', 0, 5, '/training', NULL, 'Timer', 1),
(11, '训练计划', 10, 1, '/training/plan', 'training/Plan', 'Calendar', 1),
(12, '训练报名', 10, 2, '/training/registration', 'training/Registration', 'Document', 1),
(22, '训练预约', 10, 3, '/training/book', 'training/Book', 'Clock', 1),
(13, '赛事公告', 0, 6, '/announcement', NULL, 'Bell', 1),
(14, '公告管理', 13, 1, '/announcement/list', 'announcement/List', 'EditPen', 1),
(23, '公告浏览', 13, 2, '/announcement/browse', 'announcement/Browse', 'View', 1),
(15, '商城管理', 0, 7, '/shop', NULL, 'ShoppingCart', 1),
(16, '商品分类', 15, 1, '/shop/category', 'shop/Category', 'Grid', 1),
(17, '商品管理', 15, 2, '/shop/goods', 'shop/Goods', 'Goods', 1),
(24, '商品购买', 15, 3, '/shop/browse', 'shop/Browse', 'ShoppingBag', 1),
(18, '订单管理', 15, 4, '/shop/order', 'shop/Order', 'Tickets', 1),
(19, '会员管理', 0, 8, '/member', NULL, 'Trophy', 1),
(20, '会员列表', 19, 1, '/member/list', 'member/List', 'List', 1),
(21, '充值记录', 19, 2, '/member/recharge', 'member/Recharge', 'Money', 1),
(25, '学员管理', 0, 9, '/student', NULL, 'Reading', 1),
(26, '学员信息', 25, 1, '/student/list', 'student/List', 'List', 1),
(27, '课程管理', 0, 10, '/course', NULL, 'Reading', 1),
(28, '课程授课', 27, 1, '/course/list', 'course/List', 'Notebook', 1),
(29, '课程浏览', 27, 2, '/course/browse', 'course/Browse', 'View', 1),
(30, '赛事管理', 0, 11, '/match', NULL, 'Trophy', 1),
(31, '赛事安排', 30, 1, '/match/schedule', 'match/Schedule', 'Calendar', 1),
(32, '赛事日程', 30, 2, '/match/calendar', 'match/Calendar', 'DateRangeFilled', 1);

-- ============================================================
-- 角色菜单关联（管理员拥有全部菜单）
-- ============================================================
-- 管理员拥有全部菜单
INSERT INTO sys_role_menu (role_id, menu_id) VALUES
(1,1),(1,2),(1,3),(1,4),(1,5),(1,6),(1,7),(1,8),(1,9),(1,10),(1,11),(1,12),(1,22),(1,13),(1,14),(1,23),(1,15),(1,16),(1,17),(1,24),(1,18),(1,19),(1,20),(1,21),(1,25),(1,26),(1,27),(1,28),(1,29),(1,30),(1,31),(1,32);

-- 教练角色菜单：首页+球员管理+训练管理(计划/报名)+公告浏览+学员信息+课程授课+赛事安排
INSERT INTO sys_role_menu (role_id, menu_id) VALUES
(2,1),(2,6),(2,7),(2,10),(2,11),(2,12),(2,13),(2,23),(2,25),(2,26),(2,27),(2,28),(2,30),(2,31);

-- 普通用户菜单：首页+训练预约+公告浏览+商品购买+订单管理+会员管理+课程浏览+赛事日程
INSERT INTO sys_role_menu (role_id, menu_id) VALUES
(3,1),(3,10),(3,22),(3,13),(3,23),(3,15),(3,24),(3,18),(3,19),(3,20),(3,21),(3,27),(3,29),(3,30),(3,32);

-- ============================================================
-- 初始化用户数据 (密码全部是 123456 -> MD5: e10adc3949ba59abbe56e057f20f883e)
-- ============================================================
INSERT INTO sys_user (id, username, password, real_name, gender, phone, email, role_id, status, is_member, balance, pay_password, create_time) VALUES
(1, 'admin', 'e10adc3949ba59abbe56e057f20f883e', '系统管理员', 1, '13800000001', 'admin@football.com', 1, 1, 0, 0.00, NULL, '2025-06-15 08:30:00'),
(2, 'coach_wang', 'e10adc3949ba59abbe56e057f20f883e', '王教练', 1, '13800000002', 'wang@football.com', 2, 1, 0, 0.00, NULL, '2025-07-10 10:20:00'),
(3, 'coach_li', 'e10adc3949ba59abbe56e057f20f883e', '李教练', 1, '13800000003', 'li@football.com', 2, 1, 0, 0.00, NULL, '2025-07-22 14:30:00'),
(4, 'coach_zhang', 'e10adc3949ba59abbe56e057f20f883e', '张教练', 2, '13800000004', 'zhangf@football.com', 2, 1, 0, 0.00, NULL, '2025-08-05 09:15:00'),
(5, 'user_zhao', 'e10adc3949ba59abbe56e057f20f883e', '赵明', 1, '13900000001', 'zhao@qq.com', 3, 1, 1, 5680.00, 'e10adc3949ba59abbe56e057f20f883e', '2025-08-20 11:00:00'),
(6, 'user_qian', 'e10adc3949ba59abbe56e057f20f883e', '钱浩', 1, '13900000002', 'qian@qq.com', 3, 1, 1, 3200.00, 'e10adc3949ba59abbe56e057f20f883e', '2025-09-03 15:45:00'),
(7, 'user_sun', 'e10adc3949ba59abbe56e057f20f883e', '孙伟', 1, '13900000003', 'sun@qq.com', 3, 1, 0, 1500.00, 'e10adc3949ba59abbe56e057f20f883e', '2025-09-18 08:30:00'),
(8, 'user_li', 'e10adc3949ba59abbe56e057f20f883e', '李娜', 2, '13900000004', 'lina@qq.com', 3, 1, 1, 4100.00, 'e10adc3949ba59abbe56e057f20f883e', '2025-10-02 13:20:00'),
(9, 'user_zhou', 'e10adc3949ba59abbe56e057f20f883e', '周杰', 1, '13900000005', 'zhouj@qq.com', 3, 1, 0, 2800.00, 'e10adc3949ba59abbe56e057f20f883e', '2025-10-15 16:10:00'),
(10, 'user_wu', 'e10adc3949ba59abbe56e057f20f883e', '吴涛', 1, '13900000006', 'wu@qq.com', 3, 1, 0, 900.00, 'e10adc3949ba59abbe56e057f20f883e', '2025-10-28 10:00:00'),
(11, 'user_zheng', 'e10adc3949ba59abbe56e057f20f883e', '郑强', 1, '13900000007', 'zheng@qq.com', 3, 1, 1, 3600.00, 'e10adc3949ba59abbe56e057f20f883e', '2025-11-08 09:30:00'),
(12, 'user_chen', 'e10adc3949ba59abbe56e057f20f883e', '陈晨', 2, '13900000008', 'chenchen@qq.com', 3, 1, 0, 1200.00, 'e10adc3949ba59abbe56e057f20f883e', '2025-11-20 14:50:00'),
(13, 'user_he', 'e10adc3949ba59abbe56e057f20f883e', '何勇', 1, '13900000009', 'heyong@qq.com', 3, 1, 0, 2100.00, 'e10adc3949ba59abbe56e057f20f883e', '2025-12-01 11:40:00'),
(14, 'user_liu', 'e10adc3949ba59abbe56e057f20f883e', '刘洋', 1, '13900000010', 'liuyang@qq.com', 3, 1, 1, 4500.00, 'e10adc3949ba59abbe56e057f20f883e', '2025-12-15 08:20:00'),
(15, 'user_yang', 'e10adc3949ba59abbe56e057f20f883e', '杨帆', 1, '13900000011', 'yangfan@qq.com', 3, 1, 0, 1800.00, 'e10adc3949ba59abbe56e057f20f883e', '2026-01-05 10:30:00');

-- 更新会员到期时间
UPDATE sys_user SET member_expire_time = '2026-12-31 23:59:59' WHERE is_member = 1;

-- ============================================================
-- 球员测试数据
-- ============================================================
INSERT INTO player (id, user_id, name, jersey_number, position, age, height, weight, nationality, status, join_date, contract_end_date, description, create_time) VALUES
(1, 5, '赵明', 7, '前锋', 22, 178.50, 72.00, '中国', 1, '2025-08-20', '2027-08-20', '速度快，射门精准，主力前锋', '2025-08-20 11:00:00'),
(2, 6, '钱浩', 10, '中场', 24, 175.00, 68.50, '中国', 1, '2025-09-03', '2027-09-03', '视野开阔，传球精准', '2025-09-03 15:45:00'),
(3, 7, '孙伟', 4, '后卫', 25, 182.00, 78.00, '中国', 1, '2025-09-18', '2027-09-18', '防守稳健，头球能力强', '2025-09-18 08:30:00'),
(4, 9, '周杰', 1, '守门员', 27, 188.00, 82.00, '中国', 1, '2025-10-15', '2028-10-15', '反应敏捷，扑救能力出色', '2025-10-15 16:10:00'),
(5, 10, '吴涛', 8, '中场', 23, 176.00, 70.00, '中国', 1, '2025-10-28', '2027-10-28', '体能充沛，拼抢积极', '2025-10-28 10:00:00'),
(6, 11, '郑强', 3, '后卫', 26, 184.00, 80.00, '中国', 1, '2025-11-08', '2028-11-08', '经验丰富的中后卫', '2025-11-08 09:30:00'),
(7, 13, '何勇', 11, '前锋', 21, 177.00, 71.00, '中国', 1, '2025-12-01', '2027-12-01', '年轻有潜力的前锋新星', '2025-12-01 11:40:00'),
(8, 14, '刘洋', 6, '中场', 24, 179.00, 73.00, '中国', 2, '2025-12-15', '2027-12-15', '技术全面，目前因伤休养', '2025-12-15 08:20:00'),
(9, 15, '杨帆', 2, '后卫', 22, 181.00, 76.00, '中国', 1, '2026-01-05', '2028-01-05', '速度型边后卫', '2026-01-05 10:30:00'),
(10, NULL, '马超', 9, '前锋', 28, 180.00, 75.00, '中国', 1, '2025-07-01', '2027-07-01', '经验丰富的射手', '2025-07-01 09:00:00'),
(11, NULL, '林峰', 5, '中场', 23, 174.00, 67.00, '中国', 1, '2025-08-10', '2027-08-10', '善于组织进攻', '2025-08-10 14:20:00'),
(12, NULL, '黄鹏', 14, '前锋', 20, 176.00, 69.00, '中国', 1, '2025-11-15', '2027-11-15', '青训梯队优秀新秀', '2025-11-15 10:00:00');

-- ============================================================
-- 教练测试数据
-- ============================================================
INSERT INTO coach (id, user_id, name, speciality, certificate, experience, phone, status, description, create_time) VALUES
(1, 2, '王教练', '前锋训练/射门技巧', 'AFC-A级教练证', 12, '13800000002', 1, '前国家青年队助理教练，擅长前锋球员培养', '2025-07-10 10:20:00'),
(2, 3, '李教练', '体能训练/战术分析', 'AFC-B级教练证', 8, '13800000003', 1, '体能训练专家，精通运动科学', '2025-07-22 14:30:00'),
(3, 4, '张教练', '守门员训练', 'AFC-A级教练证', 15, '13800000004', 1, '前职业守门员，守门员训练权威', '2025-08-05 09:15:00'),
(4, NULL, '刘教练', '青训培养', 'AFC-C级教练证', 5, '13800000010', 1, '专注青少年足球培训', '2025-09-20 08:45:00'),
(5, NULL, '陈教练', '技战术分析', 'AFC-B级教练证', 10, '13800000011', 1, '曾任多家俱乐部战术分析师', '2025-10-12 11:30:00');

-- ============================================================
-- 训练计划测试数据
-- ============================================================
INSERT INTO training_plan (id, title, coach_id, training_date, start_time, end_time, location, type, content, status, max_players, current_players, create_time) VALUES
(1, '基础体能强化训练', 2, '2025-11-10', '09:00', '11:00', 'A号训练场', '体能训练', '热身跑步、力量训练、耐力训练、拉伸放松', 2, 20, 8, '2025-11-05 10:00:00'),
(2, '射门技巧专项训练', 1, '2025-11-15', '14:00', '16:00', 'B号训练场', '技术训练', '射门角度分析、定位球练习、实战射门', 2, 15, 6, '2025-11-10 09:30:00'),
(3, '守门员专项训练', 3, '2025-11-20', '10:00', '12:00', 'C号训练场', '专项训练', '扑救训练、站位训练、出击时机把握', 2, 5, 3, '2025-11-15 14:00:00'),
(4, '战术配合演练', 1, '2025-12-01', '09:00', '11:30', 'A号训练场', '战术训练', '4-3-3阵型演练、边路进攻配合、定位球战术', 2, 20, 12, '2025-11-25 08:30:00'),
(5, '赛前热身训练', 2, '2025-12-10', '15:00', '16:30', 'B号训练场', '赛前准备', '轻度慢跑、传接球热身、战术复习', 2, 20, 15, '2025-12-05 10:00:00'),
(6, '青训梯队选拔训练', 4, '2026-01-08', '09:00', '12:00', 'D号训练场', '选拔训练', '基本功测试、对抗赛、体能测试', 2, 30, 22, '2026-01-03 09:00:00'),
(7, '冬季体能恢复训练', 2, '2026-01-20', '10:00', '11:30', 'A号训练场', '体能训练', '冬歇期体能恢复训练计划', 2, 20, 10, '2026-01-15 13:00:00'),
(8, '春季备战集训', 1, '2026-02-15', '09:00', '11:00', 'A号训练场', '综合训练', '新赛季备战综合训练', 2, 25, 18, '2026-02-10 08:00:00'),
(9, '技战术提升训练', 5, '2026-03-05', '14:00', '16:00', 'B号训练场', '战术训练', '阵型切换训练、高位逼抢战术', 1, 20, 8, '2026-03-01 10:00:00'),
(10, '体能测试与评估', 2, '2026-03-20', '09:00', '12:00', 'A号训练场', '体能测试', '春季体能摸底测试', 0, 25, 5, '2026-03-15 09:00:00'),
(11, '射门精度提升训练', 1, '2026-03-25', '14:00', '16:00', 'B号训练场', '技术训练', '射门精度与力量训练', 0, 15, 0, '2026-03-20 10:00:00');

-- ============================================================
-- 训练报名测试数据
-- ============================================================
INSERT INTO training_registration (training_id, user_id, status, create_time) VALUES
(1, 5, 1, '2025-11-06 08:00:00'), (1, 6, 1, '2025-11-06 09:30:00'), (1, 7, 1, '2025-11-06 10:15:00'),
(1, 9, 1, '2025-11-07 08:45:00'), (1, 10, 1, '2025-11-07 14:20:00'), (1, 11, 1, '2025-11-08 09:30:00'),
(1, 13, 1, '2025-11-08 16:00:00'), (1, 14, 1, '2025-11-09 10:00:00'),
(2, 5, 1, '2025-11-11 09:00:00'), (2, 7, 1, '2025-11-11 11:30:00'), (2, 13, 1, '2025-11-12 08:20:00'),
(2, 14, 1, '2025-11-12 15:00:00'), (2, 10, 1, '2025-11-13 09:45:00'), (2, 15, 1, '2025-11-13 14:30:00'),
(3, 9, 1, '2025-11-16 10:00:00'), (3, 5, 1, '2025-11-16 14:20:00'), (3, 6, 1, '2025-11-17 09:00:00'),
(4, 5, 1, '2025-11-26 08:00:00'), (4, 6, 1, '2025-11-26 09:00:00'), (4, 7, 1, '2025-11-26 10:00:00'),
(4, 9, 1, '2025-11-26 11:00:00'), (4, 10, 1, '2025-11-27 08:00:00'), (4, 11, 1, '2025-11-27 09:00:00'),
(4, 13, 1, '2025-11-27 10:00:00'), (4, 14, 1, '2025-11-27 11:00:00'), (4, 15, 1, '2025-11-28 08:00:00'),
(9, 5, 0, '2026-03-02 08:00:00'), (9, 6, 0, '2026-03-02 09:00:00'), (9, 7, 0, '2026-03-02 10:00:00'),
(9, 10, 0, '2026-03-03 08:00:00'), (9, 11, 0, '2026-03-03 09:00:00'),
(10, 5, 0, '2026-03-16 08:00:00'), (10, 7, 0, '2026-03-16 09:00:00'), (10, 9, 0, '2026-03-16 10:00:00'),
(10, 13, 0, '2026-03-17 08:00:00'), (10, 14, 0, '2026-03-17 09:00:00');

-- ============================================================
-- 赛事公告测试数据
-- ============================================================
-- 公告状态：0=草稿 1=待审核 2=已发布 3=已拒绝 4=已下架
INSERT INTO announcement (id, title, content, type, author_id, status, view_count, create_time) VALUES
(1, '2025赛季秋季联赛开赛通知', '各位球员、教练：\n\n2025赛季秋季联赛将于11月15日正式开赛。首场比赛将在市体育中心举行，对阵XX联队。请各位球员做好充分准备，按时参加赛前训练。\n\n比赛时间：11月15日 15:00\n比赛地点：市体育中心\n\n俱乐部管理部', 'match', 1, 2, 156, '2025-11-01 09:00:00'),
(2, '冬季训练营报名启动', '为提升球队整体实力，俱乐部将于12月份举办为期两周的冬季训练营。训练营将邀请国内知名教练进行专项指导，欢迎所有注册球员报名参加。\n\n报名截止日期：11月25日\n训练营时间：12月1日-12月14日', 'notice', 1, 2, 98, '2025-11-08 10:30:00'),
(3, '俱乐部周年庆典活动通知', '亲爱的俱乐部成员：\n\n值此俱乐部成立五周年之际，我们将于12月20日举办周年庆典活动。届时将有精彩的表演、抽奖活动和球员见面会。诚邀各位成员携家人参加！', 'news', 1, 2, 234, '2025-11-20 14:00:00'),
(4, '秋季联赛第三轮战报', '在今天下午进行的秋季联赛第三轮比赛中，我队以3:1击败了对手。赵明梅开二度，钱浩贡献一粒精彩的远射进球。球队目前以2胜1平的成绩位列积分榜第二位。', 'match', 1, 2, 189, '2025-12-01 18:30:00'),
(5, '元旦放假通知', '各位成员：\n\n根据国家法定节假日安排，俱乐部将于2026年1月1日-1月3日放假三天。训练计划将于1月4日恢复正常。祝大家新年快乐！', 'notice', 1, 2, 120, '2025-12-25 09:00:00'),
(6, '春季联赛赛程公布', '2026赛季春季联赛赛程已经确定。我队首场比赛将于3月1日进行，详细赛程安排如下...\n\n请各位球员关注训练安排，全力备战新赛季。', 'match', 1, 2, 87, '2026-02-01 10:00:00'),
(7, '新赛季球衣发布', '俱乐部2026赛季新款球衣正式发布！新球衣采用最新科技面料，透气性和舒适度大幅提升。球迷版球衣已在俱乐部商城上架，欢迎选购。', 'news', 1, 2, 312, '2026-02-15 11:00:00'),
(8, '青训营招募通知', '俱乐部2026年度青训营正式开始招募！面向8-16岁青少年，由专业教练团队授课。详情请联系俱乐部前台或拨打热线电话。', 'notice', 1, 2, 145, '2026-03-01 09:00:00'),
(9, '春季联赛首轮大胜', '春季联赛首轮比赛圆满结束，我队以4:0大胜对手取得开门红！何勇表现抢眼独中两元，赵明和马超各入一球。', 'match', 1, 2, 201, '2026-03-02 19:00:00'),
(10, '俱乐部荣获最佳社区俱乐部奖', '在近日举办的市级体育表彰大会上，我俱乐部荣获"2025年度最佳社区足球俱乐部"荣誉称号，这是对全体成员辛勤付出的肯定！', 'news', 1, 2, 267, '2026-03-10 15:00:00'),
(11, '夏季集训营计划草案', '俱乐部计划于2026年7月举办夏季集训营，目前正在筹备中...', 'notice', 2, 0, 0, '2026-03-15 10:00:00'),
(12, '新援引进公告待审核', '俱乐部即将引进一名国内知名前锋球员加盟，详情稍后公布。', 'news', 1, 1, 0, '2026-03-18 14:00:00');

-- ============================================================
-- 商品分类测试数据
-- ============================================================
INSERT INTO goods_category (id, name, sort, status, create_time) VALUES
(1, '球衣装备', 1, 1, '2025-08-01 10:00:00'),
(2, '训练器材', 2, 1, '2025-08-01 10:05:00'),
(3, '足球鞋', 3, 1, '2025-08-01 10:10:00'),
(4, '球迷周边', 4, 1, '2025-08-01 10:15:00'),
(5, '护具配件', 5, 1, '2025-08-01 10:20:00');

-- ============================================================
-- 商品测试数据
-- ============================================================
INSERT INTO goods (id, name, category_id, price, member_price, stock, sales, description, status, create_time) VALUES
(1, '2026赛季主场球衣', 1, 299.00, 249.00, 200, 85, '2026赛季最新主场球衣，采用透气速干面料', 1, '2025-09-01 09:00:00'),
(2, '2026赛季客场球衣', 1, 299.00, 249.00, 150, 62, '2026赛季最新客场球衣，经典设计', 1, '2025-09-01 09:30:00'),
(3, '训练服套装', 1, 199.00, 169.00, 300, 120, '俱乐部官方训练服套装，舒适耐穿', 1, '2025-09-15 10:00:00'),
(4, '专业足球(5号)', 2, 159.00, 129.00, 100, 45, '国际比赛标准5号足球', 1, '2025-10-01 08:00:00'),
(5, '训练标志碟(20个装)', 2, 49.00, 39.00, 500, 78, '专业训练标志碟套装', 1, '2025-10-01 08:30:00'),
(6, '敏捷训练梯', 2, 89.00, 69.00, 80, 32, '可调节敏捷训练梯，提升脚步灵活性', 1, '2025-10-15 09:00:00'),
(7, '专业足球鞋-AG', 3, 499.00, 429.00, 60, 28, '人工草地专用足球鞋，抓地力强', 1, '2025-11-01 10:00:00'),
(8, '专业足球鞋-TF', 3, 399.00, 349.00, 80, 41, '碎钉足球鞋，适合各种场地', 1, '2025-11-01 10:30:00'),
(9, '俱乐部围巾', 4, 69.00, 59.00, 200, 95, '官方球迷围巾，冬季必备', 1, '2025-11-15 14:00:00'),
(10, '俱乐部钥匙扣', 4, 29.00, 25.00, 500, 180, '精美俱乐部徽章钥匙扣', 1, '2025-11-15 14:30:00'),
(11, '俱乐部棒球帽', 4, 79.00, 65.00, 150, 67, '官方棒球帽，刺绣队徽', 1, '2025-12-01 09:00:00'),
(12, '专业护膝(一对)', 5, 89.00, 75.00, 120, 53, '运动防护护膝，减少膝盖受伤风险', 1, '2025-12-01 09:30:00'),
(13, '专业护踝(一对)', 5, 69.00, 59.00, 100, 38, '高弹力护踝，保护脚踝关节', 1, '2025-12-10 10:00:00'),
(14, '守门员手套', 5, 199.00, 169.00, 40, 15, '专业守门员手套，乳胶掌面', 1, '2025-12-10 10:30:00'),
(15, '运动水壶', 4, 39.00, 35.00, 300, 130, '大容量运动水壶，BPA-free', 1, '2026-01-05 08:00:00');

-- ============================================================
-- 订单测试数据
-- ============================================================
INSERT INTO orders (id, order_no, user_id, total_amount, status, address, phone, receiver, remark, pay_time, pay_method, create_time) VALUES
(1, 'ORD202511080001', 5, 498.00, 3, '北京市朝阳区XX街道XX小区', '13900000001', '赵明', '', '2025-11-08 12:10:00', 'balance', '2025-11-08 12:00:00'),
(2, 'ORD202511150002', 6, 199.00, 3, '北京市海淀区XX路XX号', '13900000002', '钱浩', '尽快发货', '2025-11-15 15:30:00', 'balance', '2025-11-15 15:20:00'),
(3, 'ORD202512010003', 8, 568.00, 3, '上海市浦东新区XX路', '13900000004', '李娜', '', '2025-12-01 10:15:00', 'balance', '2025-12-01 10:00:00'),
(4, 'ORD202512100004', 5, 159.00, 3, '北京市朝阳区XX街道XX小区', '13900000001', '赵明', '需要发票', '2025-12-10 09:20:00', 'balance', '2025-12-10 09:10:00'),
(5, 'ORD202512200005', 11, 148.00, 3, '广州市天河区XX大道', '13900000007', '郑强', '', '2025-12-20 16:45:00', 'balance', '2025-12-20 16:30:00'),
(6, 'ORD202601050006', 14, 897.00, 3, '深圳市南山区XX路', '13900000010', '刘洋', '', '2026-01-05 14:20:00', 'balance', '2026-01-05 14:00:00'),
(7, 'ORD202601200007', 7, 299.00, 2, '杭州市西湖区XX街', '13900000003', '孙伟', '', '2026-01-20 11:30:00', 'balance', '2026-01-20 11:20:00'),
(8, 'ORD202602100008', 9, 89.00, 1, '成都市武侯区XX路', '13900000005', '周杰', '', '2026-02-10 09:45:00', 'balance', '2026-02-10 09:30:00'),
(9, 'ORD202603010009', 5, 328.00, 1, '北京市朝阳区XX街道XX小区', '13900000001', '赵明', '', '2026-03-01 08:30:00', 'balance', '2026-03-01 08:20:00'),
(10, 'ORD202603100010', 10, 199.00, 1, '武汉市江汉区XX路', '13900000006', '吴涛', '', '2026-03-10 15:05:00', 'balance', '2026-03-10 15:00:00'),
(11, 'ORD202603150011', 12, 69.00, 4, '南京市鼓楼区XX街', '13900000008', '陈晨', '订单取消', NULL, 'balance', '2026-03-15 10:00:00'),
(12, 'ORD202603200012', 6, 499.00, 1, '北京市海淀区XX路XX号', '13900000002', '钱浩', '', '2026-03-20 14:05:00', 'balance', '2026-03-20 14:00:00');

-- ============================================================
-- 订单详情测试数据
-- ============================================================
INSERT INTO order_item (order_id, goods_id, goods_name, goods_image, price, quantity, subtotal) VALUES
(1, 1, '2026赛季主场球衣', NULL, 249.00, 2, 498.00),
(2, 3, '训练服套装', NULL, 199.00, 1, 199.00),
(3, 1, '2026赛季主场球衣', NULL, 299.00, 1, 299.00),
(3, 9, '俱乐部围巾', NULL, 69.00, 1, 69.00),
(3, 15, '运动水壶', NULL, 39.00, 1, 39.00),
(3, 4, '专业足球(5号)', NULL, 159.00, 1, 159.00),
(4, 4, '专业足球(5号)', NULL, 129.00, 1, 129.00),
(4, 10, '俱乐部钥匙扣', NULL, 25.00, 1, 25.00),
(5, 9, '俱乐部围巾', NULL, 59.00, 1, 59.00),
(5, 6, '敏捷训练梯', NULL, 89.00, 1, 89.00),
(6, 7, '专业足球鞋-AG', NULL, 429.00, 1, 429.00),
(6, 3, '训练服套装', NULL, 169.00, 1, 169.00),
(6, 1, '2026赛季主场球衣', NULL, 299.00, 1, 299.00),
(7, 2, '2026赛季客场球衣', NULL, 299.00, 1, 299.00),
(8, 6, '敏捷训练梯', NULL, 89.00, 1, 89.00),
(9, 1, '2026赛季主场球衣', NULL, 249.00, 1, 249.00),
(9, 11, '俱乐部棒球帽', NULL, 79.00, 1, 79.00),
(10, 3, '训练服套装', NULL, 199.00, 1, 199.00),
(11, 9, '俱乐部围巾', NULL, 69.00, 1, 69.00),
(12, 7, '专业足球鞋-AG', NULL, 499.00, 1, 499.00);

-- ============================================================
-- 15. 课程表 (course)
-- ============================================================
CREATE TABLE course (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '课程ID',
    name VARCHAR(100) NOT NULL COMMENT '课程名称',
    coach_id BIGINT COMMENT '授课教练ID',
    category VARCHAR(50) COMMENT '课程分类: 基础/进阶/精英/守门员专项',
    cover_image VARCHAR(255) COMMENT '封面图片',
    week_day VARCHAR(20) COMMENT '上课日(周一~周日)',
    start_time VARCHAR(10) COMMENT '上课时间',
    end_time VARCHAR(10) COMMENT '下课时间',
    location VARCHAR(100) COMMENT '上课地点',
    max_students INT DEFAULT 20 COMMENT '最大学员数',
    current_students INT DEFAULT 0 COMMENT '当前学员数',
    price DECIMAL(10,2) DEFAULT 0.00 COMMENT '课程费用(0=免费)',
    description TEXT COMMENT '课程描述',
    status TINYINT DEFAULT 1 COMMENT '状态: 0-已停课 1-招生中 2-已满员',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) COMMENT '课程表';

-- ============================================================
-- 16. 选课记录表 (course_enrollment)
-- ============================================================
CREATE TABLE course_enrollment (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    course_id BIGINT NOT NULL COMMENT '课程ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    status TINYINT DEFAULT 0 COMMENT '状态: 0-已选课 1-学习中 2-已退课',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '选课时间',
    UNIQUE KEY uk_course_user (course_id, user_id)
) COMMENT '选课记录表';

-- ============================================================
-- 课程测试数据
-- ============================================================
INSERT INTO course (name, coach_id, category, week_day, start_time, end_time, location, max_students, current_students, price, description, status) VALUES
('青少年足球基础班', 1, '基础', '周六', '09:00', '10:30', 'A区训练场', 25, 8, 0.00, '面向6-12岁青少年的足球启蒙课程，教授基本运球、传球和射门技巧。', 1),
('成人足球进阶课', 2, '进阶', '周三', '19:00', '20:30', 'B区训练场', 20, 12, 99.00, '适合有一定基础的成人球员，提升个人技术和战术意识。', 1),
('守门员专项训练', 3, '守门员专项', '周日', '14:00', '15:30', '室内训练馆', 10, 5, 199.00, '守门员专业技术训练，包含扑救、站位、出击等技术。', 1),
('精英足球战术课', 1, '精英', '周五', '18:00', '19:30', 'A区训练场', 15, 15, 299.00, '高级战术训练，分析比赛录像，模拟实战对抗。', 2),
('周末亲子足球课', 2, '基础', '周日', '10:00', '11:00', 'C区训练场', 30, 6, 0.00, '家长与孩子共同参与的趣味足球课程，增进亲子互动。', 1);

INSERT INTO course_enrollment (course_id, user_id, status) VALUES
(1, 5, 0), (1, 6, 0), (1, 8, 0),
(2, 5, 1), (2, 11, 1), (2, 14, 0),
(3, 6, 0), (3, 8, 0),
(4, 5, 1), (4, 6, 1), (4, 8, 1), (4, 11, 1),
(5, 14, 0), (5, 11, 0);

-- ============================================================
-- 17. 赛事安排表 (match_schedule)
-- ============================================================
CREATE TABLE match_schedule (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '赛事ID',
    title VARCHAR(100) NOT NULL COMMENT '赛事名称',
    match_date DATE NOT NULL COMMENT '比赛日期',
    start_time VARCHAR(10) COMMENT '开始时间',
    end_time VARCHAR(10) COMMENT '结束时间',
    location VARCHAR(100) COMMENT '比赛场地',
    home_team VARCHAR(50) COMMENT '主队',
    away_team VARCHAR(50) COMMENT '客队',
    home_score INT DEFAULT NULL COMMENT '主队比分',
    away_score INT DEFAULT NULL COMMENT '客队比分',
    match_type VARCHAR(30) COMMENT '赛事类型: league-联赛 cup-杯赛 friendly-友谊赛',
    season VARCHAR(30) COMMENT '赛季(如2025-2026)',
    round VARCHAR(30) COMMENT '轮次(如第1轮/四分之一决赛)',
    coach_id BIGINT COMMENT '负责教练ID',
    description TEXT COMMENT '赛事备注',
    status TINYINT DEFAULT 0 COMMENT '状态: 0-未开始 1-进行中 2-已结束 3-已取消',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) COMMENT '赛事安排表';

-- ============================================================
-- 赛事安排测试数据
-- ============================================================
INSERT INTO match_schedule (title, match_date, start_time, end_time, location, home_team, away_team, home_score, away_score, match_type, season, round, coach_id, description, status) VALUES
('秋季联赛第一轮', '2025-11-15', '15:00', '17:00', '市体育中心', '星耀足球俱乐部', 'XX联队', 2, 1, 'league', '2025-2026', '第1轮', 1, '赛季首战，全队需提前1小时到场热身', 2),
('秋季联赛第二轮', '2025-11-22', '15:00', '17:00', '东区足球场', '青年体育俱乐部', '星耀足球俱乐部', 1, 1, 'league', '2025-2026', '第2轮', 1, '客场比赛，安排大巴统一出发', 2),
('秋季联赛第三轮', '2025-12-01', '15:00', '17:00', '市体育中心', '星耀足球俱乐部', '猛虎足球队', 3, 1, 'league', '2025-2026', '第3轮', 2, '赵明梅开二度，钱浩远射破门', 2),
('冬季友谊赛', '2025-12-20', '14:00', '16:00', '室内训练馆', '星耀足球俱乐部', '大学城联队', 4, 2, 'friendly', '2025-2026', NULL, 3, '以赛代练，锻炼替补球员', 2),
('春季联赛第一轮', '2026-03-01', '15:00', '17:00', '市体育中心', '星耀足球俱乐部', '海鹰足球俱乐部', 4, 0, 'league', '2025-2026', '第1轮', 1, '何勇独中两元，赵明马超各入一球', 2),
('春季联赛第二轮', '2026-03-15', '15:00', '17:00', '南区体育场', '铁锤帮FC', '星耀足球俱乐部', NULL, NULL, 'league', '2025-2026', '第2轮', 1, '客场挑战强敌', 0),
('春季联赛第三轮', '2026-03-29', '15:00', '17:00', '市体育中心', '星耀足球俱乐部', '飞翼体育', NULL, NULL, 'league', '2025-2026', '第3轮', 2, '主场迎战', 0),
('足协杯首轮', '2026-04-10', '19:00', '21:00', '市体育中心', '星耀足球俱乐部', '待定', NULL, NULL, 'cup', '2025-2026', '首轮', 1, '杯赛首场比赛', 0),
('春季友谊赛', '2026-04-20', '14:00', '16:00', 'B区训练场', '星耀足球俱乐部', '体育学院代表队', NULL, NULL, 'friendly', '2025-2026', NULL, 3, '与体育学院进行友谊交流', 0);

-- ============================================================
-- 会员充值记录测试数据
-- ============================================================
INSERT INTO member_recharge (user_id, amount, duration, pay_status, create_time) VALUES
(5, 99.00, 3, 1, '2025-08-20 11:30:00'),
(6, 299.00, 12, 1, '2025-09-03 16:00:00'),
(8, 99.00, 3, 1, '2025-10-02 13:45:00'),
(11, 199.00, 6, 1, '2025-11-08 10:00:00'),
(14, 299.00, 12, 1, '2025-12-15 08:45:00'),
(5, 199.00, 6, 1, '2025-11-20 09:00:00'),
(8, 199.00, 6, 1, '2026-01-02 14:00:00'),
(11, 99.00, 3, 1, '2026-02-08 10:30:00'),
(6, 99.00, 3, 1, '2026-03-03 15:00:00');
