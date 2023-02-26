package com.icicall.lukoil.superproject.integration.materialtechnicalresources;

import com.icicall.ideal.integrator.importer.api.EntitySearchStrategy;
import com.icicall.ideal.integrator.importer.api.Status;
import com.icicall.lukoil.superproject.application.materialtechnicalresources.MaterialTechnicalResourceService;
import com.icicall.lukoil.superproject.domain.main.materialtechnicalresources.MaterialTechnicalResource;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class MaterialTechnicalResourceSearchStrategy
        implements EntitySearchStrategy<MaterialTechnicalResourceDto, MaterialTechnicalResource> {

    MaterialTechnicalResourceService service;

    @Override
    public MaterialTechnicalResource findCorrespondingEntity(MaterialTechnicalResourceDto dto,
                                                             Status.Builder<MaterialTechnicalResource> status) {
        return service.findByCode(dto.getCode())
                .orElse(null);
    }
}
