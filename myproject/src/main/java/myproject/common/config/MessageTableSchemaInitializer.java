package myproject.common.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class MessageTableSchemaInitializer implements CommandLineRunner {

	private final JdbcTemplate jdbcTemplate;

	@Override
	public void run(String... args) {
		Integer contentIdCount = jdbcTemplate.queryForObject(
				"SELECT COUNT(*) FROM information_schema.COLUMNS " +
						"WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'message' AND COLUMN_NAME = 'content_id'",
				Integer.class);
		if (contentIdCount != null && contentIdCount > 0) {
			return;
		}

		log.warn("message table is missing content_id, applying schema fix");
		jdbcTemplate.execute(
				"ALTER TABLE `message` ADD COLUMN `content_id` bigint(20) NULL DEFAULT NULL COMMENT 'message content id' AFTER `content_type`");
	}
}
