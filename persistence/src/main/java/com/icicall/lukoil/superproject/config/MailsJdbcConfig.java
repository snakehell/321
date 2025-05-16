package com.icicall.lukoil.superproject.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;

import javax.sql.DataSource;

@Configuration
public class MailsJdbcConfig {
    @Bean(name = "mailsDataSource", autowireCandidate = false)
    @ConfigurationProperties(prefix = "lukoil.super.mails.datasource")
    public DataSource mailsDataSource() {
        return DataSourceBuilder.create().build();
    }

    @Bean
    public NamedParameterJdbcTemplate mailsJdbcTemplate() {
        return new NamedParameterJdbcTemplate(mailsDataSource());
    }
}
