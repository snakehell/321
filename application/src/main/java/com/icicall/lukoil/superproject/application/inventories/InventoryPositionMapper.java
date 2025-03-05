package com.icicall.lukoil.superproject.application.inventories;

import com.icicall.lukoil.superproject.application.AbstractEntityMapper;
import com.icicall.lukoil.superproject.application.DtoMapper;
import com.icicall.lukoil.superproject.application.amounts.AmountMapper;
import com.icicall.lukoil.superproject.application.contracts.ContractMapper;
import com.icicall.lukoil.superproject.application.counterparties.CounterpartyMapper;
import com.icicall.lukoil.superproject.application.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeMapper;
import com.icicall.lukoil.superproject.common.web.inventories.InventoryPositionDto;
import com.icicall.lukoil.superproject.domain.main.inventories.InventoryPosition;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.util.UUID;

@Mapper(uses = {
        MaterialTechnicalResourceNodeMapper.class,
        CounterpartyMapper.class,
        ContractMapper.class,
        AmountMapper.class,
        ShortageAllocationMapper.class
})
public abstract class InventoryPositionMapper
        extends AbstractEntityMapper<InventoryPosition, InventoryPositionDto, UUID>
        implements DtoMapper<InventoryPosition, InventoryPositionDto> {

    @Mapping(target = "inventory", ignore = true)
    public abstract InventoryPositionDto mapToDto(InventoryPosition entity);

    @Mapping(target = "inventory", ignore = true)
    public abstract InventoryPosition mapToEntity(InventoryPositionDto dto);

    @Override
    protected InventoryPosition newInstance() {
        return new InventoryPosition();
    }

    @AfterMapping
    protected InventoryPositionDto bind(@MappingTarget InventoryPositionDto.InventoryPositionDtoBuilder builder) {
        InventoryPositionDto dto = builder.build();

        dto.getShortageAllocations()
                .forEach(sa -> sa.setInventoryPosition(dto));

        return dto;
    }

    @AfterMapping
    protected InventoryPosition bind(@MappingTarget InventoryPosition inventoryPosition) {
        inventoryPosition.getShortageAllocations()
                .forEach(sa -> sa.setInventoryPosition(inventoryPosition));

        return inventoryPosition;
    }
}
