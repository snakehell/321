package com.icicall.lukoil.superproject.integration.arrivalinfo;

import com.icicall.ideal.integrator.importer.api.Config;
import com.icicall.ideal.integrator.importer.impl.DtoValidation;
import com.icicall.lukoil.superproject.application.Entities;
import com.icicall.lukoil.superproject.domain.main.utils.ArrivalInfoContent;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.validation.Validator;

import java.util.Collection;
import java.util.Optional;

@Configuration
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ArrivalInfoImportConfig {
    Validator validator;
    ArrivalInfoSearchStrategy searchStrategy;
    ArrivalInfoMergeStrategy mergeStrategy;
    Entities entities;

    @Bean
    public Config<ArrivalInfoDto, Collection<ArrivalInfoContent>> arrivalInfoImporterConfiguration() {
        return new Config<>(DtoValidation.jsr303(validator),
                searchStrategy,
                () -> null,
                mergeStrategy,
                ((entity, status) -> Optional.of(entities.save(entity))));
    }
}
