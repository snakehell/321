package com.icicall.lukoil.superproject.application.materialtechnicalresourcenodes;

import com.icicall.lukoil.superproject.application.DtoMapper;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeDto;
import com.icicall.lukoil.superproject.domain.main.materialtechnicalresources.MaterialTechnicalResource;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper
public abstract class MaterialTechnicalResourceNodeMapper implements
        DtoMapper<MaterialTechnicalResource, MaterialTechnicalResourceNodeDto> {
    @Mapping(target = "productClass", constant = "false")
    public abstract MaterialTechnicalResourceNodeDto mapToDto(MaterialTechnicalResource entity);
}
