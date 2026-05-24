package myproject.common.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class DiscussTableSchemaInitializer implements CommandLineRunner {

	private final JdbcTemplate jdbcTemplate;

	@Override
	public void run(String... args) {
		ensureColumn("parent_id",
				"ALTER TABLE `discuss` ADD COLUMN `parent_id` bigint(20) NULL DEFAULT NULL COMMENT '父评论ID' AFTER `content`");
		ensureColumn("likes_count",
				"ALTER TABLE `discuss` ADD COLUMN `likes_count` int(11) NOT NULL DEFAULT 0 COMMENT '点赞数' AFTER `parent_id`");
		ensureColumn("create_time",
				"ALTER TABLE `discuss` ADD COLUMN `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间' AFTER `likes_count`");
		ensureColumn("picture",
				"ALTER TABLE `discuss` ADD COLUMN `picture` varchar(500) NULL DEFAULT NULL COMMENT '图片' AFTER `create_time`");
		ensureColumn("star",
				"ALTER TABLE `discuss` ADD COLUMN `star` varchar(50) NULL DEFAULT NULL COMMENT '星级' AFTER `picture`");
		ensureColumn("display",
				"ALTER TABLE `discuss` ADD COLUMN `display` varchar(32) NOT NULL DEFAULT 'true' COMMENT '是否显示' AFTER `star`");
		ensureColumn("video",
				"ALTER TABLE `discuss` ADD COLUMN `video` varchar(500) NULL DEFAULT NULL COMMENT '视频' AFTER `display`");
		ensureColumn("refuserid",
				"ALTER TABLE `discuss` ADD COLUMN `refuserid` bigint(20) NULL DEFAULT NULL COMMENT '被回复用户ID' AFTER `video`");

		jdbcTemplate.execute("UPDATE `discuss` SET `create_time` = `addtime` WHERE `create_time` IS NULL");
		jdbcTemplate.execute("UPDATE `discuss` SET `likes_count` = 0 WHERE `likes_count` IS NULL");
		jdbcTemplate.execute("UPDATE `discuss` SET `display` = 'true' WHERE `display` IS NULL OR `display` = ''");
	}

	private void ensureColumn(String columnName, String ddl) {
		Integer count = jdbcTemplate.queryForObject(
				"SELECT COUNT(*) FROM information_schema.COLUMNS " +
						"WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'discuss' AND COLUMN_NAME = ?",
				Integer.class,
				columnName);
		if (count != null && count > 0) {
			return;
		}

		log.warn("discuss table is missing {}, applying schema fix", columnName);
		jdbcTemplate.execute(ddl);
	}
}
