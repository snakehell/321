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
import com.icicall.lukoil.superproject.common.web.planbatches.RelatedPlanBatchDto;
import com.icicall.lukoil.superproject.domain.main.planbatches.PlanBatch;
import com.icicall.lukoil.superproject.domain.main.planbatches.RelatedPlanBatch;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.UUID;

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
        AuthorityDocumentFullMapper.class
})
public abstract class RelatedPlanBatchMapper extends AbstractEntityMapper<RelatedPlanBatch, RelatedPlanBatchDto, UUID>
        implements DtoMapper<RelatedPlanBatch, RelatedPlanBatchDto> {
    @Mapping(target = "parentPlanBatch", ignore = true)
    @Mapping(target = "childPlanBatch.shippingDocument", ignore = true)
    public abstract RelatedPlanBatch mapToEntity(RelatedPlanBatchDto dto);

    @Mapping(target = "parentPlanBatch", ignore = true)
    public abstract RelatedPlanBatchDto mapToDto(RelatedPlanBatch entity);

    @Mapping(target = "planBatchType", source = "businessOperation.planBatchType")
    @Mapping(target = "subsoilTractVolumes", ignore = true)
    @Mapping(target = "childPlanBatches", ignore = true)
    abstract PlanBatchDto mapToPlanBatchDto(PlanBatch entity);

    @Override
    protected RelatedPlanBatch newInstance() {
        return new RelatedPlanBatch();
    }
}
