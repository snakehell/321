package com.icicall.lukoil.superproject.application.volumeweightrecalculationparams;

import com.icicall.lukoil.superproject.common.web.volumeweightrecalculationparams.VolumeWeightRecalculationParamDto;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.VolumeWeightRecalculationParam;
import org.mapstruct.Mapper;

@Mapper
public abstract class VolumeWeightRecalculationParamMapper {
    abstract VolumeWeightRecalculationParamDto mapToDto(VolumeWeightRecalculationParam entity);

    abstract VolumeWeightRecalculationParam mapTToEntity(VolumeWeightRecalculationParamDto dto);
}
