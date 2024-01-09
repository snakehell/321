package com.icicall.lukoil.superproject.web.cargomovement;

import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.VolumeWeightRecalculationParamDto;
import com.icicall.lukoil.superproject.web.CopyStrategy;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper
public abstract class TransshipmentActVolumeCopyStrategy implements CopyStrategy<VolumeWeightRecalculationParamDto> {

    @Override
    @Mapping(target = "id", ignore = true)
    public abstract VolumeWeightRecalculationParamDto copy(VolumeWeightRecalculationParamDto source);
}
