package com.icicall.lukoil.superproject.application.transshipmentacts;

import com.icicall.lukoil.superproject.application.AbstractEntityMapper;
import com.icicall.lukoil.superproject.application.FullMapping;
import com.icicall.lukoil.superproject.application.amounts.AmountMapper;
import com.icicall.lukoil.superproject.application.contracts.ContractMapper;
import com.icicall.lukoil.superproject.application.contracts.ContractPositionMapper;
import com.icicall.lukoil.superproject.application.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeMapper;
import com.icicall.lukoil.superproject.application.routenodes.RouteNodeMapper;
import com.icicall.lukoil.superproject.application.shipmentconditions.ShipmentConditionMapper;
import com.icicall.lukoil.superproject.application.tankers.TankerMapper;
import com.icicall.lukoil.superproject.application.transshipmentacttypes.TransshipmentActTypeMapper;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActDto;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentAct;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.UUID;

@Mapper(uses = {
        MaterialTechnicalResourceNodeMapper.class,
        ShipmentConditionMapper.class,
        RouteNodeMapper.class,
        TankerMapper.class,
        AmountMapper.class,
        TransshipmentActTypeMapper.class,
        TransshipmentActPositionShortMapper.class,
        ContractMapper.class,
        ContractPositionMapper.class
})
public abstract class TransshipmentActShortMapper
        extends AbstractEntityMapper<TransshipmentAct, TransshipmentActDto, UUID> {
    @Mapping(target = "volumeWeightRecalculationParams", ignore = true)
    @Mapping(target = "additionalAmounts", ignore = true)
    @Mapping(target = "lastChangeTimestamp", ignore = true)
    @Mapping(target = "additionalDocuments", ignore = true)
    @Mapping(target = "salesContractPosition", ignore = true)
    @Mapping(target = "salesContractSupplyCondition", ignore = true)
    @Mapping(target = "salesContractSupplyDirection", ignore = true)
    abstract TransshipmentActDto mapToShortVersionDto(TransshipmentAct entity);

    @Override
    @FullMapping
    @Mapping(target = "positions", ignore = true)
    @Mapping(target = "volumeWeightRecalculationParams", ignore = true)
    @Mapping(target = "additionalAmounts", ignore = true)
    @Mapping(target = "lastChangeTimestamp", ignore = true)
    @Mapping(target = "additionalDocuments", ignore = true)
    @Mapping(target = "salesContractPosition", ignore = true)
    @Mapping(target = "salesContractSupplyCondition", ignore = true)
    @Mapping(target = "salesContractSupplyDirection", ignore = true)
    public abstract TransshipmentAct mapToEntity(TransshipmentActDto dto);
}
