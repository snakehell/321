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
import com.icicall.lukoil.superproject.domain.main.planbatches.PlanBatch;
import com.icicall.lukoil.superproject.domain.main.tankerloads.Tankerload;
import org.mapstruct.IterableMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.util.List;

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
    public abstract PlanBatchDto mapToDto(PlanBatch entity);

    @Override
    protected PlanBatch newInstance() {
        return new PlanBatch();
    }

    @Mapping(target = "tankerloadPositions", ignore = true)
    @Mapping(target = "loadingInstructions", ignore = true)
    protected abstract TankerloadDto mapToTankerloadDto(Tankerload entity);

    @Named(value = "shortVersion")
    @Mapping(target = "planBatchType", source = "businessOperation.planBatchType")
    @Mapping(target = "subsoilTractVolumes", ignore = true)
    @Mapping(target = "childPlanBatches", ignore = true)
    @Mapping(target = "parentPlanBatches", ignore = true)
    abstract PlanBatchDto mapToShortVersionDto(PlanBatch entity);

    @IterableMapping(qualifiedByName = "shortVersion")
    protected abstract List<PlanBatchDto> mapToChildPlanBatchesDto(List<PlanBatch> entity);

    @Mapping(target = "tankerloadPositions", ignore = true)
    @Mapping(target = "loadingInstructions", ignore = true)
    protected abstract Tankerload mapToTankerload(TankerloadDto tankerloadDto);
}
