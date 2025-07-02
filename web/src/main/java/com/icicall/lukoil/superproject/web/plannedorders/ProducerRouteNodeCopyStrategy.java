package com.icicall.lukoil.superproject.web.plannedorders;

import com.icicall.lukoil.superproject.common.web.plannedorders.ProducerRouteNodeDto;
import com.icicall.lukoil.superproject.web.CopyAsNew;
import com.icicall.lukoil.superproject.web.CopyStrategy;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import static com.icicall.lukoil.superproject.common.utils.MapperUtils.MethodReferences.GENERATE_ID;

@Mapper
public abstract class ProducerRouteNodeCopyStrategy implements CopyStrategy<ProducerRouteNodeDto> {

    @CopyAsNew
    @Mapping(target = "id", expression = GENERATE_ID)
    @Mapping(target = "groupedSalesPlaces", ignore = true)
    public abstract ProducerRouteNodeDto copyAsNew(ProducerRouteNodeDto source);

    @Override
    @Mapping(target = "groupedSalesPlaces", ignore = true)
    public abstract ProducerRouteNodeDto copy(ProducerRouteNodeDto source);
}
