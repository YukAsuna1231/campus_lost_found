ALTER TABLE `claim_application`
ADD COLUMN `identity_card` varchar(32) NULL DEFAULT NULL COMMENT '申请人身份证号' AFTER `username`;
