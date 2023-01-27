package com.icicall.lukoil.superproject.application.materialtechnicalresourceclasses;

import com.icicall.lukoil.superproject.domain.materialtechnicalresourceclasses.MaterialTechnicalResourceClass;

import java.util.Optional;

public interface MaterialTechnicalResourceClasses {

    Optional<MaterialTechnicalResourceClass> findByCode(String code);

    MaterialTechnicalResourceClass add(MaterialTechnicalResourceClass materialTechnicalResourceClass);
}
