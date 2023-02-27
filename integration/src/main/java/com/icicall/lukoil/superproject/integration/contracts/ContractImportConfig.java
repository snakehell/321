package com.icicall.lukoil.superproject.integration.contracts;

import com.icicall.ideal.integrator.importer.api.Config;
import com.icicall.ideal.integrator.importer.impl.DtoValidation;
import com.icicall.lukoil.superproject.application.contracts.ContractService;
import com.icicall.lukoil.superproject.domain.main.contracts.Contract;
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
public class ContractImportConfig {
    Validator validator;
    ContractSearchStrategy searchStrategy;
    ContractMergeStrategy mergeStrategy;
    ContractService service;

    @Bean
    public Config<ContractDto, Contract> contractImportConfiguration() {
        return new Config<>(DtoValidation.jsr303(validator),
                searchStrategy,
                Contract::new,
                mergeStrategy,
                (entity, status) -> Optional.of(service.save(entity)));
    }
}
