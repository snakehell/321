package com.icicall.lukoil.superproject.integration.materialtechnicalresources;

import com.icicall.ideal.integrator.importer.api.DtoMergeStrategy;
import com.icicall.ideal.integrator.importer.api.Status;
import com.icicall.lukoil.superproject.domain.main.materialtechnicalresources.MaterialTechnicalResource;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class MaterialTechnicalResourceMergeStrategy
        implements DtoMergeStrategy<MaterialTechnicalResourceDto, MaterialTechnicalResource> {

    @Override
    public void merge(MaterialTechnicalResourceDto dto,
                      MaterialTechnicalResource entity,
                      Status.Builder<MaterialTechnicalResource> status) {

        entity.setCode(dto.getCode());
        entity.setName(dto.getName());
        entity.setFullName(dto.getFullName());
        entity.setEnglishName(dto.getEnglishName());
        entity.setMaterialClassCode(dto.getMaterialClassCode());
        entity.setRegulatoryDocument(dto.getDocument());
        entity.setActive(isActive(dto.getActive()));
    }

    /**
     * Конвертирует признак активности приходящий из SCM для SUPER.
     */
    private boolean isActive(Boolean active) {
        return active == null || active;
    }
}
