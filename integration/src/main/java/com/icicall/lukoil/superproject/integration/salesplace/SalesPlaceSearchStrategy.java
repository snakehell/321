package com.icicall.lukoil.superproject.integration.salesplace;

import com.icicall.ideal.integrator.importer.api.EntitySearchStrategy;
import com.icicall.ideal.integrator.importer.api.Status;
import com.icicall.lukoil.superproject.application.salesplace.SalePlaceService;
import com.icicall.lukoil.superproject.domain.main.salesplace.SalesPlace;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class SalesPlaceSearchStrategy implements EntitySearchStrategy<SalesPlaceDto, SalesPlace> {
    SalePlaceService service;

    @Override
    public SalesPlace findCorrespondingEntity(SalesPlaceDto dto, Status.Builder<SalesPlace> status) {
        return service.findByCode(dto.getCode())
                .orElse(null);
    }
}
