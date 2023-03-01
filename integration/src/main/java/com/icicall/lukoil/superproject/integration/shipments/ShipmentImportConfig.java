package com.icicall.lukoil.superproject.integration.shipments;

import com.icicall.ideal.integrator.importer.api.Config;
import com.icicall.ideal.integrator.importer.impl.DtoValidation;
import com.icicall.lukoil.superproject.application.shipments.ShipmentService;
import com.icicall.lukoil.superproject.domain.main.shipments.Shipment;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.validation.Validator;

import java.util.Optional;

@Configuration
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ShipmentImportConfig {
    Validator validator;
    ShipmentSearchStrategy searchStrategy;
    ShipmentMergeStrategy mergeStrategy;
    ShipmentService service;

    @Bean
    public Config<ShipmentDto, Shipment> shipmentImportConfiguration() {
        return new Config<>(DtoValidation.jsr303(validator),
                searchStrategy,
                Shipment::new,
                mergeStrategy,
                ((entity, status) -> Optional.of(service.save(entity))));
    }
}
