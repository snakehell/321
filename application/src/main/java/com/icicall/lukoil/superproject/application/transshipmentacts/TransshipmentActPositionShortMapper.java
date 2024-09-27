package com.icicall.lukoil.superproject.application.transshipmentacts;

import com.icicall.lukoil.superproject.application.DtoMapper;
import com.icicall.lukoil.superproject.application.amounts.AmountMapper;
import com.icicall.lukoil.superproject.application.inventories.InventoryPositionMapper;
import com.icicall.lukoil.superproject.application.shipments.ShipmentMapper;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActPositionDto;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentActPosition;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(uses = {
        ShipmentMapper.class,
        AmountMapper.class,
        InventoryPositionMapper.class
})
public abstract class TransshipmentActPositionShortMapper
        implements DtoMapper<TransshipmentActPosition, TransshipmentActPositionDto> {

    @Mapping(target = "transshipmentAct", ignore = true)
    @Mapping(target = "previousTransshipmentAct", ignore = true)
    @Mapping(target = "containerNumber", ignore = true)
    @Mapping(target = "planBatch", ignore = true)
    @Mapping(target = "tankerloadPosition", ignore = true)
    @Mapping(target = "routeChangeIndicator", ignore = true)
    @Mapping(target = "customsCargoDeclaration", ignore = true)
    public abstract TransshipmentActPositionDto mapToDto(TransshipmentActPosition entity);
}
