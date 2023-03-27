package com.icicall.lukoil.superproject.application.volumeweightrecalculationparams;

import com.icicall.lukoil.superproject.application.transshipmentacts.TransshipmentActMapper;
import com.icicall.lukoil.superproject.common.web.volumeweightrecalculationparams.VolumeWeightRecalculationParamDto;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.VolumeWeightRecalculationParam;
import org.mapstruct.Mapper;

@Mapper(uses = TransshipmentActMapper.class)
public abstract class VolumeWeightRecalculationParamMapper {
    abstract VolumeWeightRecalculationParamDto mapToDto(VolumeWeightRecalculationParam entity);
}
