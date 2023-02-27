package com.icicall.lukoil.superproject.config;

import com.zaxxer.hikari.HikariDataSource;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.flyway.FlywayProperties;
import org.springframework.boot.autoconfigure.jdbc.DataSourceProperties;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.orm.jpa.EntityManagerFactoryBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import javax.persistence.EntityManagerFactory;
import java.util.HashMap;

@Configuration
@EnableTransactionManagement
public class DocsDatabaseConfiguration {

    @Bean("docsDataSourceProperties")
    @ConfigurationProperties(prefix = "lukoil.super.docs.datasource")
    public DataSourceProperties dataSourceProperties() {
        return new DataSourceProperties();
    }

    @Bean("docsFlywayProperties")
    @ConfigurationProperties(prefix = "lukoil.super.docs.flyway")
    public FlywayProperties flywayProperties() {
        return new FlywayProperties();
    }

    @Bean("docsDataSource")
    @ConfigurationProperties(prefix = "lukoil.super.docs.datasource.configuration")
    public HikariDataSource dataSource(
            @Qualifier("docsDataSourceProperties") DataSourceProperties dataSourceProperties) {
        HikariDataSource hikariDataSource = dataSourceProperties
                .initializeDataSourceBuilder()
                .type(HikariDataSource.class)
                .build();
        hikariDataSource.setMinimumIdle(1);

        return hikariDataSource;
    }

    @Bean(name = "docsEntityManagerFactory")
    public LocalContainerEntityManagerFactoryBean entityManagerFactory(
            @Qualifier("docsDataSource") HikariDataSource dataSource,
            @Qualifier("docsFlywayProperties") FlywayProperties flywayProperties,
            EntityManagerFactoryBuilder builder) {
        new FlywayInitializer(dataSource, flywayProperties)
                .migrate();

        HashMap<String, Object> properties = new HashMap<>();
        properties.put("hibernate.hbm2ddl.auto", "validate");
        properties.put("hibernate.dialect", "org.hibernate.dialect.PostgreSQL10Dialect");

        return builder.dataSource(dataSource)
                .packages("com.icicall.lukoil.superproject.domain.docs")
                .properties(properties)
                .persistenceUnit("docsPersistenceUnit")
                .build();
    }

    @Bean(name = "docsTransactionManager")
    public PlatformTransactionManager transactionManager(
            @Qualifier("docsEntityManagerFactory") EntityManagerFactory entityManagerFactory) {
        return new JpaTransactionManager(entityManagerFactory);
    }
}
