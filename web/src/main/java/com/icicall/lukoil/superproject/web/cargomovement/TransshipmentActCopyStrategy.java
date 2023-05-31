package com.icicall.lukoil.superproject.web.cargomovement;

import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActDto;
import com.icicall.lukoil.superproject.web.CopyStrategy;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper
public abstract class TransshipmentActCopyStrategy implements CopyStrategy<TransshipmentActDto> {
    @Override
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "volumeWeightRecalculationParams", ignore = true)
    @Mapping(target = "additionalDocuments", ignore = true)
    public abstract TransshipmentActDto copy(TransshipmentActDto source);
}
