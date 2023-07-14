package com.icicall.lukoil.superproject.integration.salesplaces;

import com.icicall.ideal.integrator.importer.api.EntitySearchStrategy;
import com.icicall.ideal.integrator.importer.api.Status;
import com.icicall.lukoil.superproject.application.salesplaces.SalesPlaceService;
import com.icicall.lukoil.superproject.domain.main.salesplaces.SalesPlace;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class SalesPlaceSearchStrategy implements EntitySearchStrategy<SalesPlaceDto, SalesPlace> {
    SalesPlaceService service;

    @Override
    public SalesPlace findCorrespondingEntity(SalesPlaceDto dto, Status.Builder<SalesPlace> status) {
        return service.findByCode(dto.getCode())
                .orElse(null);
    }
}
