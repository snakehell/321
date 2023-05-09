package com.icicall.lukoil.superproject.application.materialtechnicalresourceclasses;

import com.icicall.lukoil.superproject.application.DtoMapper;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresourceclasses.MaterialTechnicalResourceClassDto;
import com.icicall.lukoil.superproject.domain.main.materialtechnicalresourceclasses.MaterialTechnicalResourceClass;
import org.mapstruct.Mapper;

@Mapper
public abstract class MaterialTechnicalResourceClassMapper implements
        DtoMapper<MaterialTechnicalResourceClass, MaterialTechnicalResourceClassDto> {
}
