package com.icicall.lukoil.superproject.application.transshipmentacts;

import com.icicall.lukoil.superproject.application.AbstractEntityMapper;
import com.icicall.lukoil.superproject.application.DtoMapper;
import com.icicall.lukoil.superproject.application.amounts.AmountMapper;
import com.icicall.lukoil.superproject.application.shipments.ShipmentMapper;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActPositionDto;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentAct;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentActPosition;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.UUID;

@Mapper(uses = {
        ShipmentMapper.class,
        AmountMapper.class
})
public abstract class TransshipmentActPositionShortageAllocationMapper
        extends AbstractEntityMapper<TransshipmentActPosition, TransshipmentActPositionDto, UUID>
        implements DtoMapper<TransshipmentActPosition, TransshipmentActPositionDto> {

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id")
    @Mapping(target = "transshipmentAct")
    @Mapping(target = "shipment")
    @Mapping(target = "amount")
    public abstract TransshipmentActPositionDto mapToDto(TransshipmentActPosition entity);

    @BeanMapping(ignoreByDefault = true)
    public abstract TransshipmentActPosition mapToEntity(TransshipmentActPositionDto dto);

    @Override
    protected TransshipmentActPosition newInstance() {
        return new TransshipmentActPosition();
    }

    @Mapping(target = "positions", ignore = true)
    protected abstract TransshipmentActDto transshipmentActToTransshipmentActDto(TransshipmentAct transshipmentAct);
}
