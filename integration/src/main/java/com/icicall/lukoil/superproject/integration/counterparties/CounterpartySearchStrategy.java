package com.icicall.lukoil.superproject.integration.counterparties;

import com.icicall.ideal.integrator.importer.api.EntitySearchStrategy;
import com.icicall.ideal.integrator.importer.api.Status;
import com.icicall.lukoil.superproject.application.counterparties.CounterpartyService;
import com.icicall.lukoil.superproject.domain.main.counterparties.Counterparty;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CounterpartySearchStrategy implements EntitySearchStrategy<CounterpartyDto, Counterparty> {
    CounterpartyService service;

    @Override
    public Counterparty findCorrespondingEntity(CounterpartyDto dto, Status.Builder<Counterparty> status) {
        return service.findByCode(dto.getCode())
                .orElse(null);
    }
}
