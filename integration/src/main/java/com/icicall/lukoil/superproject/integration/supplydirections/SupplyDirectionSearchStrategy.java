package com.icicall.lukoil.superproject.integration.supplydirections;

import com.icicall.ideal.integrator.importer.api.EntitySearchStrategy;
import com.icicall.ideal.integrator.importer.api.Status;
import com.icicall.lukoil.superproject.application.supplydirections.SupplyDirectionService;
import com.icicall.lukoil.superproject.domain.main.supplydirections.SupplyDirection;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class SupplyDirectionSearchStrategy
        implements EntitySearchStrategy<SupplyDirectionDto, SupplyDirection> {

    SupplyDirectionService service;

    @Override
    public SupplyDirection findCorrespondingEntity(SupplyDirectionDto dto,
                                                             Status.Builder<SupplyDirection> status) {
        return service.findByCode(dto.getCode())
                .orElse(null);
    }
}
