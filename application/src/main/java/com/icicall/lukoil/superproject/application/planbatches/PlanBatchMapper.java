package com.icicall.lukoil.superproject.application.planbatches;

import com.icicall.lukoil.superproject.application.AbstractEntityMapper;
import com.icicall.lukoil.superproject.application.DtoMapper;
import com.icicall.lukoil.superproject.application.businessoperations.BusinessOperationMapper;
import com.icicall.lukoil.superproject.application.contracts.ContractMapper;
import com.icicall.lukoil.superproject.application.contracts.ContractPositionMapper;
import com.icicall.lukoil.superproject.application.counterparties.CounterpartyMapper;
import com.icicall.lukoil.superproject.application.materialtechnicalresources.MaterialTechnicalResourceMapper;
import com.icicall.lukoil.superproject.application.oiltypes.OilTypeMapper;
import com.icicall.lukoil.superproject.application.routenodes.RouteNodeMapper;
import com.icicall.lukoil.superproject.application.shipmentconditions.ShipmentConditionMapper;
import com.icicall.lukoil.superproject.application.supplydirections.SupplyDirectionMapper;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchDto;
import com.icicall.lukoil.superproject.domain.main.planbatches.PlanBatch;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(uses = {
        BusinessOperationMapper.class,
        OilTypeMapper.class,
        MaterialTechnicalResourceMapper.class,
        ContractMapper.class,
        ContractPositionMapper.class,
        SupplyDirectionMapper.class,
        RouteNodeMapper.class,
        CounterpartyMapper.class,
        ShipmentConditionMapper.class
})
public abstract class PlanBatchMapper extends AbstractEntityMapper<PlanBatch, PlanBatchDto, Integer>
        implements DtoMapper<PlanBatch, PlanBatchDto> {
    @Mapping(target = "number", source = "externalCode")
    public abstract PlanBatchDto mapToDto(PlanBatch entity);

    @Override
    protected PlanBatch newInstance() {
        return new PlanBatch();
    }
}
