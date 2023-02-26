package com.icicall.lukoil.superproject.application.materialtechnicalresources;

import com.icicall.lukoil.superproject.domain.main.materialtechnicalresources.MaterialTechnicalResource;

import java.util.Optional;

public interface MaterialTechnicalResources {

    Optional<MaterialTechnicalResource> findByCode(String code);

    MaterialTechnicalResource add(MaterialTechnicalResource materialTechnicalResource);
}
