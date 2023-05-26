package com.icicall.lukoil.superproject.application.supplydirections;

import com.icicall.lukoil.superproject.application.DtoMapper;
import com.icicall.lukoil.superproject.common.web.supplydirections.SupplyDirectionDto;
import com.icicall.lukoil.superproject.domain.main.supplydirections.SupplyDirection;
import org.mapstruct.Mapper;

@Mapper
public abstract class SupplyDirectionMapper implements DtoMapper<SupplyDirection, SupplyDirectionDto> {
}
