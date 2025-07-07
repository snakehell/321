package com.icicall.lukoil.superproject.integration.config;

import com.icicall.ideal.integrator.importer.api.Importer;
import com.icicall.lukoil.superproject.integration.importer.IntegrationDataFlow;
import com.icicall.lukoil.superproject.integration.importer.Monitored;
import com.icicall.lukoil.superproject.integration.importer.MonitoredImporter;
import com.icicall.lukoil.superproject.integration.monitoring.MonitoringService;
import org.springframework.beans.BeanInstantiationException;
import org.springframework.beans.factory.InjectionPoint;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Scope;

@Configuration
public class MonitoredImporterConfig {

    @Bean
    @Scope("prototype")
    @Monitored
    public Importer importer(InjectionPoint injectionPoint,
                             @com.icicall.ideal.integrator.importer.impl.Transactional Importer importer,
                             MonitoringService monitoringService) {
        IntegrationDataFlow integrationDataFlow = injectionPoint.getMember()
                .getDeclaringClass()
                .getAnnotation(IntegrationDataFlow.class);

        if (integrationDataFlow == null) {
            throw new BeanInstantiationException(MonitoredImporter.class, "Unknown integration data flow");
        }

        return new MonitoredImporter(importer, monitoringService, integrationDataFlow.value());
    }
}
