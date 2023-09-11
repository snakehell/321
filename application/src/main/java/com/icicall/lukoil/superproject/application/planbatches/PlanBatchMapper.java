package com.icicall.lukoil.superproject.application.planbatches;

import com.icicall.lukoil.superproject.application.AbstractEntityMapper;
import com.icicall.lukoil.superproject.application.DtoMapper;
import com.icicall.lukoil.superproject.application.amounts.AmountMapper;
import com.icicall.lukoil.superproject.application.businessoperations.BusinessOperationMapper;
import com.icicall.lukoil.superproject.application.contracts.ContractMapper;
import com.icicall.lukoil.superproject.application.contracts.ContractPositionMapper;
import com.icicall.lukoil.superproject.application.counterparties.CounterpartyMapper;
import com.icicall.lukoil.superproject.application.customcargodeclarations.CustomCargoDeclarationMapper;
import com.icicall.lukoil.superproject.application.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeMapper;
import com.icicall.lukoil.superproject.application.oiltypes.OilTypeMapper;
import com.icicall.lukoil.superproject.application.routenodes.RouteNodeMapper;
import com.icicall.lukoil.superproject.application.salesplaces.SalesPlacesMapper;
import com.icicall.lukoil.superproject.application.shipmentconditions.ShipmentConditionMapper;
import com.icicall.lukoil.superproject.application.subsoiltractvolumes.SubsoilTractVolumeMapper;
import com.icicall.lukoil.superproject.application.supplydirections.SupplyDirectionMapper;
import com.icicall.lukoil.superproject.application.tankers.TankerMapper;
import com.icicall.lukoil.superproject.application.transportationorders.TransportationOrderMapper;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadPositionDto;
import com.icicall.lukoil.superproject.domain.main.planbatches.PlanBatch;
import com.icicall.lukoil.superproject.domain.main.tankerloads.Tankerload;
import com.icicall.lukoil.superproject.domain.main.tankerloads.TankerloadPosition;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(uses = {
        BusinessOperationMapper.class,
        OilTypeMapper.class,
        MaterialTechnicalResourceNodeMapper.class,
        ContractMapper.class,
        ContractPositionMapper.class,
        SupplyDirectionMapper.class,
        RouteNodeMapper.class,
        CounterpartyMapper.class,
        ShipmentConditionMapper.class,
        TransportationOrderMapper.class,
        TankerMapper.class,
        AmountMapper.class,
        CustomCargoDeclarationMapper.class,
        SubsoilTractVolumeMapper.class,
        SalesPlacesMapper.class
})
public abstract class PlanBatchMapper extends AbstractEntityMapper<PlanBatch, PlanBatchDto, Integer>
        implements DtoMapper<PlanBatch, PlanBatchDto> {

    @Override
    @Mapping(target = "planBatchType", source = "businessOperation.planBatchType")
    @Mapping(target = "approvalStatus", source = "approval.status")
    @Mapping(target = "approvalStatusTimestamp", source = "approval.timestamp")
    public abstract PlanBatchDto mapToDto(PlanBatch entity);

    @Override
    @Mapping(target = "approval.status", source = "approvalStatus")
    @Mapping(target = "approval.timestamp", source = "approvalStatusTimestamp")
    @Mapping(target = "tankerload", ignore = true)
    @Mapping(target = "tankerloadPositions", ignore = true)
    public abstract PlanBatch mapToEntity(PlanBatchDto dto);

    @Override
    protected PlanBatch newInstance() {
        return new PlanBatch();
    }

    @Mapping(target = "loadingInstruction", ignore = true)
    @Mapping(target = "tankerloadPositions", ignore = true)
    @Mapping(target = "loadingInstructions", ignore = true)
    protected abstract TankerloadDto mapToTankerloadDto(Tankerload entity);

    @Mapping(target = "planBatch", ignore = true)
    protected abstract TankerloadPositionDto tankerloadPositionToTankerloadPositionDto(
            TankerloadPosition tankerloadPosition);

    @AfterMapping
    protected PlanBatchDto bind(@MappingTarget PlanBatchDto.PlanBatchDtoBuilder builder) {
        PlanBatchDto planBatchDto = builder.build();
        planBatchDto.getTankerloadPositions()
                .forEach(p -> p.setPlanBatch(planBatchDto));
        return planBatchDto;
    }

    @AfterMapping
    public void unbind(PlanBatchDto source, @MappingTarget PlanBatch planBatch) {
        planBatch.getTankerloadPositions().clear();
    }
}
