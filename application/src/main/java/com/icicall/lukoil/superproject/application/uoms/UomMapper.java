package com.icicall.lukoil.superproject.application.uoms;

import com.icicall.lukoil.superproject.application.DtoMapper;
import com.icicall.lukoil.superproject.common.web.uoms.UomDto;
import com.icicall.lukoil.superproject.domain.main.uoms.Uom;
import org.mapstruct.Mapper;

@Mapper
public abstract class UomMapper implements DtoMapper<Uom, UomDto> {
}
