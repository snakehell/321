package com.icicall.lukoil.superproject.application.contracts;

import com.icicall.lukoil.superproject.application.DtoMapper;
import com.icicall.lukoil.superproject.application.supplyconditions.SupplyConditionMapper;
import com.icicall.lukoil.superproject.application.supplydirections.SupplyDirectionMapper;
import com.icicall.lukoil.superproject.common.contracts.IncotermsItemDto;
import com.icicall.lukoil.superproject.domain.main.contracts.IncotermsItem;
import org.mapstruct.Mapper;

@Mapper(uses = {SupplyDirectionMapper.class, SupplyConditionMapper.class})
public abstract class IncotermsMapper implements DtoMapper<IncotermsItem, IncotermsItemDto> {
}
