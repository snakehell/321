package com.icicall.lukoil.superproject.application.transshipmentacts;

import com.icicall.lukoil.superproject.application.AbstractEntityMapper;
import com.icicall.lukoil.superproject.application.DtoMapper;
import com.icicall.lukoil.superproject.application.amounts.AmountMapper;
import com.icicall.lukoil.superproject.application.contracts.ContractMapper;
import com.icicall.lukoil.superproject.application.contracts.ContractPositionMapper;
import com.icicall.lukoil.superproject.application.inventories.InventoryPositionMapper;
import com.icicall.lukoil.superproject.application.planbatches.PlanBatchMapper;
import com.icicall.lukoil.superproject.application.shipments.ShipmentMapper;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActPositionDto;
import com.icicall.lukoil.superproject.common.web.inventories.InventoryDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadPositionDto;
import com.icicall.lukoil.superproject.domain.main.inventories.Inventory;
import com.icicall.lukoil.superproject.domain.main.tankerloads.Tankerload;
import com.icicall.lukoil.superproject.domain.main.tankerloads.TankerloadPosition;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentActPosition;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.util.UUID;

@Mapper(uses = {
        TransshipmentActShortMapper.class,
        ShipmentMapper.class,
        ContractMapper.class,
        ContractPositionMapper.class,
        PlanBatchMapper.class,
        AmountMapper.class,
        InventoryPositionMapper.class,
})
public abstract class TransshipmentActPositionMapper
        extends AbstractEntityMapper<TransshipmentActPosition, TransshipmentActPositionDto, UUID>
        implements DtoMapper<TransshipmentActPosition, TransshipmentActPositionDto> {

    @Mapping(target = "transshipmentAct", ignore = true)
    @Mapping(target = "inventorySurplus", source = "inventoryPositionSurplus.inventory",
            qualifiedByName = "extractInventory")
    public abstract TransshipmentActPositionDto mapToDto(TransshipmentActPosition entity);

    @Mapping(target = "transshipmentAct", ignore = true)
    public abstract TransshipmentActPosition mapToEntity(TransshipmentActPositionDto dto);

    @Mapping(target = "tankerloadPositions", ignore = true)
    @Mapping(target = "loadingInstructions", ignore = true)
    protected abstract TankerloadDto mapToTankerloadDto(Tankerload entity);

    @Mapping(target = "tankerload", ignore = true)
    protected abstract TankerloadPosition mapToTankerloadPosition(TankerloadPositionDto tankerloadPositionDto);

    @Mapping(target = "planBatch", ignore = true)
    protected abstract TankerloadPositionDto mapToTankerloadPositionDto(TankerloadPosition entity);

    @Mapping(target = "tankerloadPositions", ignore = true)
    @Mapping(target = "loadingInstructions", ignore = true)
    protected abstract Tankerload mapToTankerload(TankerloadDto tankerloadDto);

    @Named("extractInventory")
    InventoryDto extractInventory(Inventory inventory) {
        if (inventory == null) {
            return null;
        }

        return InventoryDto.builder()
                .number(inventory.getNumber())
                .date(inventory.getDate())
                .build();
    }

    @Override
    protected TransshipmentActPosition newInstance() {
        return new TransshipmentActPosition();
    }
}
