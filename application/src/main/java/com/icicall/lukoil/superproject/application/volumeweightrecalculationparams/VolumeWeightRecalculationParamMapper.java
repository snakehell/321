package com.icicall.lukoil.superproject.application.volumeweightrecalculationparams;

import com.icicall.lukoil.superproject.application.AbstractEntityMapper;
import com.icicall.lukoil.superproject.application.DtoMapper;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.VolumeWeightRecalculationParamDto;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.VolumeWeightRecalculationParam;
import org.mapstruct.Mapper;

import java.util.UUID;

@Mapper
public abstract class VolumeWeightRecalculationParamMapper
        extends AbstractEntityMapper<VolumeWeightRecalculationParam, VolumeWeightRecalculationParamDto, UUID>
        implements DtoMapper<VolumeWeightRecalculationParam, VolumeWeightRecalculationParamDto> {
    @Override
    protected VolumeWeightRecalculationParam newInstance() {
        return new VolumeWeightRecalculationParam();
    }
}
