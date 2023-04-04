package com.icicall.lukoil.superproject.application.materialtechnicalresources;

import com.icicall.lukoil.superproject.domain.main.materialtechnicalresources.MaterialTechnicalResource;
import lombok.NonNull;

import java.util.Optional;
import java.util.UUID;

public interface MaterialTechnicalResources {

    MaterialTechnicalResource get(@NonNull UUID id);

    Optional<MaterialTechnicalResource> findByCode(String code);

    MaterialTechnicalResource add(MaterialTechnicalResource materialTechnicalResource);
}
