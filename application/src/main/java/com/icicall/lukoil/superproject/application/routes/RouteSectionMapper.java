package com.icicall.lukoil.superproject.application.routes;

import com.icicall.lukoil.superproject.application.AbstractEntityMapper;
import com.icicall.lukoil.superproject.application.DtoMapper;
import com.icicall.lukoil.superproject.application.tariffsections.TariffSectionMapper;
import com.icicall.lukoil.superproject.common.web.routes.RouteSectionDto;
import com.icicall.lukoil.superproject.domain.main.routes.RouteSection;
import org.mapstruct.Mapper;

import java.util.UUID;

@Mapper(uses = {TariffSectionMapper.class})
public abstract class RouteSectionMapper
        extends AbstractEntityMapper<RouteSection, RouteSectionDto, UUID>
        implements DtoMapper<RouteSection, RouteSectionDto> {

    @Override
    protected RouteSection newInstance() {
        return new RouteSection();
    }
}
