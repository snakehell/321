package com.icicall.lukoil.superproject.integration.materialtechnicalresourceclasses;

import com.icicall.ideal.integrator.importer.api.EntitySearchStrategy;
import com.icicall.ideal.integrator.importer.api.Status;
import com.icicall.lukoil.superproject.application.materialtechnicalresourceclasses.MaterialTechnicalResourceClassService;
import com.icicall.lukoil.superproject.domain.main.materialtechnicalresourceclasses.MaterialTechnicalResourceClass;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class MaterialTechnicalResourceClassSearchStrategy
        implements EntitySearchStrategy<MaterialTechnicalResourceClassDto, MaterialTechnicalResourceClass> {

    MaterialTechnicalResourceClassService service;

    @Override
    public MaterialTechnicalResourceClass findCorrespondingEntity(MaterialTechnicalResourceClassDto dto,
                                                             Status.Builder<MaterialTechnicalResourceClass> status) {
        return service.findByCode(dto.getCode())
                .orElse(null);
    }
}
