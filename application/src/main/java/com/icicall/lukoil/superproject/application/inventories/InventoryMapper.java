package com.icicall.lukoil.superproject.application.inventories;

import com.icicall.lukoil.superproject.application.AbstractEntityMapper;
import com.icicall.lukoil.superproject.application.DtoMapper;
import com.icicall.lukoil.superproject.application.FullMapping;
import com.icicall.lukoil.superproject.application.routenodes.RouteNodeMapper;
import com.icicall.lukoil.superproject.common.web.inventories.InventoryDto;
import com.icicall.lukoil.superproject.domain.main.inventories.Inventory;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.util.UUID;

@Mapper(uses = {
        RouteNodeMapper.class,
        InventoryPositionMapper.class
})
public abstract class InventoryMapper extends AbstractEntityMapper<Inventory, InventoryDto, UUID>
        implements DtoMapper<Inventory, InventoryDto> {

    @Override
    @Mapping(target = "approvalStatus", source = "approval.status")
    @Mapping(target = "approvalStatusTimestamp", source = "approval.timestamp")
    public abstract InventoryDto mapToDto(Inventory entity);

    @Override
    @FullMapping
    @Mapping(target = "approval.status", source = "approvalStatus")
    @Mapping(target = "approval.timestamp", source = "approvalStatusTimestamp")
    @Mapping(target = "positions", qualifiedBy = FullMapping.class)
    public abstract Inventory mapToEntity(InventoryDto dto);

    @AfterMapping
    protected InventoryDto bind(@MappingTarget InventoryDto.InventoryDtoBuilder inventoryDtoBuilder) {
        InventoryDto inventoryDto = inventoryDtoBuilder.build();
        inventoryDto.getPositions()
                .forEach(p -> p.setInventory(inventoryDto));
        return inventoryDto;
    }

    @AfterMapping
    protected Inventory bind(@MappingTarget Inventory inventory) {
        inventory.getPositions()
                .forEach(p -> p.setInventory(inventory));
        return inventory;
    }
}
