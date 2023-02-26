package com.icicall.lukoil.superproject.application.materialtechnicalresources;

import com.icicall.lukoil.superproject.domain.main.materialtechnicalresources.MaterialTechnicalResource;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class MaterialTechnicalResourceService {
    MaterialTechnicalResources resources;

    public Optional<MaterialTechnicalResource> findByCode(String code) {
        return resources.findByCode(code);
    }

    @Transactional
    public MaterialTechnicalResource save(MaterialTechnicalResource materialTechnicalResource) {
        return resources.add(materialTechnicalResource);
    }
}
