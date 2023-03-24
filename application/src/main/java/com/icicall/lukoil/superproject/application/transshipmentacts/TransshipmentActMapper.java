package com.icicall.lukoil.superproject.application.transshipmentacts;

import com.icicall.lukoil.superproject.application.amounts.AmountMapper;
import com.icicall.lukoil.superproject.application.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeMapper;
import com.icicall.lukoil.superproject.application.routenodes.RouteNodeMapper;
import com.icicall.lukoil.superproject.application.shipmentconditions.ShipmentConditionMapper;
import com.icicall.lukoil.superproject.application.tankers.TankerMapper;
import com.icicall.lukoil.superproject.application.volumeweightrecalculationparams.VolumeWeightRecalculationParamMapper;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActDto;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentAct;
import org.mapstruct.Mapper;

@Mapper(uses = {
        MaterialTechnicalResourceNodeMapper.class,
        ShipmentConditionMapper.class,
        RouteNodeMapper.class,
        TankerMapper.class,
        AmountMapper.class,
        TransshipmentActPositionMapper.class,
        VolumeWeightRecalculationParamMapper.class
})
public abstract class TransshipmentActMapper {
    abstract TransshipmentActDto mapToDto(TransshipmentAct entity);
}
