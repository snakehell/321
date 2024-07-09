package com.icicall.lukoil.superproject.application.inventories;

import com.icicall.lukoil.superproject.application.AbstractEntityMapper;
import com.icicall.lukoil.superproject.application.DtoMapper;
import com.icicall.lukoil.superproject.application.amounts.AmountMapper;
import com.icicall.lukoil.superproject.application.contracts.ContractMapper;
import com.icicall.lukoil.superproject.application.counterparties.CounterpartyMapper;
import com.icicall.lukoil.superproject.application.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeMapper;
import com.icicall.lukoil.superproject.common.web.inventories.InventoryPositionDto;
import com.icicall.lukoil.superproject.domain.main.inventories.InventoryPosition;
import org.mapstruct.Mapper;

import java.util.UUID;

@Mapper(uses = {
        MaterialTechnicalResourceNodeMapper.class,
        CounterpartyMapper.class,
        ContractMapper.class,
        AmountMapper.class,
        InventoryMapper.class
})
public abstract class InventoryPositionFullMapper
        extends AbstractEntityMapper<InventoryPosition, InventoryPositionDto, UUID>
        implements DtoMapper<InventoryPosition, InventoryPositionDto> {

    @Override
    protected InventoryPosition newInstance() {
        return new InventoryPosition();
    }
}
