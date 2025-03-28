package com.icicall.lukoil.superproject.application.supplydirections;

import com.icicall.lukoil.superproject.application.AbstractEntityMapper;
import com.icicall.lukoil.superproject.application.DtoMapper;
import com.icicall.lukoil.superproject.common.web.supplydirections.SupplyDirectionDto;
import com.icicall.lukoil.superproject.domain.main.supplydirections.SupplyDirection;
import org.mapstruct.Mapper;

import java.util.UUID;

@Mapper
public abstract class SupplyDirectionMapper
        extends AbstractEntityMapper<SupplyDirection, SupplyDirectionDto, UUID>
        implements DtoMapper<SupplyDirection, SupplyDirectionDto> {
}
