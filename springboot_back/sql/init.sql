-- 校园失物招领管理系统 MySQL 8.0 建表脚本
-- 技术要求：复杂查询、统计、联表查询在 MyBatis XML 中手写 SQL，本脚本只负责表结构。

CREATE DATABASE IF NOT EXISTS campus_lost_found
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_unicode_ci;

USE campus_lost_found;

-- 1. 用户表：学生、教师/社长、管理员统一存储
CREATE TABLE sys_user (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
  username VARCHAR(50) NOT NULL COMMENT '登录账号/学号/工号',
  password VARCHAR(100) NOT NULL COMMENT 'BCrypt加密密码',
  real_name VARCHAR(50) NOT NULL COMMENT '真实姓名',
  phone VARCHAR(20) DEFAULT NULL COMMENT '手机号',
  email VARCHAR(80) DEFAULT NULL COMMENT '邮箱',
  avatar_url VARCHAR(255) DEFAULT NULL COMMENT '头像地址',
  user_type TINYINT NOT NULL DEFAULT 1 COMMENT '用户类型：1学生 2教师/社长 3管理员',
  status TINYINT NOT NULL DEFAULT 1 COMMENT '账号状态：0禁用 1正常',
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  UNIQUE KEY uk_user_username (username),
  KEY idx_user_type_status (user_type, status)
) COMMENT='系统用户表';

-- 2. 角色表
CREATE TABLE sys_role (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '角色ID',
  role_code VARCHAR(30) NOT NULL COMMENT '角色编码：STUDENT/TEACHER/ADMIN',
  role_name VARCHAR(30) NOT NULL COMMENT '角色名称',
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  UNIQUE KEY uk_role_code (role_code)
) COMMENT='角色表';

-- 3. 用户角色关联表
CREATE TABLE sys_user_role (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
  user_id BIGINT NOT NULL COMMENT '用户ID',
  role_id BIGINT NOT NULL COMMENT '角色ID',
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  UNIQUE KEY uk_user_role (user_id, role_id),
  CONSTRAINT fk_user_role_user FOREIGN KEY (user_id) REFERENCES sys_user(id),
  CONSTRAINT fk_user_role_role FOREIGN KEY (role_id) REFERENCES sys_role(id)
) COMMENT='用户角色关联表';

-- 4. 物品分类表
CREATE TABLE item_category (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '分类ID',
  category_name VARCHAR(50) NOT NULL COMMENT '分类名称，如电子产品/证件/书籍',
  sort_no INT NOT NULL DEFAULT 0 COMMENT '排序号',
  status TINYINT NOT NULL DEFAULT 1 COMMENT '状态：0禁用 1启用',
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  UNIQUE KEY uk_category_name (category_name)
) COMMENT='物品分类表';

-- 5. 地点表：用于失物地点、拾取地点、认领地点
CREATE TABLE campus_location (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '地点ID',
  location_name VARCHAR(100) NOT NULL COMMENT '地点名称',
  building VARCHAR(80) DEFAULT NULL COMMENT '楼栋/区域',
  detail VARCHAR(150) DEFAULT NULL COMMENT '详细位置',
  status TINYINT NOT NULL DEFAULT 1 COMMENT '状态：0禁用 1启用',
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  KEY idx_location_name (location_name)
) COMMENT='校园地点表';

-- 6. 物品信息主表：失物/拾物统一管理
CREATE TABLE lost_found_item (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '物品ID',
  item_no VARCHAR(32) NOT NULL COMMENT '物品编号',
  title VARCHAR(100) NOT NULL COMMENT '物品标题',
  item_type TINYINT NOT NULL COMMENT '信息类型：1失物 2拾物',
  category_id VARCHAR(50) NOT NULL COMMENT '分类名称',
  location_id VARCHAR(100) NOT NULL COMMENT '发生/拾取地点名称',
  owner_id BIGINT NOT NULL COMMENT '发布人ID',
  item_name VARCHAR(80) NOT NULL COMMENT '物品名称',
  color VARCHAR(30) DEFAULT NULL COMMENT '颜色',
  brand VARCHAR(50) DEFAULT NULL COMMENT '品牌',
  feature_desc VARCHAR(500) NOT NULL COMMENT '特征描述',
  occur_time DATETIME NOT NULL COMMENT '遗失/拾取时间',
  contact_name VARCHAR(50) NOT NULL COMMENT '联系人',
  contact_phone VARCHAR(20) NOT NULL COMMENT '联系电话',
  image_url VARCHAR(255) DEFAULT NULL COMMENT '封面图',
  status TINYINT NOT NULL DEFAULT 1 COMMENT '状态：1待认领 2审核中 3已认领 4已过期 5已下架',
  expire_time DATETIME NOT NULL COMMENT '过期时间',
  view_count INT NOT NULL DEFAULT 0 COMMENT '浏览次数',
  publish_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '发布时间',
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  UNIQUE KEY uk_item_no (item_no),
  KEY idx_item_status_expire (status, expire_time),
  KEY idx_item_type_status (item_type, status),
  KEY idx_item_category (category_id(20)),
  KEY idx_item_location (location_id(20)),
  KEY idx_item_owner (owner_id),
  KEY idx_item_search (title, item_name, color(20)),
  CONSTRAINT fk_item_owner FOREIGN KEY (owner_id) REFERENCES sys_user(id)
) COMMENT='失物招领物品表';

