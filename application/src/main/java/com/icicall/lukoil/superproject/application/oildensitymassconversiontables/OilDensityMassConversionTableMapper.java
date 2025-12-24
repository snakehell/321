package com.icicall.lukoil.superproject.application.oildensitymassconversiontables;

import com.icicall.lukoil.superproject.application.DtoMapper;
import com.icicall.lukoil.superproject.common.web.oildensitymassconversiontables.OilDensityMassConversionTableDto;
import com.icicall.lukoil.superproject.domain.main.oildensitymassconversiontables.OilDensityMassConversionTable;
import org.mapstruct.Mapper;

@Mapper
public abstract class OilDensityMassConversionTableMapper
        implements DtoMapper<OilDensityMassConversionTable, OilDensityMassConversionTableDto> {
}
