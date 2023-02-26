package com.icicall.lukoil.superproject.integration.supplyconditions;

import com.icicall.ideal.integrator.importer.api.EntitySearchStrategy;
import com.icicall.ideal.integrator.importer.api.Status;
import com.icicall.lukoil.superproject.application.supplyconditions.SupplyConditionService;
import com.icicall.lukoil.superproject.domain.main.supplyconditions.SupplyCondition;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class SupplyConditionSearchStrategy implements EntitySearchStrategy<SupplyConditionDto, SupplyCondition> {
    SupplyConditionService service;

    @Override
    public SupplyCondition findCorrespondingEntity(SupplyConditionDto dto, Status.Builder<SupplyCondition> status) {
        return service.findByCode(dto.getCode())
                .orElse(null);
    }
}
