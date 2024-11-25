package com.icicall.lukoil.superproject.application.cargoflows;

import com.icicall.lukoil.superproject.application.AbstractEntityMapper;
import com.icicall.lukoil.superproject.application.DtoMapper;
import com.icicall.lukoil.superproject.application.businessoperations.BusinessOperationMapper;
import com.icicall.lukoil.superproject.application.counterparties.CounterpartyMapper;
import com.icicall.lukoil.superproject.application.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeMapper;
import com.icicall.lukoil.superproject.application.routenodes.RouteNodeMapper;
import com.icicall.lukoil.superproject.application.salesplaces.SalesPlacesMapper;
import com.icicall.lukoil.superproject.common.web.cargoflows.CargoFlowDto;
import com.icicall.lukoil.superproject.domain.main.cargoflows.CargoFlow;
import org.mapstruct.Mapper;

import java.util.UUID;

@Mapper(uses = {
        CounterpartyMapper.class,
        RouteNodeMapper.class,
        SalesPlacesMapper.class,
        BusinessOperationMapper.class,
        MaterialTechnicalResourceNodeMapper.class
})
public abstract class CargoFlowMapper
        extends AbstractEntityMapper<CargoFlow, CargoFlowDto, UUID>
        implements DtoMapper<CargoFlow, CargoFlowDto> {

    @Override
    protected CargoFlow newInstance() {
        return new CargoFlow();
    }
}
