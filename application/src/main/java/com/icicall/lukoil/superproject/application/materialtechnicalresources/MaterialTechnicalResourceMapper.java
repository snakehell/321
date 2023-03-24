package com.icicall.lukoil.superproject.application.materialtechnicalresources;

import com.icicall.lukoil.superproject.common.web.materialtechnicalresources.MaterialTechnicalResourceDto;
import com.icicall.lukoil.superproject.domain.main.materialtechnicalresources.MaterialTechnicalResource;
import org.mapstruct.Mapper;

@Mapper
public abstract class MaterialTechnicalResourceMapper {

    abstract MaterialTechnicalResourceDto mapToDto(MaterialTechnicalResource entity);
}
