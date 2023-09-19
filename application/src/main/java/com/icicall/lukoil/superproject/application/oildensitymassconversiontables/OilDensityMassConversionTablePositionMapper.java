package com.icicall.lukoil.superproject.application.oildensitymassconversiontables;

import com.icicall.lukoil.superproject.application.DtoMapper;
import com.icicall.lukoil.superproject.common.web.oildensitymassconversiontables.OilDensityMassConversionTablePositionDto;
import com.icicall.lukoil.superproject.domain.main.oildensitymassconversiontables.OilDensityMassConversionTablePosition;
import org.mapstruct.Mapper;

@Mapper
public abstract class OilDensityMassConversionTablePositionMapper
        implements DtoMapper<OilDensityMassConversionTablePosition, OilDensityMassConversionTablePositionDto> {
}
