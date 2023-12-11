package com.icicall.lukoil.superproject.web.cargomovement;

import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.AdditionalDocumentDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActDto.TransshipmentActDtoBuilder;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActPositionDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.VolumeWeightRecalculationParamDto;
import com.icicall.lukoil.superproject.web.CopyAsNew;
import com.icicall.lukoil.superproject.web.CopyStrategy;
import org.mapstruct.AfterMapping;
import org.mapstruct.IterableMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValueMappingStrategy;

import java.util.List;

@Mapper(uses = {
        TransshipmentActPositionCopyStrategy.class,
        TransshipmentActAdditionalDocumentsCopyStrategy.class,
        TransshipmentActVolumeCopyStrategy.class
})
public abstract class TransshipmentActCopyStrategy implements CopyStrategy<TransshipmentActDto> {
    @Override
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "lastChangeTimestamp", ignore = true)
    @Mapping(target = "approvalStatus", ignore = true)
    @Mapping(target = "approvalStatusTimestamp", ignore = true)
    public abstract TransshipmentActDto copy(TransshipmentActDto source);

    @AfterMapping
    protected TransshipmentActDto bind(@MappingTarget TransshipmentActDtoBuilder transshipmentActBuilder) {
        TransshipmentActDto transshipmentActDto = transshipmentActBuilder.build();
        transshipmentActDto.getPositions()
                .removeIf(TransshipmentActPositionDto::isDeleted);
        transshipmentActDto.getPositions()
                .forEach(p -> p.setTransshipmentAct(transshipmentActDto));
        return transshipmentActDto;
    }

    @IterableMapping(nullValueMappingStrategy = NullValueMappingStrategy.RETURN_DEFAULT, qualifiedBy = CopyAsNew.class)
    abstract List<TransshipmentActPositionDto> copyPositions(List<TransshipmentActPositionDto> positions);

    @IterableMapping(nullValueMappingStrategy = NullValueMappingStrategy.RETURN_DEFAULT)
    abstract List<AdditionalDocumentDto> copyAdditionalDocument(List<AdditionalDocumentDto> additionalDocument);

    @IterableMapping(nullValueMappingStrategy = NullValueMappingStrategy.RETURN_DEFAULT)
    abstract List<VolumeWeightRecalculationParamDto> copyVolWeight(List<VolumeWeightRecalculationParamDto> volWeight);
}
