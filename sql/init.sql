-- ==========================================
-- 宿舍烘干机管理系统 - 数据库初始化脚本
-- ==========================================

-- 创建数据库
CREATE DATABASE IF NOT EXISTS dorm_dryer_management
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_general_ci;

USE dorm_dryer_management;

-- ==========================================
-- 1. 用户表 (user)
-- ==========================================
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    `username`    VARCHAR(50)  NOT NULL COMMENT '学号/工号（登录账号）',
    `password`    VARCHAR(100) NOT NULL COMMENT '密码（MD5加密）',
    `real_name`   VARCHAR(50)  DEFAULT NULL COMMENT '真实姓名',
    `phone`       VARCHAR(20)  DEFAULT NULL COMMENT '手机号码',
    `role`        VARCHAR(20)  NOT NULL DEFAULT 'student' COMMENT '角色：student=学生, admin=宿舍管理员, super_admin=系统管理员',
    `dormitory`   VARCHAR(50)  DEFAULT NULL COMMENT '宿舍楼号',
    `room`        VARCHAR(20)  DEFAULT NULL COMMENT '房间号',
    `create_time` DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- ==========================================
-- 2. 烘干机设备表 (dryer)
-- ==========================================
DROP TABLE IF EXISTS `dryer`;
CREATE TABLE `dryer` (
    `id`            BIGINT      NOT NULL AUTO_INCREMENT COMMENT '设备ID',
    `dryer_no`      VARCHAR(50) NOT NULL COMMENT '设备编号（如DR-001）',
    `location`      VARCHAR(100) DEFAULT NULL COMMENT '设备位置（如：1号宿舍楼1层）',
    `status`        TINYINT      DEFAULT 0 COMMENT '设备状态：0=空闲, 1=使用中, 2=已预约, 3=故障',
    `brand`         VARCHAR(50)  DEFAULT NULL COMMENT '品牌',
    `model`         VARCHAR(50)  DEFAULT NULL COMMENT '型号',
    `purchase_date` DATE         DEFAULT NULL COMMENT '购买日期',
    `description`   VARCHAR(200) DEFAULT NULL COMMENT '设备描述',
    `create_time`   DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_dryer_no` (`dryer_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='烘干机设备表';

-- ==========================================
-- 3. 订单表 (order)
-- ==========================================
DROP TABLE IF EXISTS `order`;
CREATE TABLE `order` (
    `id`          BIGINT         NOT NULL AUTO_INCREMENT COMMENT '订单ID',
    `order_no`    VARCHAR(50)    NOT NULL COMMENT '订单编号（唯一）',
    `user_id`     BIGINT         NOT NULL COMMENT '用户ID',
    `dryer_id`    BIGINT         NOT NULL COMMENT '设备ID',
    `start_time`  DATETIME       DEFAULT NULL COMMENT '开始时间',
    `end_time`    DATETIME       DEFAULT NULL COMMENT '结束时间',
    `duration`    INT            DEFAULT 0 COMMENT '烘干时长（分钟）',
    `amount`      DECIMAL(10,2)  DEFAULT 0.00 COMMENT '金额（元）',
    `status`      TINYINT        DEFAULT 0 COMMENT '订单状态：0=待支付, 1=已支付(使用中), 2=已完成, 3=已取消',
    `create_time` DATETIME       DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_order_no` (`order_no`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_dryer_id` (`dryer_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单表';

-- ==========================================
-- 4. 预约表 (reservation)
-- ==========================================
DROP TABLE IF EXISTS `reservation`;
CREATE TABLE `reservation` (
    `id`           BIGINT      NOT NULL AUTO_INCREMENT COMMENT '预约ID',
    `user_id`      BIGINT      NOT NULL COMMENT '用户ID',
    `dryer_id`     BIGINT      NOT NULL COMMENT '设备ID',
    `reserve_time` DATETIME    NOT NULL COMMENT '预约时间',
    `status`       TINYINT     DEFAULT 0 COMMENT '预约状态：0=待使用, 1=已完成, 2=已取消',
    `create_time`  DATETIME    DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_dryer_id` (`dryer_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='预约表';

-- ==========================================
-- 5. 故障报修表 (fault_report)
-- ==========================================
DROP TABLE IF EXISTS `fault_report`;
CREATE TABLE `fault_report` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '报修ID',
    `user_id`     BIGINT       NOT NULL COMMENT '报修用户ID',
    `dryer_id`    BIGINT       NOT NULL COMMENT '设备ID',
    `description` VARCHAR(500) NOT NULL COMMENT '故障描述',
    `status`      TINYINT      DEFAULT 0 COMMENT '处理状态：0=待处理, 1=处理中, 2=已解决',
    `create_time` DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '报修时间',
    `update_time` DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_dryer_id` (`dryer_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='故障报修表';

-- ==========================================
-- 测试数据
-- ==========================================

-- 密码说明：所有测试账号密码均为 123456
-- MD5('123456') = e10adc3949ba59abbe56e057f20f883e

-- 测试用户（密码：123456 的 MD5值）
INSERT INTO `user` (`username`, `password`, `real_name`, `phone`, `role`, `dormitory`, `room`) VALUES
('2021001',  'e10adc3949ba59abbe56e057f20f883e', '张三', '13800001111', 'student',      '1号宿舍楼', '101'),
('2021002',  'e10adc3949ba59abbe56e057f20f883e', '李四', '13800002222', 'student',      '2号宿舍楼', '202'),
('admin001', 'e10adc3949ba59abbe56e057f20f883e', '王管理员', '13800003333', 'admin',        '1号宿舍楼', '管理室'),
('super001', 'e10adc3949ba59abbe56e057f20f883e', '赵超级', '13800004444', 'super_admin',  '信息中心', '301');

-- 测试烘干机设备
INSERT INTO `dryer` (`dryer_no`, `location`, `status`, `brand`, `model`, `purchase_date`, `description`) VALUES
('DR-001', '1号宿舍楼1层洗衣房', 0, '海尔', 'GDZ10-977', '2024-01-15', '10公斤大容量烘干机'),
('DR-002', '1号宿舍楼1层洗衣房', 1, '美的', 'MH100-H1W', '2024-02-20', '热泵式节能烘干机'),
('DR-003', '2号宿舍楼1层洗衣房', 0, '小天鹅', 'TH100-H36WT', '2024-03-10', '智能烘干机'),
('DR-004', '2号宿舍楼2层洗衣房', 2, '海尔', 'GDZ10-977', '2024-04-05', '10公斤大容量烘干机'),
('DR-005', '3号宿舍楼1层洗衣房', 0, '松下', 'NH-6010P', '2024-05-12', '6公斤小型烘干机');

-- 测试订单
INSERT INTO `order` (`order_no`, `user_id`, `dryer_id`, `start_time`, `end_time`, `duration`, `amount`, `status`) VALUES
('ORD20240501001', 1, 1, '2024-05-01 10:00:00', '2024-05-01 10:30:00', 30, 0.50, 2),
('ORD20240502001', 1, 2, '2024-05-02 14:00:00', '2024-05-02 15:00:00', 60, 1.00, 2),
('ORD20240503001', 2, 2, '2024-05-03 09:00:00', '2024-05-03 09:30:00', 30, 0.50, 1);

-- 测试预约
INSERT INTO `reservation` (`user_id`, `dryer_id`, `reserve_time`, `status`) VALUES
(1, 3, '2024-05-04 16:00:00', 0),
(2, 1, '2024-05-05 18:00:00', 0);

-- 测试故障报修
INSERT INTO `fault_report` (`user_id`, `dryer_id`, `description`, `status`) VALUES
(1, 5, '烘干机启动后噪音很大，无法正常烘干，请尽快维修！', 0);
