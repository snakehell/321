package com.icicall.lukoil.superproject.integration.counterparties;

import com.icicall.ideal.integrator.importer.api.Config;
import com.icicall.ideal.integrator.importer.impl.DtoValidation;
import com.icicall.lukoil.superproject.application.counterparties.CounterpartyService;
import com.icicall.lukoil.superproject.domain.main.counterparties.Counterparty;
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
public class CounterpartyImportConfig {
    Validator validator;
    CounterpartySearchStrategy searchStrategy;
    CounterpartyMergeStrategy mergeStrategy;
    CounterpartyService service;

    @Bean
    public Config<CounterpartyDto, Counterparty> counterpartyImportConfiguration() {
        return new Config<>(DtoValidation.jsr303(validator),
                searchStrategy,
                Counterparty::new,
                mergeStrategy,
                ((entity, status) -> Optional.of(service.save(entity))));
    }
}
