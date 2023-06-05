package com.icicall.lukoil.superproject.integration.config;

import com.icicall.lukoil.superproject.integration.exporter.DefaultExporterImpl;
import com.icicall.lukoil.superproject.integration.exporter.Exporter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ExporterConfig {

    @Bean
    public Exporter exporter() {
        return new DefaultExporterImpl();
    }
}
