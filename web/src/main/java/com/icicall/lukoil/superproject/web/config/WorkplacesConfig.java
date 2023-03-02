package com.icicall.lukoil.superproject.web.config;

import com.icicall.ideal.portal.spring.core.workplaces.Workplace;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Конфигурация, в которой указан список рабочих мест.
 */
@Configuration
public class WorkplacesConfig {

    @Bean
    public Workplace transshipmentActsIntegrationWorkplace() {
        return Workplace.builder()
                .id("monitoring.transshipmentActsIntegration")
                .path("/monitoring/transshipmentActsIntegration.xhtml")
                .build();
    }

    /**
     * "Движение грузов".
     */
    @Bean
    public Workplace cargoMovementWorkplace() {
        return Workplace.builder()
                .id("monitoring.cargoMovement")
                .path("/monitoring/cargoMovement.xhtml")
                .build();
    }

    /**
     * Справочник "Контракты".
     */
    @Bean
    public Workplace contractsWorkplace() {
        return Workplace.builder()
                .id("dictionaries.contracts")
                .path("/dictionaries/contracts.xhtml")
                .build();
    }

    /**
     * Справочник "Танкеры".
     */
    @Bean
    public Workplace tankersWorkplace() {
        return Workplace.builder()
                .id("dictionaries.tankers")
                .path("/dictionaries/tankers.xhtml")
                .build();
    }
}
