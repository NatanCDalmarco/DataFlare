package com.dataflare.platform.bootstrap;

import java.sql.Connection;
import java.sql.SQLException;
import javax.sql.DataSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.datasource.init.DatabasePopulatorUtils;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.stereotype.Component;

@Component
@Profile("local")
public class LocalDemoDataSeeder implements ApplicationRunner {

    private static final Logger LOGGER = LoggerFactory.getLogger(LocalDemoDataSeeder.class);

    private final DataSource dataSource;
    private final boolean enabled;

    public LocalDemoDataSeeder(
        DataSource dataSource,
        @Value("${dataflare.demo-data.seed.enabled:true}") boolean enabled
    ) {
        this.dataSource = dataSource;
        this.enabled = enabled;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (!enabled) {
            LOGGER.info("Local demo data seed is disabled.");
            return;
        }

        if (!isPostgreSql()) {
            LOGGER.info("Local demo data seed skipped because the datasource is not PostgreSQL.");
            return;
        }

        ResourceDatabasePopulator populator = new ResourceDatabasePopulator();
        populator.addScript(new ClassPathResource("db/local/seed-demo-data.sql"));
        DatabasePopulatorUtils.execute(populator, dataSource);
        LOGGER.info("Local demo data seed applied.");
    }

    private boolean isPostgreSql() {
        try (Connection connection = dataSource.getConnection()) {
            String databaseProductName = connection.getMetaData().getDatabaseProductName();
            return databaseProductName != null && databaseProductName.toLowerCase().contains("postgresql");
        } catch (SQLException exception) {
            throw new IllegalStateException("Unable to inspect datasource metadata for local demo seeding.", exception);
        }
    }
}