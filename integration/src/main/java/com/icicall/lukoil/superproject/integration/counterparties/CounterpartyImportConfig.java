package com.icicall.lukoil.superproject.integration.counterparties;

import com.icicall.ideal.integrator.importer.api.Config;
import com.icicall.ideal.integrator.importer.api.DtoMergeStrategy;
import com.icicall.ideal.integrator.importer.api.EntitySearchStrategy;
import com.icicall.ideal.integrator.importer.impl.DtoValidation;
import com.icicall.lukoil.superproject.application.counterparties.CounterpartyService;
import com.icicall.lukoil.superproject.domain.main.counterparties.Counterparty;
import com.icicall.lukoil.superproject.integration.utils.BlockedValidationGroup;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.validation.Validator;

import javax.validation.groups.Default;
import java.util.Optional;

@Configuration
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CounterpartyImportConfig {
    Validator validator;
    EntitySearchStrategy<CounterpartyDto, Counterparty> existedCounterpartySearchStrategy;
    DtoMergeStrategy<CounterpartyDto, Counterparty> mergeStrategy;
    CounterpartyService service;

    @Bean("counterpartyImportConfiguration")
    public Config<CounterpartyDto, Counterparty> counterpartyImportConfiguration() {
        return new Config<>(DtoValidation.jsr303(validator, Default.class),
                (dto, status) -> service.findByCode(dto.getCode()).orElse(null),
                Counterparty::new,
                mergeStrategy,
                (entity, status) -> Optional.of(service.save(entity)));
    }

    @Bean("counterpartyBlockingConfiguration")
    public Config<CounterpartyDto, Counterparty> counterpartyBlockingConfiguration() {
        return new Config<>(DtoValidation.jsr303(validator, BlockedValidationGroup.class),
                existedCounterpartySearchStrategy,
                () -> null,
                (dto, entity, status) -> entity.setActive(false),
                (entity, status) -> Optional.of(service.save(entity)));
    }
}
