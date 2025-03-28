package com.icicall.lukoil.superproject.application.inventories;

import com.icicall.lukoil.superproject.application.AbstractEntityMapper;
import com.icicall.lukoil.superproject.application.DtoMapper;
import com.icicall.lukoil.superproject.application.FullMapping;
import com.icicall.lukoil.superproject.application.transshipmentacts.TransshipmentActPositionShortageAllocationMapper;
import com.icicall.lukoil.superproject.common.web.inventories.ShortageAllocationDto;
import com.icicall.lukoil.superproject.domain.main.inventories.ShortageAllocation;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.UUID;

@Mapper(uses = TransshipmentActPositionShortageAllocationMapper.class)
public abstract class ShortageAllocationMapper
        extends AbstractEntityMapper<ShortageAllocation, ShortageAllocationDto, UUID>
        implements DtoMapper<ShortageAllocation, ShortageAllocationDto> {

    @Override
    @FullMapping
    @Mapping(target = "inventoryPosition", ignore = true)
    public abstract ShortageAllocation mapToEntity(ShortageAllocationDto dto);
}
