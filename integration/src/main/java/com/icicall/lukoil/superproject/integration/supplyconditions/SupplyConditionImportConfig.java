package com.icicall.lukoil.superproject.integration.supplyconditions;

import com.icicall.ideal.integrator.importer.api.Config;
import com.icicall.ideal.integrator.importer.impl.DtoValidation;
import com.icicall.lukoil.superproject.application.supplyconditions.SupplyConditionService;
import com.icicall.lukoil.superproject.domain.main.supplyconditions.SupplyCondition;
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
public class SupplyConditionImportConfig {
    Validator validator;
    SupplyConditionSearchStrategy searchStrategy;
    SupplyConditionMergeStrategy mergeStrategy;
    SupplyConditionService service;

    @Bean
    public Config<SupplyConditionDto, SupplyCondition> supplyConditionImportConfiguration() {
        return new Config<>(DtoValidation.jsr303(validator),
                searchStrategy,
                SupplyCondition::new,
                mergeStrategy,
                ((entity, status) -> Optional.of(service.save(entity))));
    }
}
