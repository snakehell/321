package com.icicall.lukoil.superproject.integration.salesplaces;

import com.icicall.ideal.integrator.importer.api.Config;
import com.icicall.ideal.integrator.importer.impl.DtoValidation;
import com.icicall.lukoil.superproject.application.salesplaces.SalesPlaceService;
import com.icicall.lukoil.superproject.domain.main.salesplaces.SalesPlace;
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
public class SalesPlaceImportConfig {

    Validator validator;
    SalesPlaceMergeStrategy mergeStrategy;
    SalesPlaceSearchStrategy searchStrategy;
    SalesPlaceService service;

    @Bean
    public Config<SalesPlaceDto, SalesPlace> salesPlaceImportConfiguration() {
        return new Config<>(DtoValidation.jsr303(validator),
                searchStrategy,
                SalesPlace::new,
                mergeStrategy,
                ((entity, status) -> Optional.of(service.save(entity))));
    }
}
