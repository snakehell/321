package com.icicall.lukoil.superproject.web.plannedorders;

import com.icicall.lukoil.superproject.common.web.plannedorders.ProducerRouteNodeDto;
import com.icicall.lukoil.superproject.common.web.plannedorders.SettingDto;
import com.icicall.lukoil.superproject.common.web.plannedorders.SettingSalesPlaceDto;
import com.icicall.lukoil.superproject.web.CopyStrategy;
import org.mapstruct.IterableMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValueMappingStrategy;

import java.util.List;

@Mapper(uses = {ProducerRouteNodeCopyStrategy.class, SettingSalesPlaceCopyStrategy.class})
public abstract class SettingCopyStrategy implements CopyStrategy<SettingDto> {

    @Override
    @Mapping(target = "id", ignore = true)
    public abstract SettingDto copy(SettingDto source);

    @IterableMapping(nullValueMappingStrategy = NullValueMappingStrategy.RETURN_DEFAULT)
    abstract List<ProducerRouteNodeDto> copyProducerRouteNodes(List<ProducerRouteNodeDto> producerRouteNodes);

    @IterableMapping(nullValueMappingStrategy = NullValueMappingStrategy.RETURN_DEFAULT)
    abstract List<SettingSalesPlaceDto> copyGroupedSalesPlaces(List<SettingSalesPlaceDto> groupedSalesPlaces);
}
