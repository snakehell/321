package com.icicall.lukoil.superproject.integration.subsoiltracts;

import com.icicall.ideal.integrator.importer.api.EntitySearchStrategy;
import com.icicall.ideal.integrator.importer.api.Status;
import com.icicall.lukoil.superproject.application.subsoiltracts.SubsoilTractService;
import com.icicall.lukoil.superproject.domain.main.subsoiltracts.SubsoilTract;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class SubsoilTractSearchStrategy implements EntitySearchStrategy<SubsoilTractDto, SubsoilTract> {
    SubsoilTractService service;

    @Override
    public SubsoilTract findCorrespondingEntity(SubsoilTractDto dto, Status.Builder<SubsoilTract> status) {
        return service.findByCode(dto.getTractCode())
                .orElse(null);
    }
}
