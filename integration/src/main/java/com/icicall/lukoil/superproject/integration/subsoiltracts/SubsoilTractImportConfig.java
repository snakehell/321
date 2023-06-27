package com.icicall.lukoil.superproject.integration.subsoiltracts;

import com.icicall.ideal.integrator.importer.api.Config;
import com.icicall.ideal.integrator.importer.impl.DtoValidation;
import com.icicall.lukoil.superproject.application.subsoiltracts.SubsoilTractService;
import com.icicall.lukoil.superproject.domain.main.subsoiltracts.SubsoilTract;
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
public class SubsoilTractImportConfig {
    Validator validator;
    SubsoilTractSearchStrategy searchStrategy;
    SubsoilTractMergeStrategy mergeStrategy;
    SubsoilTractService service;

    @Bean
    public Config<SubsoilTractDto, SubsoilTract> subsoilTractImportConfiguration() {
        return new Config<>(DtoValidation.jsr303(validator),
                searchStrategy,
                SubsoilTract::new,
                mergeStrategy,
                ((entity, status) -> Optional.of(service.save(entity))));
    }
}
