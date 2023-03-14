package com.icicall.lukoil.superproject.application.oiltypes;

import com.icicall.lukoil.superproject.common.oiltypes.OilTypeDto;
import com.icicall.lukoil.superproject.domain.main.oiltypes.OilType;
import org.mapstruct.Mapper;

@Mapper
public abstract class OilTypeMapper {

    abstract OilTypeDto mapToDto(OilType oilType);

    abstract OilType mapToEntity(OilTypeDto oilTypeDto);
}
