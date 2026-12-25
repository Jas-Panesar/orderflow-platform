package com.jaskarn.orderflow.orders;

import jakarta.annotation.PostConstruct;
import java.sql.DriverManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.DependsOn;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "orderflow.database.bootstrap.enabled", havingValue = "true")
@DependsOn("flywayInitializer")
public class DatabaseBootstrap {
    private static final Logger log = LoggerFactory.getLogger(DatabaseBootstrap.class);
    private final String adminUrl;
    private final String username;
    private final String password;

    public DatabaseBootstrap(@Value("${DB_ADMIN_URL}") String adminUrl,
                             @Value("${DB_USER}") String username,
                             @Value("${DB_PASSWORD}") String password) {
        this.adminUrl = adminUrl;
        this.username = username;
        this.password = password;
    }

    @PostConstruct
    public void createServiceDatabases() throws Exception {
        try (var connection = DriverManager.getConnection(adminUrl, username, password)) {
            for (String database : new String[] {"orderflow_inventory", "orderflow_notifications"}) {
                try (var check = connection.prepareStatement("SELECT 1 FROM pg_database WHERE datname = ?")) {
                    check.setString(1, database);
                    try (var result = check.executeQuery()) {
                        if (result.next()) continue;
                    }
                }
                try (var statement = connection.createStatement()) {
                    statement.execute("CREATE DATABASE " + database);
                }
                log.info("Created OrderFlow service database {}", database);
            }
        }
    }
}
