package com.icicall.lukoil.superproject.application.transshipmentacts;

import com.icicall.lukoil.superproject.application.AbstractEntityMapper;
import com.icicall.lukoil.superproject.application.DtoMapper;
import com.icicall.lukoil.superproject.application.FullMapping;
import com.icicall.lukoil.superproject.application.additionaldocuments.AdditionalDocumentMapper;
import com.icicall.lukoil.superproject.application.amounts.AmountMapper;
import com.icicall.lukoil.superproject.application.contracts.ContractMapper;
import com.icicall.lukoil.superproject.application.contracts.ContractPositionMapper;
import com.icicall.lukoil.superproject.application.contracts.IncotermsMapper;
import com.icicall.lukoil.superproject.application.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeMapper;
import com.icicall.lukoil.superproject.application.routenodes.RouteNodeMapper;
import com.icicall.lukoil.superproject.application.shipmentconditions.ShipmentConditionMapper;
import com.icicall.lukoil.superproject.application.supplyconditions.SupplyConditionMapper;
import com.icicall.lukoil.superproject.application.supplydirections.SupplyDirectionMapper;
import com.icicall.lukoil.superproject.application.tankers.TankerMapper;
import com.icicall.lukoil.superproject.application.transshipmentacttypes.TransshipmentActTypeMapper;
import com.icicall.lukoil.superproject.application.volumeweightrecalculationparams.VolumeWeightRecalculationParamMapper;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActDto.TransshipmentActDtoBuilder;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentAct;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.util.UUID;

@Mapper(uses = {
        MaterialTechnicalResourceNodeMapper.class,
        ShipmentConditionMapper.class,
        RouteNodeMapper.class,
        TankerMapper.class,
        AmountMapper.class,
        ContractMapper.class,
        ContractPositionMapper.class,
        IncotermsMapper.class,
        TransshipmentActPositionMapper.class,
        VolumeWeightRecalculationParamMapper.class,
        AdditionalDocumentMapper.class,
        TransshipmentActTypeMapper.class,
        SupplyConditionMapper.class,
        SupplyDirectionMapper.class
})
public abstract class TransshipmentActMapper extends AbstractEntityMapper<TransshipmentAct, TransshipmentActDto, UUID>
        implements DtoMapper<TransshipmentAct, TransshipmentActDto> {

    @Override
    @Mapping(target = "approvalStatus", source = "approval.status")
    @Mapping(target = "approvalStatusTimestamp", source = "approval.timestamp")
    @Mapping(target = "salesContract", source = "salesContractPosition.contract")
    public abstract TransshipmentActDto mapToDto(TransshipmentAct entity);

    @Override
    @FullMapping
    @Mapping(target = "approval.status", source = "approvalStatus")
    @Mapping(target = "approval.timestamp", source = "approvalStatusTimestamp")
    @Mapping(target = "positions", qualifiedBy = FullMapping.class)
    @Mapping(target = "volumeWeightRecalculationParams", qualifiedBy = FullMapping.class)
    @Mapping(target = "additionalDocuments", qualifiedBy = FullMapping.class)
    public abstract TransshipmentAct mapToEntity(TransshipmentActDto dto);

    @AfterMapping
    protected TransshipmentActDto bind(@MappingTarget TransshipmentActDtoBuilder transshipmentActBuilder) {
        TransshipmentActDto transshipmentActDto = transshipmentActBuilder.build();
        transshipmentActDto.getPositions()
                .forEach(p -> p.setTransshipmentAct(transshipmentActDto));
        return transshipmentActDto;
    }

    @AfterMapping
    protected TransshipmentAct bind(@MappingTarget TransshipmentAct transshipmentAct) {
        transshipmentAct.getPositions()
                .forEach(p -> p.setTransshipmentAct(transshipmentAct));
        transshipmentAct.getVolumeWeightRecalculationParams()
                .forEach(v -> v.setTransshipmentAct(transshipmentAct));
        transshipmentAct.getAdditionalDocuments()
                .forEach(v -> v.setTransshipmentAct(transshipmentAct));
        return transshipmentAct;
    }
}
