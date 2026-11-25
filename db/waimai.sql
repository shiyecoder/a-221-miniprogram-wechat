-- ============================================================
-- 基于微信小程序的外卖点餐系统 数据库脚本
-- 数据库名：waimai_order
-- 字符集：utf8mb4
-- ============================================================

-- 创建数据库
CREATE DATABASE IF NOT EXISTS waimai_order DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;

USE waimai_order;

-- ============================================================
-- 1. 菜单表 - 系统菜单管理
-- ============================================================
DROP TABLE IF EXISTS sys_menu;
CREATE TABLE sys_menu (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '菜单ID',
  parent_id BIGINT DEFAULT 0 COMMENT '父菜单ID，0表示顶级菜单',
  name VARCHAR(50) NOT NULL COMMENT '菜单名称',
  path VARCHAR(200) DEFAULT '' COMMENT '路由路径',
  component VARCHAR(200) DEFAULT '' COMMENT '组件路径',
  icon VARCHAR(100) DEFAULT '' COMMENT '菜单图标',
  sort_order INT DEFAULT 0 COMMENT '排序号',
  visible TINYINT DEFAULT 1 COMMENT '是否可见：1-是 0-否',
  status TINYINT DEFAULT 1 COMMENT '状态：1-启用 0-禁用',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统菜单表';

-- ============================================================
-- 2. 角色表
-- ============================================================
DROP TABLE IF EXISTS sys_role;
CREATE TABLE sys_role (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '角色ID',
  role_name VARCHAR(50) NOT NULL COMMENT '角色名称',
  role_key VARCHAR(50) NOT NULL COMMENT '角色标识',
  description VARCHAR(200) DEFAULT '' COMMENT '角色描述',
  status TINYINT DEFAULT 1 COMMENT '状态：1-启用 0-禁用',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

-- ============================================================
-- 3. 角色菜单关联表
-- ============================================================
DROP TABLE IF EXISTS sys_role_menu;
CREATE TABLE sys_role_menu (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
  role_id BIGINT NOT NULL COMMENT '角色ID',
  menu_id BIGINT NOT NULL COMMENT '菜单ID',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色菜单关联表';

-- ============================================================
-- 4. 管理员/商家用户表
-- ============================================================
DROP TABLE IF EXISTS sys_user;
CREATE TABLE sys_user (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
  username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
  password VARCHAR(200) NOT NULL COMMENT '密码（加密存储）',
  nickname VARCHAR(50) DEFAULT '' COMMENT '昵称',
  avatar VARCHAR(500) DEFAULT '' COMMENT '头像路径',
  phone VARCHAR(20) DEFAULT '' COMMENT '手机号',
  email VARCHAR(100) DEFAULT '' COMMENT '邮箱',
  role_id BIGINT DEFAULT NULL COMMENT '角色ID',
  status TINYINT DEFAULT 1 COMMENT '状态：1-启用 0-禁用',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统用户表';

-- ============================================================
-- 5. 商家/店铺表
-- ============================================================
DROP TABLE IF EXISTS merchant;
CREATE TABLE merchant (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '商家ID',
  user_id BIGINT DEFAULT NULL COMMENT '关联系统用户ID',
  name VARCHAR(100) NOT NULL COMMENT '店铺名称',
  logo VARCHAR(500) DEFAULT '' COMMENT '店铺Logo',
  phone VARCHAR(20) DEFAULT '' COMMENT '联系电话',
  address VARCHAR(300) DEFAULT '' COMMENT '店铺地址',
  description VARCHAR(500) DEFAULT '' COMMENT '店铺描述',
  business_hours VARCHAR(100) DEFAULT '09:00-22:00' COMMENT '营业时间',
  status TINYINT DEFAULT 0 COMMENT '状态：0-待审核 1-营业中 2-休息中 3-已禁用',
  rating DECIMAL(2,1) DEFAULT 5.0 COMMENT '店铺评分',
  monthly_sales INT DEFAULT 0 COMMENT '月销量',
  delivery_fee DECIMAL(10,2) DEFAULT 0.00 COMMENT '配送费',
  min_price DECIMAL(10,2) DEFAULT 0.00 COMMENT '起送价',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商家/店铺表';

-- ============================================================
-- 6. 菜品分类表
-- ============================================================
DROP TABLE IF EXISTS food_category;
CREATE TABLE food_category (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '分类ID',
  merchant_id BIGINT NOT NULL COMMENT '所属商家ID',
  name VARCHAR(50) NOT NULL COMMENT '分类名称',
  sort_order INT DEFAULT 0 COMMENT '排序号',
  status TINYINT DEFAULT 1 COMMENT '状态：1-启用 0-禁用',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='菜品分类表';

-- ============================================================
-- 7. 菜品表
-- ============================================================
DROP TABLE IF EXISTS food;
CREATE TABLE food (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '菜品ID',
  merchant_id BIGINT NOT NULL COMMENT '所属商家ID',
  category_id BIGINT NOT NULL COMMENT '所属分类ID',
  name VARCHAR(100) NOT NULL COMMENT '菜品名称',
  image VARCHAR(500) DEFAULT '' COMMENT '菜品图片',
  price DECIMAL(10,2) NOT NULL COMMENT '当前价格',
  original_price DECIMAL(10,2) DEFAULT NULL COMMENT '原价',
  description VARCHAR(500) DEFAULT '' COMMENT '菜品描述',
  stock INT DEFAULT 999 COMMENT '库存',
  sales INT DEFAULT 0 COMMENT '销量',
  status TINYINT DEFAULT 1 COMMENT '状态：1-上架 0-下架',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='菜品表';

-- ============================================================
-- 8. 小程序用户表
-- ============================================================
DROP TABLE IF EXISTS wx_user;
CREATE TABLE wx_user (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
  openid VARCHAR(100) DEFAULT '' COMMENT '微信openid',
  nickname VARCHAR(50) DEFAULT '' COMMENT '昵称',
  avatar VARCHAR(500) DEFAULT '' COMMENT '头像',
  phone VARCHAR(20) DEFAULT '' COMMENT '手机号',
  gender TINYINT DEFAULT 0 COMMENT '性别：0-未知 1-男 2-女',
  balance DECIMAL(10,2) DEFAULT 0.00 COMMENT '账户余额',
  pay_password VARCHAR(200) DEFAULT '' COMMENT '支付密码（MD5加密存储）',
  status TINYINT DEFAULT 1 COMMENT '状态：1-正常 0-禁用',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='小程序用户表';

-- ============================================================
-- 8.1 余额变动记录表
-- ============================================================
DROP TABLE IF EXISTS balance_record;
CREATE TABLE balance_record (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '记录ID',
  user_id BIGINT NOT NULL COMMENT '用户ID',
  type TINYINT NOT NULL COMMENT '类型：1-充值 2-消费 3-退款',
  amount DECIMAL(10,2) NOT NULL COMMENT '变动金额（正数）',
  before_balance DECIMAL(10,2) NOT NULL COMMENT '变动前余额',
  after_balance DECIMAL(10,2) NOT NULL COMMENT '变动后余额',
  order_id BIGINT DEFAULT NULL COMMENT '关联订单ID',
  description VARCHAR(200) DEFAULT '' COMMENT '描述',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='余额变动记录表';

-- ============================================================
-- 9. 收货地址表
-- ============================================================
DROP TABLE IF EXISTS user_address;
CREATE TABLE user_address (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '地址ID',
  user_id BIGINT NOT NULL COMMENT '用户ID',
  contact_name VARCHAR(50) NOT NULL COMMENT '联系人姓名',
  contact_phone VARCHAR(20) NOT NULL COMMENT '联系电话',
  address VARCHAR(300) NOT NULL COMMENT '详细地址',
  is_default TINYINT DEFAULT 0 COMMENT '是否默认：1-是 0-否',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='收货地址表';

-- ============================================================
-- 10. 订单表
-- ============================================================
DROP TABLE IF EXISTS `order_info`;
CREATE TABLE `order_info` (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '订单ID',
  order_no VARCHAR(50) NOT NULL UNIQUE COMMENT '订单编号',
  user_id BIGINT NOT NULL COMMENT '下单用户ID',
  merchant_id BIGINT NOT NULL COMMENT '商家ID',
  address_id BIGINT DEFAULT NULL COMMENT '收货地址ID',
  contact_name VARCHAR(50) DEFAULT '' COMMENT '联系人',
  contact_phone VARCHAR(20) DEFAULT '' COMMENT '联系电话',
  delivery_address VARCHAR(300) DEFAULT '' COMMENT '配送地址',
  total_amount DECIMAL(10,2) NOT NULL COMMENT '订单总金额',
  delivery_fee DECIMAL(10,2) DEFAULT 0.00 COMMENT '配送费',
  coupon_amount DECIMAL(10,2) DEFAULT 0.00 COMMENT '优惠金额',
  pay_amount DECIMAL(10,2) NOT NULL COMMENT '实付金额',
  status TINYINT DEFAULT 0 COMMENT '订单状态：0-待支付 1-待接单 2-制作中 3-配送中 4-已完成 5-已取消',
  remark VARCHAR(300) DEFAULT '' COMMENT '订单备注',
  pay_time DATETIME DEFAULT NULL COMMENT '支付时间',
  accept_time DATETIME DEFAULT NULL COMMENT '接单时间',
  deliver_time DATETIME DEFAULT NULL COMMENT '配送时间',
  finish_time DATETIME DEFAULT NULL COMMENT '完成时间',
  cancel_time DATETIME DEFAULT NULL COMMENT '取消时间',
  cancel_reason VARCHAR(200) DEFAULT '' COMMENT '取消原因',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单表';

-- ============================================================
-- 11. 订单明细表
-- ============================================================
DROP TABLE IF EXISTS order_item;
CREATE TABLE order_item (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '明细ID',
  order_id BIGINT NOT NULL COMMENT '订单ID',
  food_id BIGINT NOT NULL COMMENT '菜品ID',
  food_name VARCHAR(100) DEFAULT '' COMMENT '菜品名称',
  food_image VARCHAR(500) DEFAULT '' COMMENT '菜品图片',
  price DECIMAL(10,2) NOT NULL COMMENT '单价',
  quantity INT NOT NULL DEFAULT 1 COMMENT '数量',
  subtotal DECIMAL(10,2) NOT NULL COMMENT '小计金额',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单明细表';

-- ============================================================
-- 12. 评价表
-- ============================================================
DROP TABLE IF EXISTS review;
CREATE TABLE review (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '评价ID',
  order_id BIGINT NOT NULL COMMENT '订单ID',
  user_id BIGINT NOT NULL COMMENT '用户ID',
  merchant_id BIGINT NOT NULL COMMENT '商家ID',
  rating INT NOT NULL DEFAULT 5 COMMENT '评分（1-5）',
  content VARCHAR(500) DEFAULT '' COMMENT '评价内容',
  reply VARCHAR(500) DEFAULT '' COMMENT '商家回复',
  reply_time DATETIME DEFAULT NULL COMMENT '回复时间',
  status TINYINT DEFAULT 1 COMMENT '状态：1-正常 0-已删除',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评价表';

-- ============================================================
-- 13. 优惠券表
-- ============================================================
DROP TABLE IF EXISTS coupon;
CREATE TABLE coupon (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '优惠券ID',
  merchant_id BIGINT DEFAULT NULL COMMENT '商家ID（NULL表示平台券）',
  name VARCHAR(100) NOT NULL COMMENT '优惠券名称',
  type TINYINT NOT NULL DEFAULT 1 COMMENT '类型：1-满减券 2-折扣券',
  threshold DECIMAL(10,2) DEFAULT 0.00 COMMENT '满减门槛金额',
  discount DECIMAL(10,2) DEFAULT 0.00 COMMENT '优惠金额/折扣值',
  total_count INT DEFAULT 0 COMMENT '发放总量',
  remain_count INT DEFAULT 0 COMMENT '剩余数量',
  start_time DATETIME NOT NULL COMMENT '生效时间',
  end_time DATETIME NOT NULL COMMENT '过期时间',
  status TINYINT DEFAULT 1 COMMENT '状态：1-进行中 0-已停用',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='优惠券表';

-- ============================================================
-- 14. 用户优惠券领取表
-- ============================================================
DROP TABLE IF EXISTS user_coupon;
CREATE TABLE user_coupon (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
  user_id BIGINT NOT NULL COMMENT '用户ID',
  coupon_id BIGINT NOT NULL COMMENT '优惠券ID',
  status TINYINT DEFAULT 0 COMMENT '使用状态：0-未使用 1-已使用 2-已过期',
  use_time DATETIME DEFAULT NULL COMMENT '使用时间',
  order_id BIGINT DEFAULT NULL COMMENT '使用的订单ID',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '领取时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户优惠券表';

-- ============================================================
-- 15. 公告表
-- ============================================================
DROP TABLE IF EXISTS notice;
CREATE TABLE notice (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '公告ID',
  title VARCHAR(200) NOT NULL COMMENT '公告标题',
  content TEXT COMMENT '公告内容',
  status TINYINT DEFAULT 1 COMMENT '状态：1-发布 0-下架',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='公告表';

-- ============================================================
-- 16. 购物车表
-- ============================================================
DROP TABLE IF EXISTS cart;
CREATE TABLE cart (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '购物车ID',
  user_id BIGINT NOT NULL COMMENT '用户ID',
  merchant_id BIGINT NOT NULL COMMENT '商家ID',
  food_id BIGINT NOT NULL COMMENT '菜品ID',
  quantity INT NOT NULL DEFAULT 1 COMMENT '数量',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='购物车表';

-- ============================================================
-- 初始化数据
-- ============================================================

-- 系统菜单数据
INSERT INTO sys_menu (id, parent_id, name, path, component, icon, sort_order, visible, status, create_time) VALUES
(1, 0, '首页', '/dashboard', 'dashboard/index', 'HomeFilled', 1, 1, 1, '2025-12-01 09:00:00'),
(2, 0, '商家管理', '/merchant', '', 'Shop', 2, 1, 1, '2025-12-01 09:00:00'),
(3, 2, '商家列表', '/merchant/list', 'merchant/list', '', 1, 1, 1, '2025-12-01 09:00:00'),
(4, 2, '店铺管理', '/merchant/shop', 'merchant/shop', '', 2, 1, 1, '2025-12-01 09:00:00'),
(5, 0, '菜品管理', '/food', '', 'Food', 3, 1, 1, '2025-12-01 09:00:00'),
(6, 5, '分类管理', '/food/category', 'food/category', '', 1, 1, 1, '2025-12-01 09:00:00'),
(7, 5, '菜品列表', '/food/list', 'food/list', '', 2, 1, 1, '2025-12-01 09:00:00'),
(8, 0, '订单管理', '/order', '', 'List', 4, 1, 1, '2025-12-01 09:00:00'),
(9, 8, '订单列表', '/order/list', 'order/list', '', 1, 1, 1, '2025-12-01 09:00:00'),
(10, 0, '用户管理', '/user', '', 'User', 5, 1, 1, '2025-12-01 09:00:00'),
(11, 10, '用户列表', '/user/list', 'user/list', '', 1, 1, 1, '2025-12-01 09:00:00'),
(12, 0, '评价管理', '/review', '', 'ChatDotSquare', 6, 1, 1, '2025-12-01 09:00:00'),
(13, 12, '评价列表', '/review/list', 'review/list', '', 1, 1, 1, '2025-12-01 09:00:00'),
(14, 0, '营销管理', '/marketing', '', 'Ticket', 7, 1, 1, '2025-12-01 09:00:00'),
(15, 14, '优惠券管理', '/marketing/coupon', 'marketing/coupon', '', 1, 1, 1, '2025-12-01 09:00:00'),
(16, 0, '公告管理', '/notice', '', 'Bell', 8, 1, 1, '2025-12-01 09:00:00'),
(17, 16, '公告列表', '/notice/list', 'notice/list', '', 1, 1, 1, '2025-12-01 09:00:00'),
(18, 0, '系统管理', '/system', '', 'Setting', 9, 1, 1, '2025-12-01 09:00:00'),
(19, 18, '菜单管理', '/system/menu', 'system/menu', '', 1, 1, 1, '2025-12-01 09:00:00'),
(20, 18, '角色管理', '/system/role', 'system/role', '', 2, 1, 1, '2025-12-01 09:00:00'),
(21, 14, '轮播图管理', '/marketing/banner', 'marketing/banner', '', 2, 1, 1, '2025-12-01 09:00:00');

-- 角色数据
INSERT INTO sys_role (id, role_name, role_key, description, status, create_time) VALUES
(1, '超级管理员', 'admin', '系统超级管理员，拥有所有权限', 1, '2025-12-01 09:00:00'),
(2, '商家', 'merchant', '餐饮商家，管理自己的店铺和菜品', 1, '2025-12-01 09:00:00');

-- 角色菜单关联（管理员拥有所有菜单）
INSERT INTO sys_role_menu (role_id, menu_id, create_time) VALUES
(1, 1, '2025-12-01 09:00:00'), (1, 2, '2025-12-01 09:00:00'), (1, 3, '2025-12-01 09:00:00'),
(1, 4, '2025-12-01 09:00:00'), (1, 5, '2025-12-01 09:00:00'), (1, 6, '2025-12-01 09:00:00'),
(1, 7, '2025-12-01 09:00:00'), (1, 8, '2025-12-01 09:00:00'), (1, 9, '2025-12-01 09:00:00'),
(1, 10, '2025-12-01 09:00:00'), (1, 11, '2025-12-01 09:00:00'), (1, 12, '2025-12-01 09:00:00'),
(1, 13, '2025-12-01 09:00:00'), (1, 14, '2025-12-01 09:00:00'), (1, 15, '2025-12-01 09:00:00'),
(1, 16, '2025-12-01 09:00:00'), (1, 17, '2025-12-01 09:00:00'), (1, 18, '2025-12-01 09:00:00'),
(1, 19, '2025-12-01 09:00:00'), (1, 20, '2025-12-01 09:00:00'),
(1, 21, '2025-12-01 09:00:00');

-- 商家角色菜单（不含系统管理-菜单管理）
INSERT INTO sys_role_menu (role_id, menu_id, create_time) VALUES
(2, 1, '2025-12-01 09:00:00'), (2, 4, '2025-12-01 09:00:00'),
(2, 5, '2025-12-01 09:00:00'), (2, 6, '2025-12-01 09:00:00'),
(2, 7, '2025-12-01 09:00:00'), (2, 8, '2025-12-01 09:00:00'),
(2, 9, '2025-12-01 09:00:00'), (2, 12, '2025-12-01 09:00:00'),
(2, 13, '2025-12-01 09:00:00'), (2, 14, '2025-12-01 09:00:00'),
(2, 15, '2025-12-01 09:00:00'), (2, 16, '2025-12-01 09:00:00'),
(2, 17, '2025-12-01 09:00:00');

-- 系统用户（密码为MD5加密的123456）
INSERT INTO sys_user (id, username, password, nickname, phone, email, role_id, status, create_time) VALUES
(1, 'admin', 'e10adc3949ba59abbe56e057f20f883e', '系统管理员', '13800000000', 'admin@waimai.com', 1, 1, '2025-12-01 08:30:00'),
(2, 'merchant1', 'e10adc3949ba59abbe56e057f20f883e', '美味小厨', '13800000001', 'merchant1@waimai.com', 2, 1, '2025-12-05 10:15:00'),
(3, 'merchant2', 'e10adc3949ba59abbe56e057f20f883e', '快乐食堂', '13800000002', 'merchant2@waimai.com', 2, 1, '2025-12-08 14:20:00'),
(4, 'merchant3', 'e10adc3949ba59abbe56e057f20f883e', '鲜香阁', '13800000003', 'merchant3@waimai.com', 2, 1, '2025-12-12 09:45:00'),
(5, 'merchant4', 'e10adc3949ba59abbe56e057f20f883e', '幸福餐厅', '13800000004', 'merchant4@waimai.com', 2, 1, '2026-01-03 11:30:00');

-- 商家/店铺数据
INSERT INTO merchant (id, user_id, name, phone, address, description, business_hours, status, rating, monthly_sales, delivery_fee, min_price, create_time) VALUES
(1, 2, '美味小厨', '13800000001', '北京市朝阳区建国路88号', '精选新鲜食材，每日现做，家的味道', '08:00-22:00', 1, 4.8, 1580, 3.00, 20.00, '2025-12-05 10:20:00'),
(2, 3, '快乐食堂', '13800000002', '北京市海淀区中关村大街66号', '经济实惠，分量十足，学生最爱', '07:00-21:00', 1, 4.5, 2360, 2.00, 15.00, '2025-12-08 14:25:00'),
(3, 4, '鲜香阁', '13800000003', '北京市西城区金融街28号', '川湘菜系，麻辣鲜香，正宗口味', '10:00-23:00', 1, 4.7, 980, 5.00, 30.00, '2025-12-12 09:50:00'),
(4, 5, '幸福餐厅', '13800000004', '北京市东城区王府井大街100号', '中西合璧，健康美味，品质之选', '09:00-22:00', 1, 4.6, 760, 4.00, 25.00, '2026-01-03 11:35:00');

-- 菜品分类
INSERT INTO food_category (id, merchant_id, name, sort_order, status, create_time) VALUES
(1, 1, '招牌菜', 1, 1, '2025-12-06 08:00:00'),
(2, 1, '米饭套餐', 2, 1, '2025-12-06 08:05:00'),
(3, 1, '面食', 3, 1, '2025-12-06 08:10:00'),
(4, 1, '饮品', 4, 1, '2025-12-06 08:15:00'),
(5, 1, '小食', 5, 1, '2025-12-06 08:20:00'),
(6, 2, '盖浇饭', 1, 1, '2025-12-09 09:00:00'),
(7, 2, '炒菜', 2, 1, '2025-12-09 09:05:00'),
(8, 2, '汤粥', 3, 1, '2025-12-09 09:10:00'),
(9, 2, '饮品', 4, 1, '2025-12-09 09:15:00'),
(10, 3, '川菜', 1, 1, '2025-12-13 10:00:00'),
(11, 3, '湘菜', 2, 1, '2025-12-13 10:05:00'),
(12, 3, '凉菜', 3, 1, '2025-12-13 10:10:00'),
(13, 3, '主食', 4, 1, '2025-12-13 10:15:00'),
(14, 4, '西式简餐', 1, 1, '2026-01-04 08:00:00'),
(15, 4, '中式套餐', 2, 1, '2026-01-04 08:05:00'),
(16, 4, '沙拉轻食', 3, 1, '2026-01-04 08:10:00'),
(17, 4, '饮品甜点', 4, 1, '2026-01-04 08:15:00');

-- 菜品数据（每个商家8-12个菜品）
INSERT INTO food (id, merchant_id, category_id, name, price, original_price, description, stock, sales, status, create_time) VALUES
-- 美味小厨的菜品
(1, 1, 1, '秘制红烧肉', 38.00, 45.00, '精选五花肉，慢火炖制2小时，入口即化', 100, 856, 1, '2025-12-07 09:00:00'),
(2, 1, 1, '清蒸鲈鱼', 58.00, 68.00, '新鲜鲈鱼，清蒸保留原汁原味', 50, 423, 1, '2025-12-07 09:05:00'),
(3, 1, 2, '番茄牛腩饭', 28.00, 32.00, '番茄炖牛腩，酸甜可口，配白米饭', 200, 1245, 1, '2025-12-07 09:10:00'),
(4, 1, 2, '黄焖鸡米饭', 22.00, 26.00, '鸡腿肉焖制，酱香浓郁', 200, 1680, 1, '2025-12-07 09:15:00'),
(5, 1, 3, '兰州拉面', 18.00, NULL, '手工拉面，牛骨浓汤', 150, 920, 1, '2025-12-07 09:20:00'),
(6, 1, 3, '炸酱面', 16.00, NULL, '老北京炸酱面，黄瓜丝配菜', 150, 760, 1, '2025-12-07 09:25:00'),
(7, 1, 4, '鲜榨橙汁', 12.00, 15.00, '现榨鲜橙，不加水不加糖', 100, 580, 1, '2025-12-07 09:30:00'),
(8, 1, 5, '炸鸡翅（6只）', 22.00, 28.00, '外酥里嫩，秘制调味', 100, 670, 1, '2025-12-07 09:35:00'),
(9, 1, 5, '薯条（大份）', 12.00, NULL, '现炸薯条，金黄酥脆', 200, 890, 1, '2025-12-07 09:40:00'),
(10, 1, 4, '冰镇酸梅汤', 8.00, 10.00, '传统酸梅汤，清凉解暑', 200, 1100, 1, '2025-12-07 09:45:00'),
-- 快乐食堂的菜品
(11, 2, 6, '鱼香肉丝盖饭', 18.00, 22.00, '经典鱼香肉丝，酸甜可口', 300, 2450, 1, '2025-12-10 10:00:00'),
(12, 2, 6, '宫保鸡丁盖饭', 18.00, 22.00, '花生鸡丁，微辣鲜香', 300, 2180, 1, '2025-12-10 10:05:00'),
(13, 2, 6, '红烧排骨饭', 25.00, 30.00, '大块排骨，酱香味美', 200, 1560, 1, '2025-12-10 10:10:00'),
(14, 2, 7, '青椒肉丝', 16.00, NULL, '青椒炒肉丝，清爽下饭', 200, 980, 1, '2025-12-10 10:15:00'),
(15, 2, 7, '西红柿炒蛋', 12.00, NULL, '家常味道，营养丰富', 300, 1890, 1, '2025-12-10 10:20:00'),
(16, 2, 7, '麻婆豆腐', 14.00, NULL, '麻辣鲜香，嫩滑可口', 200, 1230, 1, '2025-12-10 10:25:00'),
(17, 2, 8, '紫菜蛋花汤', 6.00, NULL, '清淡营养，暖胃暖心', 500, 3200, 1, '2025-12-10 10:30:00'),
(18, 2, 8, '小米粥', 5.00, NULL, '慢熬小米粥，养胃佳品', 500, 2800, 1, '2025-12-10 10:35:00'),
(19, 2, 9, '可乐', 3.00, NULL, '冰镇可乐330ml', 500, 4500, 1, '2025-12-10 10:40:00'),
(20, 2, 9, '矿泉水', 2.00, NULL, '纯净矿泉水550ml', 500, 3800, 1, '2025-12-10 10:45:00'),
-- 鲜香阁的菜品
(21, 3, 10, '水煮鱼', 48.00, 58.00, '麻辣鲜香，鱼片嫩滑', 80, 680, 1, '2025-12-14 11:00:00'),
(22, 3, 10, '回锅肉', 32.00, 38.00, '五花肉配蒜苗，经典川味', 100, 520, 1, '2025-12-14 11:05:00'),
(23, 3, 10, '毛血旺', 42.00, 50.00, '麻辣鲜香，食材丰富', 80, 460, 1, '2025-12-14 11:10:00'),
(24, 3, 11, '剁椒鱼头', 52.00, 62.00, '鲜辣入味，肉质细嫩', 60, 380, 1, '2025-12-14 11:15:00'),
(25, 3, 11, '小炒黄牛肉', 38.00, 45.00, '鲜嫩牛肉，辣椒爆炒', 100, 420, 1, '2025-12-14 11:20:00'),
(26, 3, 12, '凉拌木耳', 16.00, NULL, '爽口木耳，酸辣开胃', 150, 350, 1, '2025-12-14 11:25:00'),
(27, 3, 12, '口水鸡', 28.00, 32.00, '麻辣鲜香，鸡肉嫩滑', 100, 290, 1, '2025-12-14 11:30:00'),
(28, 3, 13, '蛋炒饭', 12.00, NULL, '粒粒分明，蛋香四溢', 300, 680, 1, '2025-12-14 11:35:00'),
(29, 3, 13, '担担面', 15.00, NULL, '经典川味面食', 200, 540, 1, '2025-12-14 11:40:00'),
-- 幸福餐厅的菜品
(30, 4, 14, '黑椒牛排', 52.00, 68.00, '精选牛排，黑椒酱汁', 80, 380, 1, '2026-01-05 09:00:00'),
(31, 4, 14, '意大利面', 28.00, 35.00, '番茄肉酱意面，正宗意式风味', 100, 450, 1, '2026-01-05 09:05:00'),
(32, 4, 14, '炸鱼薯条', 32.00, 38.00, '英式经典，外酥里嫩', 100, 320, 1, '2026-01-05 09:10:00'),
(33, 4, 15, '红烧牛肉套餐', 35.00, 42.00, '牛肉软烂入味，配米饭和小菜', 150, 560, 1, '2026-01-05 09:15:00'),
(34, 4, 15, '糖醋里脊套餐', 30.00, 36.00, '酸甜可口，配米饭和汤', 150, 480, 1, '2026-01-05 09:20:00'),
(35, 4, 16, '凯撒沙拉', 22.00, 28.00, '新鲜蔬菜，凯撒酱汁', 100, 260, 1, '2026-01-05 09:25:00'),
(36, 4, 16, '水果沙拉', 18.00, 22.00, '时令水果，酸奶酱汁', 100, 310, 1, '2026-01-05 09:30:00'),
(37, 4, 17, '拿铁咖啡', 18.00, 22.00, '现磨咖啡豆，香浓顺滑', 200, 580, 1, '2026-01-05 09:35:00'),
(38, 4, 17, '芒果慕斯', 22.00, 28.00, '新鲜芒果，口感细腻', 80, 240, 1, '2026-01-05 09:40:00');

-- 小程序用户（分散在不同日期创建，默认余额200，支付密码为MD5加密的123456）
INSERT INTO wx_user (id, openid, nickname, phone, gender, balance, pay_password, status, create_time) VALUES
(1, 'ox1234567890abcdef01', '美食达人', '15900000001', 1, 200.00, 'e10adc3949ba59abbe56e057f20f883e', 1, '2025-12-10 12:30:00'),
(2, 'ox1234567890abcdef02', '吃货小王', '15900000002', 2, 200.00, 'e10adc3949ba59abbe56e057f20f883e', 1, '2025-12-12 18:45:00'),
(3, 'ox1234567890abcdef03', '张同学', '15900000003', 1, 200.00, 'e10adc3949ba59abbe56e057f20f883e', 1, '2025-12-15 08:20:00'),
(4, 'ox1234567890abcdef04', '李小姐', '15900000004', 2, 200.00, 'e10adc3949ba59abbe56e057f20f883e', 1, '2025-12-18 14:10:00'),
(5, 'ox1234567890abcdef05', '王大厨', '15900000005', 1, 200.00, 'e10adc3949ba59abbe56e057f20f883e', 1, '2025-12-22 20:00:00'),
(6, 'ox1234567890abcdef06', '赵美食', '15900000006', 2, 200.00, 'e10adc3949ba59abbe56e057f20f883e', 1, '2025-12-25 10:30:00'),
(7, 'ox1234567890abcdef07', '刘同学', '15900000007', 1, 200.00, 'e10adc3949ba59abbe56e057f20f883e', 1, '2025-12-28 16:15:00'),
(8, 'ox1234567890abcdef08', '陈先生', '15900000008', 1, 200.00, 'e10adc3949ba59abbe56e057f20f883e', 1, '2026-01-02 09:45:00'),
(9, 'ox1234567890abcdef09', '周小妹', '15900000009', 2, 200.00, 'e10adc3949ba59abbe56e057f20f883e', 1, '2026-01-06 11:20:00'),
(10, 'ox1234567890abcdef10', '孙师傅', '15900000010', 1, 200.00, 'e10adc3949ba59abbe56e057f20f883e', 1, '2026-01-10 15:55:00'),
(11, 'ox1234567890abcdef11', '马小跳', '15900000011', 1, 200.00, 'e10adc3949ba59abbe56e057f20f883e', 1, '2026-01-15 07:30:00'),
(12, 'ox1234567890abcdef12', '朱小花', '15900000012', 2, 200.00, 'e10adc3949ba59abbe56e057f20f883e', 1, '2026-01-20 13:40:00'),
(13, 'ox1234567890abcdef13', '何大力', '15900000013', 1, 200.00, 'e10adc3949ba59abbe56e057f20f883e', 1, '2026-01-25 19:10:00'),
(14, 'ox1234567890abcdef14', '林妹妹', '15900000014', 2, 200.00, 'e10adc3949ba59abbe56e057f20f883e', 1, '2026-02-01 08:50:00'),
(15, 'ox1234567890abcdef15', '黄小明', '15900000015', 1, 200.00, 'e10adc3949ba59abbe56e057f20f883e', 1, '2026-02-05 22:00:00'),
(16, 'ox1234567890abcdef16', '杨过儿', '15900000016', 1, 200.00, 'e10adc3949ba59abbe56e057f20f883e', 1, '2026-02-10 10:00:00'),
(17, 'ox1234567890abcdef17', '小龙女', '15900000017', 2, 200.00, 'e10adc3949ba59abbe56e057f20f883e', 1, '2026-02-15 14:30:00'),
(18, 'ox1234567890abcdef18', '郭大侠', '15900000018', 1, 200.00, 'e10adc3949ba59abbe56e057f20f883e', 1, '2026-02-20 17:20:00'),
(19, 'ox1234567890abcdef19', '黄蓉儿', '15900000019', 2, 200.00, 'e10adc3949ba59abbe56e057f20f883e', 1, '2026-02-28 09:15:00'),
(20, 'ox1234567890abcdef20', '段王爷', '15900000020', 1, 200.00, 'e10adc3949ba59abbe56e057f20f883e', 1, '2026-03-05 11:45:00');

-- 收货地址
INSERT INTO user_address (id, user_id, contact_name, contact_phone, address, is_default, create_time) VALUES
(1, 1, '张三', '15900000001', '北京市朝阳区建国路100号院3号楼501', 1, '2025-12-10 12:35:00'),
(2, 1, '张三', '15900000001', '北京市海淀区知春路68号院1号楼302', 0, '2025-12-11 09:00:00'),
(3, 2, '王丽', '15900000002', '北京市海淀区中关村南大街5号理工大学宿舍', 1, '2025-12-12 18:50:00'),
(4, 3, '张明', '15900000003', '北京市西城区德胜门外大街15号', 1, '2025-12-15 08:25:00'),
(5, 4, '李婷', '15900000004', '北京市朝阳区望京SOHO T3 25层', 1, '2025-12-18 14:15:00'),
(6, 5, '王建国', '15900000005', '北京市东城区东直门内大街10号', 1, '2025-12-22 20:05:00'),
(7, 6, '赵芳', '15900000006', '北京市丰台区丽泽商务区1号楼', 1, '2025-12-25 10:35:00'),
(8, 7, '刘洋', '15900000007', '北京市海淀区五道口华联商厦旁', 1, '2025-12-28 16:20:00'),
(9, 8, '陈光', '15900000008', '北京市朝阳区三里屯太古里南区', 1, '2026-01-02 09:50:00'),
(10, 9, '周欣', '15900000009', '北京市西城区西单大悦城旁', 1, '2026-01-06 11:25:00');

-- 订单数据（分布在不同日期，不同状态）
INSERT INTO order_info (id, order_no, user_id, merchant_id, contact_name, contact_phone, delivery_address, total_amount, delivery_fee, coupon_amount, pay_amount, status, remark, pay_time, accept_time, deliver_time, finish_time, create_time) VALUES
(1, 'WM20251215001', 1, 1, '张三', '15900000001', '北京市朝阳区建国路100号院3号楼501', 66.00, 3.00, 5.00, 64.00, 4, '少放辣', '2025-12-15 12:05:00', '2025-12-15 12:08:00', '2025-12-15 12:35:00', '2025-12-15 12:50:00', '2025-12-15 12:00:00'),
(2, 'WM20251216001', 2, 2, '王丽', '15900000002', '北京市海淀区中关村南大街5号理工大学宿舍', 42.00, 2.00, 0.00, 44.00, 4, '', '2025-12-16 11:32:00', '2025-12-16 11:35:00', '2025-12-16 12:00:00', '2025-12-16 12:15:00', '2025-12-16 11:30:00'),
(3, 'WM20251218001', 3, 1, '张明', '15900000003', '北京市西城区德胜门外大街15号', 50.00, 3.00, 0.00, 53.00, 4, '多加点菜', '2025-12-18 18:02:00', '2025-12-18 18:05:00', '2025-12-18 18:30:00', '2025-12-18 18:45:00', '2025-12-18 18:00:00'),
(4, 'WM20251220001', 4, 3, '李婷', '15900000004', '北京市朝阳区望京SOHO T3 25层', 90.00, 5.00, 10.00, 85.00, 4, '', '2025-12-20 12:15:00', '2025-12-20 12:18:00', '2025-12-20 12:45:00', '2025-12-20 13:00:00', '2025-12-20 12:10:00'),
(5, 'WM20251222001', 5, 2, '王建国', '15900000005', '北京市东城区东直门内大街10号', 36.00, 2.00, 0.00, 38.00, 4, '', '2025-12-22 19:22:00', '2025-12-22 19:25:00', '2025-12-22 19:50:00', '2025-12-22 20:05:00', '2025-12-22 19:20:00'),
(6, 'WM20251225001', 1, 2, '张三', '15900000001', '北京市朝阳区建国路100号院3号楼501', 24.00, 2.00, 0.00, 26.00, 4, '圣诞快乐', '2025-12-25 12:05:00', '2025-12-25 12:08:00', '2025-12-25 12:30:00', '2025-12-25 12:42:00', '2025-12-25 12:00:00'),
(7, 'WM20251228001', 6, 4, '赵芳', '15900000006', '北京市丰台区丽泽商务区1号楼', 80.00, 4.00, 5.00, 79.00, 4, '', '2025-12-28 12:32:00', '2025-12-28 12:35:00', '2025-12-28 13:00:00', '2025-12-28 13:15:00', '2025-12-28 12:30:00'),
(8, 'WM20260101001', 2, 1, '王丽', '15900000002', '北京市海淀区中关村南大街5号理工大学宿舍', 56.00, 3.00, 0.00, 59.00, 4, '新年第一单', '2026-01-01 11:32:00', '2026-01-01 11:35:00', '2026-01-01 12:00:00', '2026-01-01 12:18:00', '2026-01-01 11:30:00'),
(9, 'WM20260105001', 7, 3, '刘洋', '15900000007', '北京市海淀区五道口华联商厦旁', 58.00, 5.00, 0.00, 63.00, 4, '', '2026-01-05 18:12:00', '2026-01-05 18:15:00', '2026-01-05 18:40:00', '2026-01-05 18:55:00', '2026-01-05 18:10:00'),
(10, 'WM20260108001', 8, 1, '陈光', '15900000008', '北京市朝阳区三里屯太古里南区', 38.00, 3.00, 0.00, 41.00, 4, '', '2026-01-08 12:22:00', '2026-01-08 12:25:00', '2026-01-08 12:50:00', '2026-01-08 13:05:00', '2026-01-08 12:20:00'),
(11, 'WM20260112001', 3, 2, '张明', '15900000003', '北京市西城区德胜门外大街15号', 30.00, 2.00, 0.00, 32.00, 4, '', '2026-01-12 19:02:00', '2026-01-12 19:05:00', '2026-01-12 19:30:00', '2026-01-12 19:42:00', '2026-01-12 19:00:00'),
(12, 'WM20260118001', 9, 4, '周欣', '15900000009', '北京市西城区西单大悦城旁', 70.00, 4.00, 10.00, 64.00, 4, '', '2026-01-18 12:17:00', '2026-01-18 12:20:00', '2026-01-18 12:45:00', '2026-01-18 13:00:00', '2026-01-18 12:15:00'),
(13, 'WM20260125001', 1, 3, '张三', '15900000001', '北京市朝阳区建国路100号院3号楼501', 80.00, 5.00, 0.00, 85.00, 4, '', '2026-01-25 12:05:00', '2026-01-25 12:08:00', '2026-01-25 12:35:00', '2026-01-25 12:50:00', '2026-01-25 12:00:00'),
(14, 'WM20260201001', 10, 1, '孙志强', '15900000010', '北京市朝阳区国贸CBD', 46.00, 3.00, 0.00, 49.00, 4, '', '2026-02-01 11:42:00', '2026-02-01 11:45:00', '2026-02-01 12:10:00', '2026-02-01 12:25:00', '2026-02-01 11:40:00'),
(15, 'WM20260210001', 4, 2, '李婷', '15900000004', '北京市朝阳区望京SOHO T3 25层', 25.00, 2.00, 0.00, 27.00, 4, '', '2026-02-10 12:32:00', '2026-02-10 12:35:00', '2026-02-10 13:00:00', '2026-02-10 13:12:00', '2026-02-10 12:30:00'),
(16, 'WM20260220001', 5, 4, '王建国', '15900000005', '北京市东城区东直门内大街10号', 52.00, 4.00, 0.00, 56.00, 4, '', '2026-02-20 18:22:00', '2026-02-20 18:25:00', '2026-02-20 18:50:00', '2026-02-20 19:05:00', '2026-02-20 18:20:00'),
(17, 'WM20260301001', 6, 1, '赵芳', '15900000006', '北京市丰台区丽泽商务区1号楼', 28.00, 3.00, 0.00, 31.00, 4, '', '2026-03-01 12:02:00', '2026-03-01 12:05:00', '2026-03-01 12:30:00', '2026-03-01 12:45:00', '2026-03-01 12:00:00'),
(18, 'WM20260305001', 11, 3, '马小跳', '15900000011', '北京市朝阳区大悦城', 48.00, 5.00, 0.00, 53.00, 4, '', '2026-03-05 11:42:00', '2026-03-05 11:45:00', '2026-03-05 12:10:00', '2026-03-05 12:28:00', '2026-03-05 11:40:00'),
(19, 'WM20260310001', 12, 2, '朱小花', '15900000012', '北京市海淀区中关村', 20.00, 2.00, 0.00, 22.00, 4, '', '2026-03-10 18:02:00', '2026-03-10 18:05:00', '2026-03-10 18:30:00', '2026-03-10 18:42:00', '2026-03-10 18:00:00'),
(20, 'WM20260315001', 13, 1, '何大力', '15900000013', '北京市东城区安定门', 60.00, 3.00, 5.00, 58.00, 4, '不要葱', '2026-03-15 12:12:00', '2026-03-15 12:15:00', '2026-03-15 12:40:00', '2026-03-15 12:55:00', '2026-03-15 12:10:00'),
-- 进行中的订单
(21, 'WM20260318001', 1, 1, '张三', '15900000001', '北京市朝阳区建国路100号院3号楼501', 38.00, 3.00, 0.00, 41.00, 1, '', '2026-03-18 12:05:00', NULL, NULL, NULL, '2026-03-18 12:00:00'),
(22, 'WM20260318002', 2, 2, '王丽', '15900000002', '北京市海淀区中关村南大街5号理工大学宿舍', 36.00, 2.00, 0.00, 38.00, 2, '快点做', '2026-03-18 12:32:00', '2026-03-18 12:35:00', NULL, NULL, '2026-03-18 12:30:00'),
(23, 'WM20260318003', 3, 3, '张明', '15900000003', '北京市西城区德胜门外大街15号', 48.00, 5.00, 0.00, 53.00, 3, '', '2026-03-18 12:42:00', '2026-03-18 12:45:00', '2026-03-18 13:10:00', NULL, '2026-03-18 12:40:00'),
(24, 'WM20260319001', 14, 4, '林妹妹', '15900000014', '北京市朝阳区望京绿地中心', 52.00, 4.00, 0.00, 56.00, 0, '', NULL, NULL, NULL, NULL, '2026-03-19 09:30:00'),
-- 已取消的订单
(25, 'WM20260110001', 7, 1, '刘洋', '15900000007', '北京市海淀区五道口', 28.00, 3.00, 0.00, 31.00, 5, '', NULL, NULL, NULL, NULL, '2026-01-10 18:00:00');

UPDATE order_info SET cancel_time = '2026-01-10 18:05:00', cancel_reason = '下错单了' WHERE id = 25;

-- 订单明细
INSERT INTO order_item (order_id, food_id, food_name, food_image, price, quantity, subtotal, create_time) VALUES
(1, 1, '秘制红烧肉', '', 38.00, 1, 38.00, '2025-12-15 12:00:00'),
(1, 3, '番茄牛腩饭', '', 28.00, 1, 28.00, '2025-12-15 12:00:00'),
(2, 11, '鱼香肉丝盖饭', '', 18.00, 1, 18.00, '2025-12-16 11:30:00'),
(2, 12, '宫保鸡丁盖饭', '', 18.00, 1, 18.00, '2025-12-16 11:30:00'),
(2, 17, '紫菜蛋花汤', '', 6.00, 1, 6.00, '2025-12-16 11:30:00'),
(3, 4, '黄焖鸡米饭', '', 22.00, 1, 22.00, '2025-12-18 18:00:00'),
(3, 3, '番茄牛腩饭', '', 28.00, 1, 28.00, '2025-12-18 18:00:00'),
(4, 21, '水煮鱼', '', 48.00, 1, 48.00, '2025-12-20 12:10:00'),
(4, 22, '回锅肉', '', 32.00, 1, 32.00, '2025-12-20 12:10:00'),
(4, 28, '蛋炒饭', '', 12.00, 1, 12.00, '2025-12-20 12:10:00'),
(5, 11, '鱼香肉丝盖饭', '', 18.00, 2, 36.00, '2025-12-22 19:20:00'),
(6, 12, '宫保鸡丁盖饭', '', 18.00, 1, 18.00, '2025-12-25 12:00:00'),
(6, 17, '紫菜蛋花汤', '', 6.00, 1, 6.00, '2025-12-25 12:00:00'),
(7, 30, '黑椒牛排', '', 52.00, 1, 52.00, '2025-12-28 12:30:00'),
(7, 31, '意大利面', '', 28.00, 1, 28.00, '2025-12-28 12:30:00'),
(8, 1, '秘制红烧肉', '', 38.00, 1, 38.00, '2026-01-01 11:30:00'),
(8, 5, '兰州拉面', '', 18.00, 1, 18.00, '2026-01-01 11:30:00'),
(9, 21, '水煮鱼', '', 48.00, 1, 48.00, '2026-01-05 18:10:00'),
(9, 28, '蛋炒饭', '', 12.00, 1, 12.00, '2026-01-05 18:10:00'),
(10, 3, '番茄牛腩饭', '', 28.00, 1, 28.00, '2026-01-08 12:20:00'),
(10, 10, '冰镇酸梅汤', '', 8.00, 1, 8.00, '2026-01-08 12:20:00'),
(11, 15, '西红柿炒蛋', '', 12.00, 1, 12.00, '2026-01-12 19:00:00'),
(11, 11, '鱼香肉丝盖饭', '', 18.00, 1, 18.00, '2026-01-12 19:00:00'),
(12, 30, '黑椒牛排', '', 52.00, 1, 52.00, '2026-01-18 12:15:00'),
(12, 37, '拿铁咖啡', '', 18.00, 1, 18.00, '2026-01-18 12:15:00'),
(13, 21, '水煮鱼', '', 48.00, 1, 48.00, '2026-01-25 12:00:00'),
(13, 22, '回锅肉', '', 32.00, 1, 32.00, '2026-01-25 12:00:00'),
(14, 3, '番茄牛腩饭', '', 28.00, 1, 28.00, '2026-02-01 11:40:00'),
(14, 5, '兰州拉面', '', 18.00, 1, 18.00, '2026-02-01 11:40:00'),
(15, 13, '红烧排骨饭', '', 25.00, 1, 25.00, '2026-02-10 12:30:00'),
(16, 30, '黑椒牛排', '', 52.00, 1, 52.00, '2026-02-20 18:20:00'),
(17, 3, '番茄牛腩饭', '', 28.00, 1, 28.00, '2026-03-01 12:00:00'),
(18, 21, '水煮鱼', '', 48.00, 1, 48.00, '2026-03-05 11:40:00'),
(19, 15, '西红柿炒蛋', '', 12.00, 1, 12.00, '2026-03-10 18:00:00'),
(19, 19, '可乐', '', 3.00, 1, 3.00, '2026-03-10 18:00:00'),
(19, 18, '小米粥', '', 5.00, 1, 5.00, '2026-03-10 18:00:00'),
(20, 1, '秘制红烧肉', '', 38.00, 1, 38.00, '2026-03-15 12:10:00'),
(20, 4, '黄焖鸡米饭', '', 22.00, 1, 22.00, '2026-03-15 12:10:00'),
(21, 1, '秘制红烧肉', '', 38.00, 1, 38.00, '2026-03-18 12:00:00'),
(22, 11, '鱼香肉丝盖饭', '', 18.00, 2, 36.00, '2026-03-18 12:30:00'),
(23, 21, '水煮鱼', '', 48.00, 1, 48.00, '2026-03-18 12:40:00'),
(24, 30, '黑椒牛排', '', 52.00, 1, 52.00, '2026-03-19 09:30:00'),
(25, 3, '番茄牛腩饭', '', 28.00, 1, 28.00, '2026-01-10 18:00:00');

-- 评价数据
INSERT INTO review (id, order_id, user_id, merchant_id, rating, content, reply, reply_time, status, create_time) VALUES
(1, 1, 1, 1, 5, '红烧肉味道很棒，入口即化，下次还来！', '感谢您的好评，欢迎再来！', '2025-12-15 15:00:00', 1, '2025-12-15 13:00:00'),
(2, 2, 2, 2, 4, '分量很足，价格实惠，就是送的有点慢', '感谢反馈，我们会优化配送速度', '2025-12-16 16:00:00', 1, '2025-12-16 12:30:00'),
(3, 3, 3, 1, 5, '番茄牛腩饭超级好吃，牛肉很大块', '', NULL, 1, '2025-12-18 19:00:00'),
(4, 4, 4, 3, 5, '水煮鱼太赞了，正宗川味！', '谢谢支持，我们一直坚持正宗口味', '2025-12-20 16:00:00', 1, '2025-12-20 13:30:00'),
(5, 5, 5, 2, 4, '鱼香肉丝不错，但是有点咸了', '', NULL, 1, '2025-12-22 20:30:00'),
(6, 6, 1, 2, 5, '圣诞节加餐，味道一如既往的好', '', NULL, 1, '2025-12-25 13:00:00'),
(7, 7, 6, 4, 5, '牛排做得很好，西餐风味十足', '感谢肯定！', '2025-12-28 16:00:00', 1, '2025-12-28 13:30:00'),
(8, 8, 2, 1, 4, '新年第一单，味道还是那么好', '', NULL, 1, '2026-01-01 12:30:00'),
(9, 9, 7, 3, 5, '水煮鱼辣度刚好，很过瘾！', '', NULL, 1, '2026-01-05 19:00:00'),
(10, 10, 8, 1, 5, '番茄牛腩饭是我的最爱', '谢谢您的喜爱！', '2026-01-08 15:00:00', 1, '2026-01-08 13:30:00'),
(11, 11, 3, 2, 4, '西红柿炒蛋家常味道很好', '', NULL, 1, '2026-01-12 20:00:00'),
(12, 12, 9, 4, 5, '黑椒牛排配咖啡，绝了！', '', NULL, 1, '2026-01-18 13:30:00'),
(13, 13, 1, 3, 4, '水煮鱼还是很好吃，回锅肉也不错', '', NULL, 1, '2026-01-25 13:00:00'),
(14, 14, 10, 1, 5, '出品稳定，味道很好', '', NULL, 1, '2026-02-01 12:30:00'),
(15, 15, 4, 2, 5, '排骨饭味道很正', '', NULL, 1, '2026-02-10 13:30:00');

-- 优惠券数据
INSERT INTO coupon (id, merchant_id, name, type, threshold, discount, total_count, remain_count, start_time, end_time, status, create_time) VALUES
(1, NULL, '新用户满20减5', 1, 20.00, 5.00, 1000, 856, '2025-12-01 00:00:00', '2026-06-30 23:59:59', 1, '2025-12-01 10:00:00'),
(2, NULL, '满50减10', 1, 50.00, 10.00, 500, 380, '2025-12-15 00:00:00', '2026-06-30 23:59:59', 1, '2025-12-15 10:00:00'),
(3, 1, '美味小厨满30减5', 1, 30.00, 5.00, 200, 145, '2026-01-01 00:00:00', '2026-06-30 23:59:59', 1, '2026-01-01 08:00:00'),
(4, 2, '快乐食堂满15减3', 1, 15.00, 3.00, 300, 210, '2026-01-01 00:00:00', '2026-06-30 23:59:59', 1, '2026-01-01 08:00:00'),
(5, 3, '鲜香阁满80减15', 1, 80.00, 15.00, 100, 78, '2026-02-01 00:00:00', '2026-06-30 23:59:59', 1, '2026-02-01 08:00:00'),
(6, 4, '幸福餐厅9折券', 2, 0.00, 9.00, 200, 165, '2026-02-14 00:00:00', '2026-06-30 23:59:59', 1, '2026-02-14 08:00:00');

-- 用户优惠券领取记录
INSERT INTO user_coupon (user_id, coupon_id, status, use_time, order_id, create_time) VALUES
(1, 1, 1, '2025-12-15 12:00:00', 1, '2025-12-10 12:40:00'),
(4, 2, 1, '2025-12-20 12:10:00', 4, '2025-12-18 14:20:00'),
(6, 2, 1, '2025-12-28 12:30:00', 7, '2025-12-25 10:40:00'),
(9, 2, 1, '2026-01-18 12:15:00', 12, '2026-01-06 11:30:00'),
(13, 3, 1, '2026-03-15 12:10:00', 20, '2026-01-25 19:15:00'),
(1, 3, 0, NULL, NULL, '2026-02-05 09:00:00'),
(2, 4, 0, NULL, NULL, '2026-01-20 15:30:00'),
(3, 1, 0, NULL, NULL, '2025-12-15 08:30:00'),
(5, 5, 0, NULL, NULL, '2026-02-05 10:00:00'),
(14, 6, 0, NULL, NULL, '2026-02-14 12:00:00');

-- 公告数据
INSERT INTO notice (id, title, content, status, create_time) VALUES
(1, '系统上线公告', '基于微信小程序的外卖点餐系统正式上线！欢迎各位商家入驻，用户下单体验！', 1, '2025-12-01 08:00:00'),
(2, '春节配送时间调整通知', '春节期间（2月12日-2月17日），配送时间调整为10:00-20:00，请各位用户合理安排点餐时间。', 1, '2026-01-28 10:00:00'),
(3, '新商家入驻优惠活动', '即日起至3月底，新入驻商家可享受首月免佣金优惠政策，欢迎餐饮商家入驻！', 1, '2026-02-15 09:00:00'),
(4, '315消费者权益日特别活动', '为庆祝315消费者权益日，全场订单满50减10，活动时间3月15日-3月17日。', 1, '2026-03-14 08:00:00'),
(5, '系统升级维护通知', '系统将于3月20日凌晨2:00-4:00进行升级维护，届时服务将暂停，请提前知悉。', 0, '2026-03-18 15:00:00');

-- 轮播图表
DROP TABLE IF EXISTS banner;
CREATE TABLE banner (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  title VARCHAR(100) NOT NULL COMMENT '标题',
  image VARCHAR(500) NOT NULL COMMENT '图片地址',
  link_type TINYINT DEFAULT 0 COMMENT '跳转类型：0-不跳转，1-商家，2-菜品',
  link_id BIGINT DEFAULT NULL COMMENT '跳转目标ID（商家ID或菜品ID）',
  sort_order INT DEFAULT 0 COMMENT '排序（越小越靠前）',
  status TINYINT DEFAULT 1 COMMENT '状态：1-启用，0-禁用',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
  update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) COMMENT '轮播图';

INSERT INTO banner (id, title, image, link_type, link_id, sort_order, status, create_time) VALUES
(1, '新用户首单立减', '/uploads/banner1.jpg', 0, NULL, 1, 1, '2026-03-01 09:00:00'),
(2, '午间特惠套餐', '/uploads/banner2.jpg', 0, NULL, 2, 1, '2026-03-01 09:00:00'),
(3, '免配送费活动', '/uploads/banner3.jpg', 0, NULL, 3, 1, '2026-03-01 09:00:00');
