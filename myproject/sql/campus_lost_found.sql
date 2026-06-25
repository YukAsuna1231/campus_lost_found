/*
 Navicat Premium Dump SQL

 Source Server         : mysql
 Source Server Type    : MySQL
 Source Server Version : 50726 (5.7.26)
 Source Host           : localhost:3306
 Source Schema         : campus_lost_found

 Target Server Type    : MySQL
 Target Server Version : 50726 (5.7.26)
 File Encoding         : 65001

 Date: 22/03/2026 01:52:12
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for aboutus
-- ----------------------------
DROP TABLE IF EXISTS `aboutus`;
CREATE TABLE `aboutus`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `title` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '标题',
  `subtitle` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '副标题',
  `content` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '内容',
  `picture1` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '图片1',
  `picture2` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '图片2',
  `picture3` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '图片3',
  `addtime` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '关于我们' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of aboutus
-- ----------------------------
INSERT INTO `aboutus` VALUES (1, '关于我们', 'ABOUT US', '校园失物招领平台致力于帮助师生快速发布失物求助、招领信息和认领申请，构建完整的校园服务闭环。', NULL, NULL, NULL, '2026-03-21 22:07:17');

-- ----------------------------
-- Table structure for admin
-- ----------------------------
DROP TABLE IF EXISTS `admin`;
CREATE TABLE `admin`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `username` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '登录账号',
  `password` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '密码',
  `name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '姓名',
  `gender` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '性别',
  `phone` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '手机号',
  `avatarurl` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '头像',
  `email` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '邮箱',
  `role` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT 'ADMIN' COMMENT '角色',
  `addtime` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_admin_username`(`username`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '后台管理员 ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of admin
-- ----------------------------
INSERT INTO `admin` VALUES (1, 'admin', '431114525292dea33408a3fc8ac22474ff6236861e9a4f4125c0cd8a34b92a8a', '管理员', '男', '13800138000', NULL, 'admin@campus.com', 'ADMIN', '2026-03-21 22:07:16');

-- ----------------------------
-- Table structure for claim_application
-- ----------------------------
DROP TABLE IF EXISTS `claim_application`;
CREATE TABLE `claim_application`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `found_item_id` bigint(20) NOT NULL COMMENT '招领物品ID',
  `found_item_title` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '招领标题冗余',
  `userid` bigint(20) NOT NULL COMMENT '申请人ID',
  `username` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '申请人',
  `contact_information` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '联系方式',
  `claim_reason` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '认领依据',
  `qualification_note` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '资格补充说明',
  `status` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT 'PENDING_REVIEW' COMMENT '状态,
  `review_reply` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '审核回复',
  `reviewer_id` bigint(20) NULL DEFAULT NULL COMMENT '审核人ID',
  `reviewer_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '审核人',
  `addtime` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updatetime` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_claim_application_found_item_id`(`found_item_id`) USING BTREE,
  INDEX `idx_claim_application_userid`(`userid`) USING BTREE,
  INDEX `idx_claim_application_status`(`status`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2035403786955464706 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '认领申请' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of claim_application
-- ----------------------------
INSERT INTO `claim_application` VALUES (1, 1, '在食堂拾到校园卡', 1001, '张三', '13800138001', '校园卡是我的，卡号尾号和学院信息都能对应。', '可现场出示学生证核验。',, 'PENDING_REVIEW', NULL, NULL, NULL, '2026-03-21 22:07:17', '2026-03-21 22:07:17');
INSERT INTO `claim_application` VALUES (2035403786955464705, 1, NULL, 2035387329194426370, '111', '13800138003', '有我的名字', NULL, 'PENDING_REVIEW', NULL, NULL, NULL, '2026-03-22 01:10:53', '2026-03-22 01:10:53');

-- ----------------------------
-- Table structure for claimtheitem
-- ----------------------------
DROP TABLE IF EXISTS `claimtheitem`;
CREATE TABLE `claimtheitem`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `name` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '物品名称',
  `userid` bigint(20) NULL DEFAULT NULL COMMENT '认领人id',
  `username` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '认领人',
  `shenhe` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '审核状态',
  `shenheid` bigint(20) NULL DEFAULT NULL COMMENT '物品id',
  `reasonforclaim` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '认领原因',
  `adduserid` bigint(20) NULL DEFAULT NULL COMMENT '审核人id',
  `addusername` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '审核人',
  `shenhehuifu` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '审核回复',
  `contactinformation` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '联系方式',
  `addtime` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '旧代码兼容认领申请表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of claimtheitem
-- ----------------------------

-- ----------------------------
-- Table structure for config
-- ----------------------------
DROP TABLE IF EXISTS `config`;
CREATE TABLE `config`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '配置名称',
  `value` varchar(1500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '配置值',
  `addtime` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 4 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '系统配置' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of config
-- ----------------------------
INSERT INTO `config` VALUES (1, 'banner1', 'api/upload/banner1.jpg', '2026-03-21 22:07:17');
INSERT INTO `config` VALUES (2, 'banner2', 'api/upload/banner2.jpg', '2026-03-21 22:07:17');
INSERT INTO `config` VALUES (3, 'banner3', 'api/upload/banner3.jpg', '2026-03-21 22:07:17');

-- ----------------------------
-- Table structure for discuss
-- ----------------------------
DROP TABLE IF EXISTS `discuss`;
CREATE TABLE `discuss`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `addtime` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `refid` bigint(20) NOT NULL COMMENT '关联id',
  `userid` bigint(20) NOT NULL COMMENT '用户id',
  `avatarurl` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '头像',
  `nickname` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '用户名',
  `content` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '评论内容',
  `parent_id` bigint(20) NULL DEFAULT NULL COMMENT '父评论ID',
  `likes_count` int(11) NOT NULL DEFAULT 0 COMMENT '点赞数',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `picture` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '图片',
  `star` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '星级',
  `display` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT 'true' COMMENT '是否显示',
  `video` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '视频',
  `refuserid` bigint(20) NULL DEFAULT NULL COMMENT '被回复用户ID',
  `reply` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '回复内容',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '评论表 ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of discuss
-- ----------------------------

-- ----------------------------
-- Table structure for found_item
-- ----------------------------
DROP TABLE IF EXISTS `found_item`;
CREATE TABLE `found_item`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `title` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '招领标题',
  `item_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '物品名称',
  `item_category` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '物品类型',
  `pickup_location` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '拾取地点',
  `pickup_time` datetime NULL DEFAULT NULL COMMENT '拾取时间',
  `claim_location` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '认领地点',
  `contact_information` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '联系方式',
  `detail_description` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '详细说明',
  `claim_requirement` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '认领要求',
  `photo` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '封面图',
  `photos` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '图集JSON',
  `status` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT 'PENDING_REVIEW' COMMENT '状态,
  `review_reply` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '审核回复',
  `reviewer_id` bigint(20) NULL DEFAULT NULL COMMENT '审核人ID',
  `reviewer_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '审核人',
  `userid` bigint(20) NOT NULL COMMENT '发布人ID',
  `username` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '发布人',
  `claimed_by_userid` bigint(20) NULL DEFAULT NULL COMMENT '最终认领人ID',
  `claimed_by_username` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '最终认领人',
    `claimed_time` datetime NULL DEFAULT NULL COMMENT '认领完成时间',
    `addtime` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updatetime` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `details` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '招领说明',
    `is_top` tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否置顶 1置顶 0普通',
    PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_found_item_userid`(`userid`) USING BTREE,
  INDEX `idx_found_item_status`(`status`) USING BTREE,
  INDEX `idx_found_item_item_category`(`item_category`) USING BTREE,
  INDEX `idx_found_item_pickup_time`(`pickup_time`) USING BTREE,
  INDEX `idx_found_item_pickup_location`(`pickup_location`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 3 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '招领发布' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of found_item
-- ----------------------------
  INSERT INTO `found_item` VALUES (1, '在食堂拾到校园卡', '校园卡, '证件卡类', '第一食堂二楼', '2026-03-20 12:10:00', '宿舍楼下值班室, '13800138003', '卡面姓名清晰可见，为保护隐私未公开。', '需提供学号和学院信息核对', 'api/upload/found_card.jpg', '[]', 'DISPLAYING', NULL, NULL, NULL, 1003, '王五', NULL, NULL, NULL, '2026-03-21 22:07:17', '2026-03-21 22:07:17', NULL, 0);
  INSERT INTO `found_item` VALUES (2, '在操场拾到白色耳机', '蓝牙耳机', '数码配件', '东操场看台, '2026-03-20 18:20:00', '保卫处, '13800138003', '白色蓝牙耳机，盒盖有轻微划痕。', '需说明连接名称或购买细节', 'api/upload/found_earphone.jpg', '[]', 'PENDING_REVIEW', NULL, NULL, NULL, 1003, '王五', NULL, NULL, NULL, '2026-03-21 22:07:17', '2026-03-21 22:07:17', NULL, 0);
  INSERT INTO `found_item` VALUES (3, '在图书馆捡到黑色水杯', '黑色保温杯, '生活用品', '图书馆三楼自习区', '2026-03-22 09:15:00', '一食堂服务台, '13800138111', '杯身有白色贴纸，内侧有轻微划痕', '需描述杯盖颜色与品牌细节', 'api/upload/found_cup.jpg', '[]', 'DISPLAYING', NULL, NULL, NULL, 1003, '王五', NULL, NULL, NULL, '2026-03-22 20:30:00', '2026-03-22 20:30:00', '失主可先电话联系确认细节', 0);
  INSERT INTO `found_item` VALUES (4, '在教学楼捡到一串钥匙, '银色钥匙串', '钥匙门禁', '二号教学楼04教室', '2026-03-22 11:40:00', '二号教学楼值班室, '13800138112', '钥匙串上挂有蓝色卡通挂件', '需说明钥匙数量和挂件样式', 'api/upload/found_keys.jpg', '[]', 'DISPLAYING', NULL, NULL, NULL, 1004, '赵六', NULL, NULL, NULL, '2026-03-22 20:35:00', '2026-03-22 20:35:00', '已交到值班室，可现场认领', 0);
  INSERT INTO `found_item` VALUES (5, '在操场看台捡到校园卡', '校园卡, '证件卡类', '东操场看台第二排', '2026-03-22 17:20:00', '保卫处窗口, '13800138113', '卡面有透明卡套', '需核对姓名和学院信息', 'api/upload/found_campus_card.jpg', '[]', 'DISPLAYING', NULL, NULL, NULL, 1005, '孙七', NULL, NULL, NULL, '2026-03-22 20:40:00', '2026-03-22 20:40:00', '建议失主携带学生证前往认领', 0);

-- ----------------------------
-- Table structure for image_content
-- ----------------------------
DROP TABLE IF EXISTS `image_content`;
CREATE TABLE `image_content`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `url` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '图片地址',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '图片内容表 ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of image_content
-- ----------------------------

-- ----------------------------
-- Table structure for lost_item
-- ----------------------------
DROP TABLE IF EXISTS `lost_item`;
CREATE TABLE `lost_item`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `title` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '失物标题',
  `item_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '物品名称',
  `item_category` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '物品类型',
  `lost_location` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '丢失地点',
  `lost_time` datetime NULL DEFAULT NULL COMMENT '丢失时间',
  `contact_information` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '联系方式',
  `feature_description` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '关键特征',
  `detail_description` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '详细说明',
  `reward_description` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '酬谢说明',
  `photo` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '封面图',
  `photos` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '图集JSON',
  `status` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT 'PENDING_REVIEW' COMMENT '状态,
  `review_reply` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '审核回复',
  `reviewer_id` bigint(20) NULL DEFAULT NULL COMMENT '审核人ID',
  `reviewer_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '审核人',
  `userid` bigint(20) NOT NULL COMMENT '发布人ID',
  `username` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '发布人',
  `addtime` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updatetime` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_lost_item_userid`(`userid`) USING BTREE,
  INDEX `idx_lost_item_status`(`status`) USING BTREE,
  INDEX `idx_lost_item_item_category`(`item_category`) USING BTREE,
  INDEX `idx_lost_item_lost_time`(`lost_time`) USING BTREE,
  INDEX `idx_lost_item_lost_location`(`lost_location`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 3 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '失物求助' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of lost_item
-- ----------------------------
INSERT INTO `lost_item` VALUES (1, '寻找黑色钱包', '黑色钱包', '钱包证件', '图书馆一楼自习区', '2026-03-18 14:30:00', '13800138001', '钱包内有身份证、银行卡', '下午离开座位后发现钱包丢失，希望拾到者联系我。', '可酬谢', 'api/upload/lost_wallet.jpg', '[]', 'DISPLAYING', NULL, NULL, NULL, 1001, '张三', '2026-03-21 22:07:17', '2026-03-21 22:07:17');
INSERT INTO `lost_item` VALUES (2, '寻找蓝色书包', '蓝色双肩书包', '书包', '三号教学楼',, '2026-03-19 10:00:00', '13800138002', '包内有高数书和耳机', '期中周复习资料都在包里。', '无', 'api/upload/lost_bag.jpg', '[]', 'PENDING_REVIEW', NULL, NULL, NULL, 1002, '李四', '2026-03-21 22:07:17', '2026-03-21 22:07:17');

-- ----------------------------
-- Table structure for lostpropertyinformation
-- ----------------------------
DROP TABLE IF EXISTS `lostpropertyinformation`;
CREATE TABLE `lostpropertyinformation`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `itemType` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT 'lost/found',
  `name` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '名称',
  `profile` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '简介',
  `details` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '详情',
  `photo` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '图片',
  `photos` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '轮播图',
  `claimplace` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '认领地点',
  `contactinformation` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '联系方式',
  `state` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '状态,
  `business_type` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '新流程业务类型',
  `business_status` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '新流程业务状态',
  `pickupthetime` timestamp NULL DEFAULT NULL COMMENT '拾到时间',
  `pickuplocation` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '拾到地点',
  `userid` bigint(20) NULL DEFAULT NULL COMMENT '用户id',
  `username` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '用户',
  `addtime` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '旧代码兼容失物信息总表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of lostpropertyinformation
-- ----------------------------

-- ----------------------------
-- Table structure for message
-- ----------------------------
DROP TABLE IF EXISTS `message`;
CREATE TABLE `message`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `from_id` bigint(20) NOT NULL COMMENT '发送方ID',
  `to_id` bigint(20) NOT NULL COMMENT '接收方ID',
  `type` tinyint(4) NOT NULL DEFAULT 0 COMMENT '消息类型 0私聊 1系统',
  `content_type` tinyint(4) NOT NULL DEFAULT 0 COMMENT '内容类型 0文本 1图片 2文件',
  `content` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '消息内容',
  `username` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '发送方用户名',
  `avatarurl` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '发送方头像',
  `is_read` tinyint(4) NOT NULL DEFAULT 0 COMMENT '是否已读',
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '发送时间',
  `update_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_message_from_id`(`from_id`) USING BTREE,
  INDEX `idx_message_to_id`(`to_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '站内消息' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of message
-- ----------------------------

-- ----------------------------
-- Table structure for news
-- ----------------------------
DROP TABLE IF EXISTS `news`;
CREATE TABLE `news`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `title` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '标题',
  `introduction` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '简介',
  `picture` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '图片',
  `content` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '内容',
  `addtime` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '公告信息' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of news
-- ----------------------------
INSERT INTO `news` VALUES (1, '平台上线通知', '校园失物招领平台正式上线', NULL, '平台现已支持失物求助、招领发布、认领审核、数据看板等功能。', '2026-03-21 22:07:17');

-- ----------------------------
-- Table structure for postcategories
-- ----------------------------
DROP TABLE IF EXISTS `postcategories`;
CREATE TABLE `postcategories`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '分类名称',
  `sort_no` int(11) NOT NULL DEFAULT 0 COMMENT '排序号',
  `addtime` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 4 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '论坛分类' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of postcategories
-- ----------------------------
INSERT INTO `postcategories` VALUES (1, '失物交流', 1, '2026-03-21 22:07:17');
INSERT INTO `postcategories` VALUES (2, '招领经验', 2, '2026-03-21 22:07:17');
INSERT INTO `postcategories` VALUES (3, '校园互助', 3, '2026-03-21 22:07:17');

-- ----------------------------
-- Table structure for posts
-- ----------------------------
DROP TABLE IF EXISTS `posts`;
CREATE TABLE `posts`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `category_id` bigint(20) NULL DEFAULT NULL COMMENT '分类ID',
  `title` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '标题',
  `content` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '内容',
  `picture` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '封面图',
  `userid` bigint(20) NOT NULL COMMENT '发布用户ID',
  `username` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '发布用户',
  `status` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT 'NORMAL' COMMENT '状态,
  `view_count` int(11) NOT NULL DEFAULT 0 COMMENT '浏览数',
  `like_count` int(11) NOT NULL DEFAULT 0 COMMENT '点赞数',
  `addtime` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_posts_category_id`(`category_id`) USING BTREE,
  INDEX `idx_posts_userid`(`userid`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '论坛帖子' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of posts
-- ----------------------------

-- ----------------------------
-- Table structure for storeup
-- ----------------------------
DROP TABLE IF EXISTS `storeup`;
CREATE TABLE `storeup`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `userid` bigint(20) NOT NULL COMMENT '用户ID',
  `refid` bigint(20) NOT NULL COMMENT '关联业务ID',
  `tablename` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '业务表名',
  `name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '名称',
  `picture` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '图片',
  `type` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '收藏' COMMENT '类型',
  `addtime` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_storeup_userid`(`userid`) USING BTREE,
  INDEX `idx_storeup_refid`(`refid`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '收藏记录' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of storeup
-- ----------------------------

-- ----------------------------
-- Table structure for sys_attachment
-- ----------------------------
DROP TABLE IF EXISTS `sys_attachment`;
CREATE TABLE `sys_attachment`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '文件名',
  `url` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '文件地址',
  `type` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '文件类型',
  `size` bigint(20) NULL DEFAULT NULL COMMENT '文件大小',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2035392795320414211 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '附件表 ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_attachment
-- ----------------------------
INSERT INTO `sys_attachment` VALUES (2035392795320414210, '2mdURwWfg-0-469641346d564d1e9a72e29fd60f4729.jpg', 'api/upload/2mdURwWfg-0-469641346d564d1e9a72e29fd60f4729_1632.jpg', NULL, 103134, '2026-03-22 00:27:12');

-- ----------------------------
-- Table structure for text_content
-- ----------------------------
DROP TABLE IF EXISTS `text_content`;
CREATE TABLE `text_content`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `content` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '文本内容',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '文本内容表 ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of text_content
-- ----------------------------

-- ----------------------------
-- Table structure for user
-- ----------------------------
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `username` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '用户账号',
  `password` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '密码',
  `role` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '3' COMMENT '角色',
  `name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '姓名',
  `avatarurl` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '头像',
  `phone` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '手机号',
  `email` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '邮箱',
  `addtime` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '新增时间',
  `money` decimal(10, 2) NOT NULL DEFAULT 0.00 COMMENT '余额',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '旧代码兼容用户表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of user
-- ----------------------------

-- ----------------------------
-- Table structure for users
-- ----------------------------
DROP TABLE IF EXISTS `users`;
CREATE TABLE `users`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `username` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '登录账号',
  `password` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '密码',
  `name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '姓名',
  `gender` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '性别',
  `phone` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '手机号',
  `avatarurl` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '头像',
  `email` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '邮箱',
  `student_no` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '学号',
  `identity_type` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT 'STUDENT' COMMENT '身份类型',
  `status` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT 'NORMAL' COMMENT '账号状态',
  `addtime` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `role` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '用户类型',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_users_username`(`username`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2035387329194426371 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '普通用户 ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of users
-- ----------------------------
INSERT INTO `users` VALUES (1001, 'user001', '123456', '张三', '男', '13800138001', NULL, 'user001@school.edu', '20230001', 'STUDENT', 'NORMAL', '2026-03-21 22:07:17', '用户');
INSERT INTO `users` VALUES (1002, 'user002', '123456', '李四', '男', '13800138002', NULL, 'user002@school.edu', '20230002', 'STUDENT', 'NORMAL', '2026-03-21 22:07:17', '用户');
INSERT INTO `users` VALUES (1003, 'user003', '123456', '王五', '男', '13800138003', NULL, 'user003@school.edu', '20230003', 'STUDENT', 'NORMAL', '2026-03-21 22:07:17', '用户');
INSERT INTO `users` VALUES (2035387329194426370, '111', '54d2eb3228a929c9ff3447fb5679018a7299eeb94be963f1f74f7493812aae6d', '111', NULL, '19812311231', 'api/upload/2mdURwWfg-0-469641346d564d1e9a72e29fd60f4729_1632.jpg', '111@11111', NULL, 'STUDENT', 'NORMAL', '2026-03-22 00:05:29', '10');

-- ----------------------------
-- View structure for v_dashboard_stats
-- ----------------------------
DROP VIEW IF EXISTS `v_dashboard_stats`;
CREATE ALGORITHM = UNDEFINED SQL SECURITY DEFINER VIEW `v_dashboard_stats` AS select ((select count(0) from `lost_item` where (yearweek(`lost_item`.`addtime`,1) = yearweek(now(),1))) + (select count(0) from `found_item` where (yearweek(`found_item`.`addtime`,1) = yearweek(now(),1)))) AS `week_publish_count`,(select count(0) from `found_item` where (`found_item`.`status` = 'DISPLAYING')) AS `pending_claim_count`,(select count(0) from `lost_item` where (`lost_item`.`status` = 'COMPLETED')) AS `completed_lost_count`,(select count(0) from `claim_application` where (`claim_application`.`status` = 'APPROVED')) AS `approved_claim_count`,(select round((ifnull(((select count(0) from `lost_item` where (`lost_item`.`status` = 'COMPLETED')) / nullif((select count(0) from `lost_item`),0)),0) * 100),2)) AS `recovery_rate`,(select round((ifnull(((select count(0) from `claim_application` where (`claim_application`.`status` = 'APPROVED')) / nullif((select count(0) from `claim_application`),0)),0) * 100),2)) AS `claim_approval_rate`;

SET FOREIGN_KEY_CHECKS = 1;

