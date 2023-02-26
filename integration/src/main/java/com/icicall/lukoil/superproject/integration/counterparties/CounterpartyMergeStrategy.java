package com.icicall.lukoil.superproject.integration.counterparties;

import com.icicall.ideal.integrator.importer.api.DtoMergeStrategy;
import com.icicall.ideal.integrator.importer.api.Status;
import com.icicall.lukoil.superproject.domain.main.counterparties.Counterparty;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CounterpartyMergeStrategy implements DtoMergeStrategy<CounterpartyDto, Counterparty> {

    @Override
    public void merge(CounterpartyDto dto, Counterparty entity, Status.Builder<Counterparty> status) {
        entity.setCode(dto.getCode());
        entity.setName(dto.getName());
        entity.setFullName(dto.getFullName());
        entity.setEnglishName(dto.getEnglishName());
        entity.setAddress(dto.getAddress());
        entity.setPostAddress(dto.getPostAddress());
        entity.setPhone(dto.getPhone());
        entity.setOkpo(dto.getOkpo());
        entity.setInn(dto.getInn());
        entity.setRailwayCode(dto.getRailwayCode());
        entity.setActive(isActive(dto.getActive()));
    }

    /**
     * Конвертирует признак активности приходящий из SCM для SUPER.
     */
    private boolean isActive(Boolean active) {
        return active == null || active;
    }
}
