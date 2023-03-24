package com.icicall.lukoil.superproject.application.materialtechnicalresourcenodes;

import com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeDto;
import com.icicall.lukoil.superproject.domain.main.materialtechnicalresources.MaterialTechnicalResource;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper
public abstract class MaterialTechnicalResourceNodeMapper {
    @Mapping(target = "productClass", constant = "false")
    abstract MaterialTechnicalResourceNodeDto mapToDto(MaterialTechnicalResource entity);
}
