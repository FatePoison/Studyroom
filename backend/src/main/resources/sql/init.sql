-- ============================================
-- 智能课表与自习室推荐系统 - 数据库初始化脚本
-- 数据库名: yoyo_studyroom
-- ============================================

CREATE DATABASE IF NOT EXISTS yoyo_studyroom DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE yoyo_studyroom;

-- -------------------------------------------
-- 1. 用户表
-- -------------------------------------------
DROP TABLE IF EXISTS `user_preference`;
DROP TABLE IF EXISTS `check_in`;
DROP TABLE IF EXISTS `room_schedule`;
DROP TABLE IF EXISTS `course`;
DROP TABLE IF EXISTS `study_room`;
DROP TABLE IF EXISTS `user`;

CREATE TABLE `user` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
    `username` VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    `password` VARCHAR(255) NOT NULL COMMENT '密码(BCrypt加密)',
    `real_name` VARCHAR(50) DEFAULT NULL COMMENT '真实姓名',
    `student_id` VARCHAR(20) DEFAULT NULL COMMENT '学号',
    `email` VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
    `campus` VARCHAR(50) DEFAULT NULL COMMENT '所在校区',
    `avatar` VARCHAR(255) DEFAULT NULL COMMENT '头像URL',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- -------------------------------------------
-- 2. 课程表
-- -------------------------------------------
CREATE TABLE `course` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '课程ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `course_name` VARCHAR(100) NOT NULL COMMENT '课程名称',
    `teacher` VARCHAR(50) DEFAULT NULL COMMENT '授课教师',
    `location` VARCHAR(100) DEFAULT NULL COMMENT '上课地点',
    `day_of_week` TINYINT NOT NULL COMMENT '星期几(1-7)',
    `start_section` TINYINT NOT NULL COMMENT '开始节次',
    `end_section` TINYINT NOT NULL COMMENT '结束节次',
    `start_week` TINYINT DEFAULT 1 COMMENT '开始周次',
    `end_week` TINYINT DEFAULT 18 COMMENT '结束周次',
    `color` VARCHAR(20) DEFAULT NULL COMMENT '显示颜色',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (`user_id`) REFERENCES `user`(`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='课程表';

-- -------------------------------------------
-- 3. 教室/自习室表
-- -------------------------------------------
CREATE TABLE `study_room` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '自习室ID',
    `room_name` VARCHAR(100) NOT NULL COMMENT '教室名称',
    `building` VARCHAR(100) DEFAULT NULL COMMENT '所在建筑',
    `campus` VARCHAR(50) DEFAULT NULL COMMENT '所在校区',
    `floor` INT DEFAULT NULL COMMENT '楼层',
    `capacity` INT DEFAULT 50 COMMENT '容量',
    `has_ac` TINYINT(1) DEFAULT 0 COMMENT '是否有空调',
    `has_power` TINYINT(1) DEFAULT 0 COMMENT '是否有插座',
    `has_wifi` TINYINT(1) DEFAULT 0 COMMENT '是否有WiFi',
    `has_quiet_zone` TINYINT(1) DEFAULT 0 COMMENT '是否为安静区域',
    `latitude` DOUBLE DEFAULT NULL COMMENT '纬度',
    `longitude` DOUBLE DEFAULT NULL COMMENT '经度',
    `status` TINYINT DEFAULT 1 COMMENT '状态(1可用 0不可用)',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='自习室表';

-- -------------------------------------------
-- 4. 教室占用时间表
-- -------------------------------------------
CREATE TABLE `room_schedule` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '排课ID',
    `room_id` BIGINT NOT NULL COMMENT '教室ID',
    `day_of_week` TINYINT NOT NULL COMMENT '星期几(1-7)',
    `start_section` TINYINT NOT NULL COMMENT '开始节次',
    `end_section` TINYINT NOT NULL COMMENT '结束节次',
    `start_week` TINYINT DEFAULT 1 COMMENT '开始周次',
    `end_week` TINYINT DEFAULT 18 COMMENT '结束周次',
    `course_name` VARCHAR(100) DEFAULT NULL COMMENT '占用课程名',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    FOREIGN KEY (`room_id`) REFERENCES `study_room`(`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='教室排课表';

-- -------------------------------------------
-- 5. 签到/使用记录表
-- -------------------------------------------
CREATE TABLE `check_in` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '签到ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `room_id` BIGINT NOT NULL COMMENT '教室ID',
    `check_in_time` DATETIME NOT NULL COMMENT '签到时间',
    `check_out_time` DATETIME DEFAULT NULL COMMENT '签退时间',
    `duration` INT DEFAULT NULL COMMENT '学习时长(分钟)',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    FOREIGN KEY (`user_id`) REFERENCES `user`(`id`) ON DELETE CASCADE,
    FOREIGN KEY (`room_id`) REFERENCES `study_room`(`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='签到记录表';

-- -------------------------------------------
-- 6. 用户偏好表
-- -------------------------------------------
CREATE TABLE `user_preference` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '偏好ID',
    `user_id` BIGINT NOT NULL UNIQUE COMMENT '用户ID',
    `prefer_quiet` TINYINT(1) DEFAULT 1 COMMENT '偏好安静',
    `prefer_ac` TINYINT(1) DEFAULT 0 COMMENT '偏好空调',
    `prefer_power` TINYINT(1) DEFAULT 1 COMMENT '偏好插座',
    `max_distance` INT DEFAULT 1000 COMMENT '最大可接受距离(米)',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (`user_id`) REFERENCES `user`(`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户偏好表';

-- -------------------------------------------
-- 索引优化
-- -------------------------------------------
CREATE INDEX idx_course_user_id ON `course`(`user_id`);
CREATE INDEX idx_course_day ON `course`(`day_of_week`);
CREATE INDEX idx_room_schedule_room_id ON `room_schedule`(`room_id`);
CREATE INDEX idx_room_schedule_day ON `room_schedule`(`day_of_week`);
CREATE INDEX idx_check_in_user_id ON `check_in`(`user_id`);
CREATE INDEX idx_check_in_room_id ON `check_in`(`room_id`);
CREATE INDEX idx_check_in_time ON `check_in`(`check_in_time`);
CREATE INDEX idx_study_room_campus ON `study_room`(`campus`);
CREATE INDEX idx_study_room_status ON `study_room`(`status`);

-- -------------------------------------------
-- 插入测试数据
-- -------------------------------------------

-- 测试用户 (密码: 123456 的BCrypt加密)
INSERT INTO `user` (`username`, `password`, `real_name`, `student_id`, `email`, `campus`) VALUES
('zhangsan', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '张三', '2022001001', 'zhangsan@edu.cn', '主校区'),
('lisi', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '李四', '2022001002', 'lisi@edu.cn', '主校区');

-- 测试自习室数据
INSERT INTO `study_room` (`room_name`, `building`, `campus`, `floor`, `capacity`, `has_ac`, `has_power`, `has_wifi`, `has_quiet_zone`, `latitude`, `longitude`) VALUES
('A101', '教学楼A', '下沙校区', 1, 60, 1, 1, 1, 0, 30.3165, 120.3538),
('A201', '教学楼A', '下沙校区', 2, 50, 1, 1, 1, 1, 30.3165, 120.3538),
('A301', '教学楼A', '下沙校区', 3, 45, 1, 0, 1, 1, 30.3165, 120.3538),
('B102', '教学楼B', '下沙校区', 1, 80, 1, 1, 1, 0, 30.3158, 120.3550),
('B202', '教学楼B', '下沙校区', 2, 60, 0, 1, 1, 0, 30.3158, 120.3550),
('C101', '图书馆', '下沙校区', 1, 100, 1, 1, 1, 1, 30.3150, 120.3560),
('C201', '图书馆', '下沙校区', 2, 80, 1, 1, 1, 1, 30.3150, 120.3560),
('D101', '实验楼D', '下沙校区', 1, 40, 0, 1, 0, 0, 30.3172, 120.3525);

-- 测试教室排课数据
INSERT INTO `room_schedule` (`room_id`, `day_of_week`, `start_section`, `end_section`, `start_week`, `end_week`, `course_name`) VALUES
(1, 1, 1, 2, 1, 16, '高等数学'),
(1, 1, 3, 4, 1, 16, '线性代数'),
(1, 3, 1, 2, 1, 16, '大学物理'),
(2, 2, 1, 2, 1, 16, '数据结构'),
(2, 4, 5, 6, 1, 16, '操作系统'),
(4, 1, 1, 4, 1, 16, '程序设计'),
(4, 3, 5, 6, 1, 16, '计算机网络'),
(5, 5, 1, 2, 1, 16, '软件工程');

-- 测试课程数据 (张三的课程)
INSERT INTO `course` (`user_id`, `course_name`, `teacher`, `location`, `day_of_week`, `start_section`, `end_section`, `start_week`, `end_week`, `color`) VALUES
(1, '高等数学', '王教授', 'A101', 1, 1, 2, 1, 16, '#409EFF'),
(1, '数据结构', '李教授', 'B102', 2, 3, 4, 1, 16, '#67C23A'),
(1, '大学英语', '张教授', 'A201', 3, 1, 2, 1, 16, '#E6A23C'),
(1, '计算机网络', '刘教授', 'B202', 4, 5, 6, 1, 16, '#F56C6C'),
(1, '软件工程', '陈教授', 'C101', 5, 3, 4, 1, 16, '#909399');

-- 测试用户偏好
INSERT INTO `user_preference` (`user_id`, `prefer_quiet`, `prefer_ac`, `prefer_power`, `max_distance`) VALUES
(1, 1, 1, 1, 800),
(2, 0, 0, 1, 1500);

-- 测试签到记录
INSERT INTO `check_in` (`user_id`, `room_id`, `check_in_time`, `check_out_time`, `duration`) VALUES
(1, 6, '2026-03-10 09:00:00', '2026-03-10 11:30:00', 150),
(1, 7, '2026-03-11 14:00:00', '2026-03-11 17:00:00', 180),
(2, 6, '2026-03-10 13:00:00', '2026-03-10 16:00:00', 180);