-- 7. 物品图片表：一件物品支持多图
CREATE TABLE item_image (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '图片ID',
  item_id BIGINT NOT NULL COMMENT '物品ID',
  image_url VARCHAR(255) NOT NULL COMMENT '图片地址',
  sort_no INT NOT NULL DEFAULT 0 COMMENT '排序号',
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  KEY idx_image_item (item_id),
  CONSTRAINT fk_image_item FOREIGN KEY (item_id) REFERENCES lost_found_item(id)
) COMMENT='物品图片表';

-- 8. 认领申请表：核心审核流程
CREATE TABLE claim_application (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '认领申请ID',
  claim_no VARCHAR(32) NOT NULL COMMENT '申请编号',
  item_id BIGINT NOT NULL COMMENT '物品ID',
  applicant_id BIGINT NOT NULL COMMENT '申请人ID',
  proof_desc VARCHAR(500) NOT NULL COMMENT '认领凭证/物品细节说明',
  proof_image_url VARCHAR(255) DEFAULT NULL COMMENT '凭证图片',
  status TINYINT NOT NULL DEFAULT 1 COMMENT '审核状态：1待审核 2已通过 3已拒绝 4已取消',
  audit_user_id BIGINT DEFAULT NULL COMMENT '审核管理员ID',
  audit_remark VARCHAR(300) DEFAULT NULL COMMENT '审核意见',
  audit_time DATETIME DEFAULT NULL COMMENT '审核时间',
  pickup_time DATETIME DEFAULT NULL COMMENT '预约认领时间',
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '申请时间',
  update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  UNIQUE KEY uk_claim_no (claim_no),
  UNIQUE KEY uk_claim_pending (item_id, applicant_id, status),
  KEY idx_claim_item_status (item_id, status),
  KEY idx_claim_applicant (applicant_id),
  KEY idx_claim_audit_user (audit_user_id),
  CONSTRAINT fk_claim_item FOREIGN KEY (item_id) REFERENCES lost_found_item(id),
  CONSTRAINT fk_claim_applicant FOREIGN KEY (applicant_id) REFERENCES sys_user(id),
  CONSTRAINT fk_claim_audit_user FOREIGN KEY (audit_user_id) REFERENCES sys_user(id)
) COMMENT='认领申请表';

-- 9. 状态流转日志表：防止非法改状态，便于验收说明
CREATE TABLE item_status_log (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '日志ID',
  item_id BIGINT NOT NULL COMMENT '物品ID',
  from_status TINYINT DEFAULT NULL COMMENT '原状态',
  to_status TINYINT NOT NULL COMMENT '新状态',
  operator_id BIGINT NOT NULL COMMENT '操作人ID',
  reason VARCHAR(300) DEFAULT NULL COMMENT '变更原因',
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
  KEY idx_status_log_item (item_id),
  KEY idx_status_log_operator (operator_id),
  CONSTRAINT fk_status_log_item FOREIGN KEY (item_id) REFERENCES lost_found_item(id),
  CONSTRAINT fk_status_log_operator FOREIGN KEY (operator_id) REFERENCES sys_user(id)
) COMMENT='物品状态流转日志表';

