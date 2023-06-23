package com.icicall.lukoil.superproject.application.contracts;

import com.icicall.lukoil.superproject.application.AbstractEntityMapper;
import com.icicall.lukoil.superproject.application.DtoMapper;
import com.icicall.lukoil.superproject.application.supplyconditions.SupplyConditionMapper;
import com.icicall.lukoil.superproject.application.supplydirections.SupplyDirectionMapper;
import com.icicall.lukoil.superproject.common.contracts.IncotermsItemDto;
import com.icicall.lukoil.superproject.domain.main.contracts.IncotermsItem;
import org.mapstruct.Mapper;

import java.util.UUID;

@Mapper(uses = {SupplyDirectionMapper.class, SupplyConditionMapper.class})
public abstract class IncotermsMapper extends AbstractEntityMapper<IncotermsItem, IncotermsItemDto, UUID>
        implements DtoMapper<IncotermsItem, IncotermsItemDto> {
    @Override
    protected IncotermsItem newInstance() {
        return new IncotermsItem();
    }
}
