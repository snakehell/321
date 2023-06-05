package com.icicall.lukoil.superproject.application.oiltypes;

import com.icicall.lukoil.superproject.application.AbstractEntityMapper;
import com.icicall.lukoil.superproject.application.DtoMapper;
import com.icicall.lukoil.superproject.common.oiltypes.OilTypeDto;
import com.icicall.lukoil.superproject.domain.main.oiltypes.OilType;
import org.mapstruct.Mapper;

import java.util.UUID;

@Mapper
public abstract class OilTypeMapper extends AbstractEntityMapper<OilType, OilTypeDto, UUID>
        implements DtoMapper<OilType, OilTypeDto> {
    @Override
    protected OilType newInstance() {
        return new OilType();
    }
}
