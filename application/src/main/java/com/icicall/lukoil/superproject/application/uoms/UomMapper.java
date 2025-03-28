package com.icicall.lukoil.superproject.application.uoms;

import com.icicall.lukoil.superproject.application.AbstractEntityMapper;
import com.icicall.lukoil.superproject.application.DtoMapper;
import com.icicall.lukoil.superproject.common.web.uoms.UomDto;
import com.icicall.lukoil.superproject.domain.main.uoms.Uom;
import org.mapstruct.Mapper;

import java.util.UUID;

@Mapper
public abstract class UomMapper extends AbstractEntityMapper<Uom, UomDto, UUID> implements DtoMapper<Uom, UomDto> {
}
