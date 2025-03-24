package com.icicall.lukoil.superproject.web.inventories;

import com.icicall.lukoil.superproject.common.web.inventories.ShortageAllocationDto;
import com.icicall.lukoil.superproject.web.CopyStrategy;
import org.mapstruct.Mapper;

@Mapper
public abstract class ShortageAllocationCopyStrategy implements CopyStrategy<ShortageAllocationDto> {
}
