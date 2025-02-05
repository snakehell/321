package com.icicall.lukoil.superproject.integration.subsoillicences;

import com.icicall.ideal.integrator.importer.api.EntitySearchStrategy;
import com.icicall.ideal.integrator.importer.api.Status;
import com.icicall.lukoil.superproject.application.subsoillicences.SubsoilLicenceService;
import com.icicall.lukoil.superproject.domain.main.subsoillicences.SubsoilLicence;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class SubsoilLicenceSearchStrategy implements EntitySearchStrategy<SubsoilLicenceDto, SubsoilLicence> {
    SubsoilLicenceService service;

    @Override
    public SubsoilLicence findCorrespondingEntity(SubsoilLicenceDto dto, Status.Builder<SubsoilLicence> status) {
        return service.findByCode(dto.getCode())
                .orElse(null);
    }
}
