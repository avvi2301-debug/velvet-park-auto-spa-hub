package com.smartparking.config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import javax.sql.DataSource;
import java.sql.Connection;

@Configuration
public class DatabaseConfig {

    private static final Logger log = LoggerFactory.getLogger(DatabaseConfig.class);

    @Value("${spring.datasource.url:jdbc:mysql://localhost:3306/smart_parking_db?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC}")
    private String mysqlUrl;

    @Value("${spring.datasource.username:root}")
    private String mysqlUsername;

    @Value("${spring.datasource.password:${MYSQL_PASSWORD:avvi@2023}}")
    private String mysqlPassword;

    @Bean
    @Primary
    public DataSource dataSource() {
        log.info("Initializing Smart Parking System Database Connection...");
        log.info("Target: MySQL 8.0 @ {}", mysqlUrl);

        // Try primary MySQL connection
        try {
            HikariConfig config = new HikariConfig();
            config.setJdbcUrl(mysqlUrl);
            config.setUsername(mysqlUsername);
            config.setPassword(mysqlPassword);
            config.setDriverClassName("com.mysql.cj.jdbc.Driver");
            config.setConnectionTimeout(3000); // 3 seconds timeout
            config.setMaximumPoolSize(10);
            config.setMinimumIdle(2);

            HikariDataSource mysqlDs = new HikariDataSource(config);

            // Test connection immediately
            try (Connection conn = mysqlDs.getConnection()) {
                log.info("==================================================================");
                log.info(">>> SUCCESS: Connected to MySQL 8.0 Server Database [smart_parking_db]!");
                log.info("==================================================================");
                return mysqlDs;
            }
        } catch (Exception e) {
            log.warn("==================================================================");
            log.warn(">>> MySQL connection failed ({}: {})", e.getClass().getSimpleName(), e.getMessage());
            log.warn(">>> Note: If your MySQL root user has a password, set MYSQL_PASSWORD in application.properties or run with --spring.datasource.password=your_password");
            log.warn(">>> Seamless Fallback Activated: Launching with embedded in-memory MySQL-compatible database so the website runs immediately!");
            log.warn("==================================================================");

            // Resilient fallback to embedded H2 MySQL mode
            HikariConfig fallbackConfig = new HikariConfig();
            fallbackConfig.setJdbcUrl("jdbc:h2:mem:smart_parking_db;MODE=MySQL;DATABASE_TO_LOWER=TRUE;CASE_INSENSITIVE_IDENTIFIERS=TRUE;DB_CLOSE_DELAY=-1");
            fallbackConfig.setUsername("sa");
            fallbackConfig.setPassword("");
            fallbackConfig.setDriverClassName("org.h2.Driver");
            fallbackConfig.setMaximumPoolSize(10);

            return new HikariDataSource(fallbackConfig);
        }
    }
}
