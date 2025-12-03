package com.icicall.lukoil.superproject.config;

import com.zaxxer.hikari.HikariDataSource;
import org.hibernate.loader.BatchFetchStyle;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.flyway.FlywayProperties;
import org.springframework.boot.autoconfigure.jdbc.DataSourceProperties;
import org.springframework.boot.orm.jpa.EntityManagerFactoryBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.transaction.PlatformTransactionManager;

import javax.persistence.EntityManagerFactory;
import java.util.HashMap;

@Configuration
public class SuperDatabaseConfiguration {

    @Bean
    @Primary
    public DataSourceProperties dataSourceProperties() {
        return new DataSourceProperties();
    }

    @Bean
    @Primary
    public FlywayProperties flywayProperties() {
        return new FlywayProperties();
    }

    @Bean
    @Primary
    public HikariDataSource dataSource() {
        HikariDataSource hikariDataSource = dataSourceProperties().initializeDataSourceBuilder()
                .type(HikariDataSource.class)
                .build();
        hikariDataSource.setMinimumIdle(5);
        hikariDataSource.setMaximumPoolSize(30);
        return hikariDataSource;
    }

    @Bean(name = "superEntityManagerFactory")
    @Primary
    public LocalContainerEntityManagerFactoryBean entityManagerFactory(EntityManagerFactoryBuilder builder) {
        HashMap<String, Object> properties = new HashMap<>();
        properties.put("hibernate.hbm2ddl.auto", "validate");
        properties.put("hibernate.dialect", "org.hibernate.dialect.PostgreSQL10Dialect");
        properties.put("hibernate.batch_fetch_style", BatchFetchStyle.DYNAMIC.name());

        return builder.dataSource(dataSource())
                .packages("com.icicall.lukoil.superproject.domain.main", "com.icicall.ideal.jobs.api")
                .properties(properties)
                .persistenceUnit("superPersistenceUnit")
                .build();
    }

    @Bean(name = "superTransactionManager")
    @Primary
    public PlatformTransactionManager transactionManager(
            @Qualifier("superEntityManagerFactory") EntityManagerFactory entityManagerFactory) {
        return new JpaTransactionManager(entityManagerFactory);
    }
}
