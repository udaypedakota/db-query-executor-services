package com.intellect.dbqueryexecutor.serviceimpl;

import java.io.IOException;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.intellect.dbqueryexecutor.domain.DatabaseConfig;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

@Component
public class DynamicDataSourceManager {

    private static final Logger log = LoggerFactory.getLogger(DynamicDataSourceManager.class);

    @Value("${app.databases.config-path:classpath:databases.json}")
    private Resource configResource;

    private final Map<String, DatabaseConfig> databaseConfigsMap = new LinkedHashMap<>();
    private final Map<String, HikariDataSource> dataSourceMap = new ConcurrentHashMap<>();
    private final Map<String, JdbcTemplate> jdbcTemplateMap = new ConcurrentHashMap<>();

    /**
     * Read database configuration on startup without making network calls.
     * Connection pools are initialized lazily on-demand when a query is executed.
     */
    @PostConstruct
    public void init() throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        List<DatabaseConfig> configs = mapper.readValue(
                configResource.getInputStream(),
                mapper.getTypeFactory().constructCollectionType(List.class, DatabaseConfig.class)
        );
        for (DatabaseConfig config : configs) {
            databaseConfigsMap.put(config.getName(), config);
            log.info("Registered database configuration: [{}] -> {}", config.getName(), config.getUrl());
        }
        log.info("DynamicDataSourceManager initialized with {} database configurations. Connections will be established on-demand.", databaseConfigsMap.size());
    }

    /**
     * Lazy on-demand connection pool creation.
     * Only connects to the database when a query is actually executed on it.
     */
    public synchronized JdbcTemplate getJdbcTemplate(String databaseName) {
        if (!databaseConfigsMap.containsKey(databaseName)) {
            throw new IllegalArgumentException("Unknown database: '" + databaseName + "'. Available: " + databaseConfigsMap.keySet());
        }

        // Return existing active JdbcTemplate if already connected
        if (jdbcTemplateMap.containsKey(databaseName)) {
            return jdbcTemplateMap.get(databaseName);
        }

        // Initialize connection pool on-demand
        DatabaseConfig config = databaseConfigsMap.get(databaseName);
        try {
            log.info("Establishing on-demand connection to database [{}]...", databaseName);
            HikariConfig hikariConfig = new HikariConfig();
            hikariConfig.setJdbcUrl(config.getUrl());
            hikariConfig.setUsername(config.getUsername());
            hikariConfig.setPassword(config.getPassword());
            hikariConfig.setDriverClassName(config.getDriverClassName());
            hikariConfig.setMaximumPoolSize(config.getMaximumPoolSize() > 0 ? config.getMaximumPoolSize() : 10);
            hikariConfig.setMinimumIdle(config.getMinimumIdle() > 0 ? config.getMinimumIdle() : 2);
            hikariConfig.setPoolName("pool-" + config.getName());
            
            // Connection timeout 5 seconds
            hikariConfig.setConnectionTimeout(5000);
            hikariConfig.setValidationTimeout(3000);

            HikariDataSource dataSource = new HikariDataSource(hikariConfig);
            JdbcTemplate jdbcTemplate = new JdbcTemplate(dataSource);

            dataSourceMap.put(databaseName, dataSource);
            jdbcTemplateMap.put(databaseName, jdbcTemplate);
            log.info("Successfully connected to database [{}] on-demand.", databaseName);
            return jdbcTemplate;
        } catch (Exception e) {
            String cleanMsg = e.getMessage() != null ? e.getMessage() : e.toString();
            log.error("Failed to connect to database [{}]: {}", databaseName, cleanMsg);
            throw new IllegalStateException("Could not connect to database [" + databaseName + "]. Please ensure network/Check Point VPN is connected. (" + cleanMsg + ")");
        }
    }

    public boolean databaseExists(String databaseName) {
        return databaseConfigsMap.containsKey(databaseName);
    }

    public Set<String> getDatabaseNames() {
        return databaseConfigsMap.keySet();
    }

    public Set<String> getActiveDatabaseNames() {
        return jdbcTemplateMap.keySet();
    }

    public Map<String, DatabaseConfig> getDatabaseConfigs() {
        return Collections.unmodifiableMap(databaseConfigsMap);
    }

    @PreDestroy
    public void closeAllDataSources() {
        for (Map.Entry<String, HikariDataSource> entry : dataSourceMap.entrySet()) {
            try {
                if (entry.getValue() != null && !entry.getValue().isClosed()) {
                    entry.getValue().close();
                    log.info("Closed DataSource for [{}]", entry.getKey());
                }
            } catch (Exception e) {
                // ignore
            }
        }
    }
}
