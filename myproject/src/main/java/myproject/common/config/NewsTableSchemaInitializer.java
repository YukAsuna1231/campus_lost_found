package myproject.common.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class NewsTableSchemaInitializer implements CommandLineRunner {

	private final JdbcTemplate jdbcTemplate;

	@Override
	public void run(String... args) {
		ensureColumn("adminid",
				"ALTER TABLE `news` ADD COLUMN `adminid` bigint(20) NULL DEFAULT NULL COMMENT '发布管理员ID' AFTER `content`");
		ensureColumn("adminusername",
				"ALTER TABLE `news` ADD COLUMN `adminusername` varchar(100) NULL DEFAULT NULL COMMENT '发布管理员用户名' AFTER `adminid`");
	}

	private void ensureColumn(String columnName, String ddl) {
		Integer count = jdbcTemplate.queryForObject(
				"SELECT COUNT(*) FROM information_schema.COLUMNS " +
						"WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'news' AND COLUMN_NAME = ?",
				Integer.class,
				columnName);
		if (count != null && count > 0) {
			return;
		}

		log.warn("news table is missing {}, applying schema fix", columnName);
		jdbcTemplate.execute(ddl);
	}
}
