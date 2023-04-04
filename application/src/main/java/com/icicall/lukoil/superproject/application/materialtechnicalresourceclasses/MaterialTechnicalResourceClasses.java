package com.icicall.lukoil.superproject.application.materialtechnicalresourceclasses;

import com.icicall.lukoil.superproject.domain.main.materialtechnicalresourceclasses.MaterialTechnicalResourceClass;
import lombok.NonNull;

import java.util.Optional;
import java.util.UUID;

public interface MaterialTechnicalResourceClasses {

    MaterialTechnicalResourceClass get(@NonNull UUID id);

    Optional<MaterialTechnicalResourceClass> findByCode(String code);

    MaterialTechnicalResourceClass add(MaterialTechnicalResourceClass materialTechnicalResourceClass);
}
