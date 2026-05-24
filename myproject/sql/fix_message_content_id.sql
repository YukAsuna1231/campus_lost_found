ALTER TABLE `message`
ADD COLUMN `content_id` bigint(20) NULL DEFAULT NULL COMMENT 'message content id' AFTER `content_type`;
