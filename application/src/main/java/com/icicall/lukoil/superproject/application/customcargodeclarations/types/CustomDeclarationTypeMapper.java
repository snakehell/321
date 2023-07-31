package com.icicall.lukoil.superproject.application.customcargodeclarations.types;

import com.icicall.lukoil.superproject.application.AbstractEntityMapper;
import com.icicall.lukoil.superproject.application.DtoMapper;
import com.icicall.lukoil.superproject.common.customcargodeclarations.types.CustomDeclarationTypeDto;
import com.icicall.lukoil.superproject.domain.main.customcargodeclarations.CustomDeclarationType;
import org.mapstruct.Mapper;

import java.util.UUID;

@Mapper
public abstract class CustomDeclarationTypeMapper
        extends AbstractEntityMapper<CustomDeclarationType, CustomDeclarationTypeDto, UUID>
        implements DtoMapper<CustomDeclarationType, CustomDeclarationTypeDto> {

    @Override
    protected CustomDeclarationType newInstance() {
        return new CustomDeclarationType();
    }
}
