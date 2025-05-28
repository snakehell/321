package com.icicall.lukoil.superproject.web.plannedorders;

import com.icicall.lukoil.superproject.common.web.plannedorders.ProducerRouteNodeDto;
import com.icicall.lukoil.superproject.web.CopyStrategy;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper
public abstract class ProducerRouteNodeCopyStrategy implements CopyStrategy<ProducerRouteNodeDto> {

    @Override
    @Mapping(target = "id", ignore = true)
    public abstract ProducerRouteNodeDto copy(ProducerRouteNodeDto source);
}
