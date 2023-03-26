package com.icicall.lukoil.superproject.application.materialtechnicalresources;

import com.icicall.lukoil.superproject.domain.main.materialtechnicalresources.MaterialTechnicalResource;

import java.util.Optional;
import java.util.UUID;

public interface MaterialTechnicalResources {

    Optional<MaterialTechnicalResource> findByCode(String code);

    MaterialTechnicalResource add(MaterialTechnicalResource materialTechnicalResource);

    MaterialTechnicalResource get(UUID id);
}
