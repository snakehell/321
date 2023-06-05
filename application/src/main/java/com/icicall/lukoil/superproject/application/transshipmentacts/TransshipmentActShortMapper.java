package com.icicall.lukoil.superproject.application.transshipmentacts;

import com.icicall.lukoil.superproject.application.amounts.AmountMapper;
import com.icicall.lukoil.superproject.application.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeMapper;
import com.icicall.lukoil.superproject.application.routenodes.RouteNodeMapper;
import com.icicall.lukoil.superproject.application.shipmentconditions.ShipmentConditionMapper;
import com.icicall.lukoil.superproject.application.tankers.TankerMapper;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActDto;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentAct;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(uses = {
        MaterialTechnicalResourceNodeMapper.class,
        ShipmentConditionMapper.class,
        RouteNodeMapper.class,
        TankerMapper.class,
        AmountMapper.class
})
public abstract class TransshipmentActShortMapper {
    @Mapping(target = "positions", ignore = true)
    @Mapping(target = "volumeWeightRecalculationParams", ignore = true)
    @Mapping(target = "amounts", ignore = true)
    @Mapping(target = "lastChangeTimestamp", ignore = true)
    abstract TransshipmentActDto mapToShortVersionDto(TransshipmentAct entity);

    @Mapping(target = "positions", ignore = true)
    @Mapping(target = "volumeWeightRecalculationParams", ignore = true)
    @Mapping(target = "amounts", ignore = true)
    @Mapping(target = "lastChangeTimestamp", ignore = true)
    abstract TransshipmentAct mapToEntity(TransshipmentActDto dto);
}
