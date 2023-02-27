package com.icicall.lukoil.superproject.integration.supplydirections;

import com.icicall.ideal.integrator.importer.api.Config;
import com.icicall.ideal.integrator.importer.impl.DtoValidation;
import com.icicall.lukoil.superproject.application.supplydirections.SupplyDirectionService;
import com.icicall.lukoil.superproject.domain.main.supplydirections.SupplyDirection;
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
public class SupplyDirectionImportConfig {
    Validator validator;
    SupplyDirectionSearchStrategy searchStrategy;
    SupplyDirectionMergeStrategy mergeStrategy;
    SupplyDirectionService service;

    @Bean
    public Config<SupplyDirectionDto, SupplyDirection> supplyDirectionImportConfiguration() {
        return new Config<>(DtoValidation.jsr303(validator),
                searchStrategy,
                SupplyDirection::new,
                mergeStrategy,
                ((entity, status) -> Optional.of(service.save(entity))));
    }
}
