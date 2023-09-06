package com.icicall.lukoil.superproject.application.materialtechnicalresources;

import com.icicall.lukoil.superproject.application.AbstractEntityMapper;
import com.icicall.lukoil.superproject.application.DtoMapper;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresources.MaterialTechnicalResourceDto;
import com.icicall.lukoil.superproject.domain.main.materialtechnicalresources.MaterialTechnicalResource;
import org.mapstruct.Mapper;

import java.util.UUID;

@Mapper
public abstract class MaterialTechnicalResourceMapper
        extends AbstractEntityMapper<MaterialTechnicalResource, MaterialTechnicalResourceDto, UUID>
        implements DtoMapper<MaterialTechnicalResource, MaterialTechnicalResourceDto> {
    @Override
    protected MaterialTechnicalResource newInstance() {
        return new MaterialTechnicalResource();
    }
}
