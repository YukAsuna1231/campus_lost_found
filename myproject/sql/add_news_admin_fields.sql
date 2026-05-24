ALTER TABLE `news`
ADD COLUMN `adminid` bigint(20) NULL DEFAULT NULL COMMENT '发布管理员ID' AFTER `content`,
ADD COLUMN `adminusername` varchar(100) NULL DEFAULT NULL COMMENT '发布管理员用户名' AFTER `adminid`;

UPDATE `news`
SET `adminid` = 1,
    `adminusername` = 'admin'
WHERE `adminid` IS NULL AND `adminusername` IS NULL;
