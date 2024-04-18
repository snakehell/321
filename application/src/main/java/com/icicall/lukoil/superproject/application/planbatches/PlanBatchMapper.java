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
import com.icicall.lukoil.superproject.application.responsiblepersons.authorities.AuthorityDocumentFullMapper;
import com.icicall.lukoil.superproject.application.routenodes.RouteNodeMapper;
import com.icicall.lukoil.superproject.application.salesplaces.SalesPlacesMapper;
import com.icicall.lukoil.superproject.application.shipmentconditions.ShipmentConditionMapper;
import com.icicall.lukoil.superproject.application.shippingdocuments.ShippingDocumentMapper;
import com.icicall.lukoil.superproject.application.subsoiltractvolumes.SubsoilTractVolumeMapper;
import com.icicall.lukoil.superproject.application.supplydirections.SupplyDirectionMapper;
import com.icicall.lukoil.superproject.application.tankers.TankerMapper;
import com.icicall.lukoil.superproject.application.transportationorders.TransportationOrderMapper;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadDto;
import com.icicall.lukoil.superproject.domain.main.planbatches.PlanBatch;
import com.icicall.lukoil.superproject.domain.main.tankerloads.Tankerload;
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
        ShippingDocumentMapper.class,
        TankerMapper.class,
        AmountMapper.class,
        CustomCargoDeclarationMapper.class,
        SubsoilTractVolumeMapper.class,
        SalesPlacesMapper.class,
        RelatedPlanBatchMapper.class,
        AuthorityDocumentFullMapper.class
})
public abstract class PlanBatchMapper extends AbstractEntityMapper<PlanBatch, PlanBatchDto, Integer>
        implements DtoMapper<PlanBatch, PlanBatchDto> {

    @Override
    @Mapping(target = "planBatchType", source = "businessOperation.planBatchType")
    public abstract PlanBatchDto mapToDto(PlanBatch entity);

    @Override
    @Mapping(target = "shippingDocument", ignore = true)
    public abstract PlanBatch mapToEntity(PlanBatchDto dto);

    @Override
    protected PlanBatch newInstance() {
        return new PlanBatch();
    }

    @Mapping(target = "tankerloadPositions", ignore = true)
    @Mapping(target = "loadingInstructions", ignore = true)
    protected abstract TankerloadDto mapToTankerloadDto(Tankerload entity);

    @Mapping(target = "tankerloadPositions", ignore = true)
    @Mapping(target = "loadingInstructions", ignore = true)
    protected abstract Tankerload mapToTankerload(TankerloadDto tankerloadDto);

    @AfterMapping
    protected PlanBatchDto bind(@MappingTarget PlanBatchDto.PlanBatchDtoBuilder planBatchDtoBuilder) {
        PlanBatchDto planBatchDto = planBatchDtoBuilder.build();

        planBatchDto.getChildPlanBatches()
                .forEach(child -> child.setParentPlanBatch(planBatchDto));

        return planBatchDto;
    }

    @AfterMapping
    protected PlanBatch bind(@MappingTarget PlanBatch planBatch) {
        planBatch.getChildPlanBatches()
                        .forEach(child -> child.setParentPlanBatch(planBatch));

        return planBatch;
    }
}
