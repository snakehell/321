package com.icicall.lukoil.superproject.config;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.MigrationVersion;
import org.springframework.boot.autoconfigure.flyway.FlywayProperties;

import javax.sql.DataSource;

@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
class FlywayInitializer {

    DataSource dataSource;
    FlywayProperties flywayProperties;

    void migrate() {
        Flyway.configure()
                .dataSource(dataSource)
                .locations(flywayProperties.getLocations().toArray(new String[]{}))
                .outOfOrder(flywayProperties.isOutOfOrder())
                .ignoreMissingMigrations(flywayProperties.isIgnoreMissingMigrations())
                .target(MigrationVersion.LATEST)
                .load()
                .migrate();
    }
}
