package com.icicall.lukoil.superproject.application.planbatches;

import com.icicall.lukoil.superproject.application.AbstractEntityMapper;
import com.icicall.lukoil.superproject.application.DtoMapper;
import com.icicall.lukoil.superproject.application.FullMapping;
import com.icicall.lukoil.superproject.application.amounts.AmountMapper;
import com.icicall.lukoil.superproject.application.businessoperations.BusinessOperationMapper;
import com.icicall.lukoil.superproject.application.cargoflows.CargoFlowMapper;
import com.icicall.lukoil.superproject.application.contracts.ContractMapper;
import com.icicall.lukoil.superproject.application.contracts.ContractPositionMapper;
import com.icicall.lukoil.superproject.application.counterparties.CounterpartyMapper;
import com.icicall.lukoil.superproject.application.countries.CountryMapper;
import com.icicall.lukoil.superproject.application.customcargodeclarations.CustomCargoDeclarationMapper;
import com.icicall.lukoil.superproject.application.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeMapper;
import com.icicall.lukoil.superproject.application.oiltypes.OilTypeMapper;
import com.icicall.lukoil.superproject.application.responsiblepersons.authorities.AuthorityDocumentFullMapper;
import com.icicall.lukoil.superproject.application.routenodes.RouteNodeMapper;
import com.icicall.lukoil.superproject.application.salesplaces.SalesPlacesMapper;
import com.icicall.lukoil.superproject.application.shipmentconditions.ShipmentConditionMapper;
import com.icicall.lukoil.superproject.application.shippingdocuments.ShippingDocumentMapper;
import com.icicall.lukoil.superproject.application.subsoiltractvolumes.SubsoilTractVolumeMapper;
import com.icicall.lukoil.superproject.application.supplyconditions.SupplyConditionMapper;
import com.icicall.lukoil.superproject.application.supplydirections.SupplyDirectionMapper;
import com.icicall.lukoil.superproject.application.tankerloads.TankerloadShortMapper;
import com.icicall.lukoil.superproject.application.tankers.TankerMapper;
import com.icicall.lukoil.superproject.application.transportationorders.TransportationOrderMapper;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchDto;
import com.icicall.lukoil.superproject.domain.main.planbatches.PlanBatch;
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
        AuthorityDocumentFullMapper.class,
        CargoFlowMapper.class,
        SupplyConditionMapper.class,
        CountryMapper.class,
        TankerloadShortMapper.class
})
public abstract class PlanBatchMapper extends AbstractEntityMapper<PlanBatch, PlanBatchDto, Integer>
        implements DtoMapper<PlanBatch, PlanBatchDto> {

    @Override
    @Mapping(target = "planBatchType", source = "businessOperation.planBatchType")
    public abstract PlanBatchDto mapToDto(PlanBatch entity);

    @Override
    @FullMapping
    @Mapping(target = "shippingDocument", ignore = true)
    @Mapping(target = "transportationOrder", qualifiedBy = FullMapping.class)
    @Mapping(target = "childPlanBatches", qualifiedBy = FullMapping.class)
    @Mapping(target = "subsoilTractVolumes", qualifiedBy = FullMapping.class)
    public abstract PlanBatch mapToEntity(PlanBatchDto dto);

    @AfterMapping
    protected PlanBatch bind(@MappingTarget PlanBatch planBatch) {
        planBatch.getChildPlanBatches()
                        .forEach(child -> child.setParentPlanBatch(planBatch));

        return planBatch;
    }
}
