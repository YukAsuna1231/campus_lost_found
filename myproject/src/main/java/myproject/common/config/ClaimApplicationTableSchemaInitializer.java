package myproject.common.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class ClaimApplicationTableSchemaInitializer implements CommandLineRunner {

    private final JdbcTemplate jdbcTemplate;

    @Override
    public void run(String... args) {
        ensureColumn("identity_card",
                "ALTER TABLE `claim_application` ADD COLUMN `identity_card` varchar(32) NULL DEFAULT NULL COMMENT '申请人身份证号' AFTER `username`");
    }

    private void ensureColumn(String columnName, String ddl) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM information_schema.COLUMNS " +
                        "WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'claim_application' AND COLUMN_NAME = ?",
                Integer.class,
                columnName);
        if (count != null && count > 0) {
            return;
        }

        log.warn("claim_application table is missing {}, applying schema fix", columnName);
        jdbcTemplate.execute(ddl);
    }
}