-- 10. 系统通知表
CREATE TABLE system_notice (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '通知ID',
  receiver_id BIGINT NOT NULL COMMENT '接收用户ID',
  title VARCHAR(100) NOT NULL COMMENT '通知标题',
  content VARCHAR(500) NOT NULL COMMENT '通知内容',
  notice_type TINYINT NOT NULL COMMENT '通知类型：1审核 2过期 3系统 4认领',
  business_id BIGINT DEFAULT NULL COMMENT '关联业务ID',
  read_status TINYINT NOT NULL DEFAULT 0 COMMENT '阅读状态：0未读 1已读',
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  KEY idx_notice_receiver_read (receiver_id, read_status),
  CONSTRAINT fk_notice_receiver FOREIGN KEY (receiver_id) REFERENCES sys_user(id)
) COMMENT='系统通知表';

-- 初始角色
INSERT INTO sys_role(role_code, role_name) VALUES
('STUDENT', '学生'),
('TEACHER', '教师/社长'),
('ADMIN', '管理员');

-- 初始分类
INSERT INTO item_category(category_name, sort_no) VALUES
('证件卡片', 1),
('电子产品', 2),
('书籍资料', 3),
('生活用品', 4),
('钱包钥匙', 5),
('其他', 99);

-- 初始地点
INSERT INTO campus_location(location_name, building, detail) VALUES
('图书馆', NULL, NULL),
('教学楼', NULL, NULL),
('食堂', NULL, NULL),
('体育馆', NULL, NULL),
('宿舍楼', NULL, NULL);

-- 演示用户，密码均为 123456。为便于课程演示，后端按明文比对；正式项目应改 BCrypt。
INSERT INTO sys_user(username, password, real_name, phone, email, avatar_url, user_type) VALUES
('20240001', '123456', '张同学', '13800000000', 'zhang@example.com', NULL, 1),
('20240002', '123456', '李同学', '13800000001', 'li@example.com', NULL, 1),
('teacher01', '123456', '王老师', '13800000002', 'teacher@example.com', NULL, 2),
('admin', '123456', '管理员', '13800000003', 'admin@example.com', NULL, 3);

INSERT INTO sys_user_role(user_id, role_id)
SELECT u.id, r.id
FROM sys_user u
JOIN sys_role r ON (u.user_type = 1 AND r.role_code = 'STUDENT')
  OR (u.user_type = 2 AND r.role_code = 'TEACHER')
  OR (u.user_type = 3 AND r.role_code = 'ADMIN');

INSERT INTO lost_found_item(item_no, title, item_type, category_id, location_id, owner_id, item_name, color, brand, feature_desc, occur_time, contact_name, contact_phone, image_url, status, expire_time) VALUES
('IT202606200001', '白色 AirPods Pro', 2, '电子产品', '图书馆', 1, 'AirPods Pro', '白色', 'Apple', '拾到时放在白色充电盒内，旁边有一本蓝色笔记本。', '2026-06-20 10:23:00', '张同学', '13800000000', NULL, 1, '2026-07-20 23:59:59'),
('IT202606200002', '黑色钱包', 2, '钱包钥匙', '食堂', 2, '钱包', '黑色', NULL, '钱包内可能有校园卡和公交卡。', '2026-06-20 09:15:00', '李同学', '13800000001', NULL, 1, '2026-07-20 23:59:59'),
('IT202606190001', '学生卡（张同学）', 2, '证件卡片', '教学楼', 3, '学生卡', '蓝色', NULL, '教学楼 A 座 304 教室拾到学生卡。', '2026-06-19 18:32:00', '王老师', '13800000002', NULL, 1, '2026-07-19 23:59:59'),
('IT202606190002', '银色 iPhone 14', 1, '电子产品', '体育馆', 1, 'iPhone 14', '银色', 'Apple', '体育馆一楼遗失，手机壳透明。', '2026-06-19 13:30:00', '张同学', '13800000000', NULL, 3, '2026-07-19 23:59:59'),
('IT202605190001', '黑框眼镜', 2, '其他', '图书馆', 2, '眼镜', '黑色', NULL, '图书馆自习区拾到黑框眼镜。', '2026-05-19 22:15:00', '李同学', '13800000001', NULL, 4, '2026-06-01 23:59:59');

INSERT INTO claim_application(claim_no, item_id, applicant_id, proof_desc, status, pickup_time) VALUES
('CL202606200001', 2, 1, '钱包内有校园卡和一张公交卡。', 1, '2026-06-21 15:00:00'),
('CL202606200002', 1, 2, '耳机盒背面有一道小划痕。', 1, '2026-06-21 16:00:00');
