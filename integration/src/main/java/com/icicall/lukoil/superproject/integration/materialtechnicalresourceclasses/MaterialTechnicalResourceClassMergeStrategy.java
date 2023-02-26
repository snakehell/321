package com.icicall.lukoil.superproject.integration.materialtechnicalresourceclasses;

import com.icicall.ideal.integrator.importer.api.DtoMergeStrategy;
import com.icicall.ideal.integrator.importer.api.Status;
import com.icicall.lukoil.superproject.domain.main.materialtechnicalresourceclasses.MaterialTechnicalResourceClass;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class MaterialTechnicalResourceClassMergeStrategy
        implements DtoMergeStrategy<MaterialTechnicalResourceClassDto, MaterialTechnicalResourceClass> {

    @Override
    public void merge(MaterialTechnicalResourceClassDto dto,
                      MaterialTechnicalResourceClass entity,
                      Status.Builder<MaterialTechnicalResourceClass> status) {

        entity.setCode(dto.getCode());
        entity.setName(dto.getName());
        entity.setLevel(dto.getLevel() == null ? 0 : dto.getLevel());
        entity.setParentCode(dto.getParentCode());
        entity.setSip(dto.getSip());
        entity.setComment(dto.getComment());
    }
}
