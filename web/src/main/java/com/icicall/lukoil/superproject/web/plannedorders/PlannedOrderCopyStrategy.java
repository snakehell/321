package com.icicall.lukoil.superproject.web.plannedorders;

import com.icicall.lukoil.superproject.common.web.plannedorders.PlannedOrderDto;
import com.icicall.lukoil.superproject.common.web.plannedorders.PlannedOrderItemDto;
import com.icicall.lukoil.superproject.common.web.plannedorders.SettingDto;
import com.icicall.lukoil.superproject.web.CopyStrategy;
import org.mapstruct.IterableMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValueMappingStrategy;

import java.time.YearMonth;
import java.util.List;

@Mapper(uses = {SettingCopyStrategy.class, PlannedOrderItemCopyStrategy.class})
public abstract class PlannedOrderCopyStrategy implements CopyStrategy<PlannedOrderDto> {

    @Override
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "outgoingNumber", ignore = true)
    @Mapping(target = "letterDate", ignore = true)
    @Mapping(target = "lastChangeTimestamp", ignore = true)
    @Mapping(target = "changeNumber", expression = "java(source.getChangeNumber() + 1)")
    public abstract PlannedOrderDto copy(PlannedOrderDto source);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "outgoingNumber", ignore = true)
    @Mapping(target = "letterDate", ignore = true)
    @Mapping(target = "initiated", ignore = true)
    @Mapping(target = "transportationContract", ignore = true)
    @Mapping(target = "lastChangeTimestamp", ignore = true)
    @Mapping(target = "plannedOrderItems", ignore = true)
    @Mapping(target = "period", source = "period")
    @Mapping(target = "changeNumber", constant = "0")
    public abstract PlannedOrderDto copy(PlannedOrderDto source, YearMonth period);

    @IterableMapping(nullValueMappingStrategy = NullValueMappingStrategy.RETURN_DEFAULT)
    abstract List<SettingDto> copySettings(List<SettingDto> settings);

    @IterableMapping(nullValueMappingStrategy = NullValueMappingStrategy.RETURN_DEFAULT)
    abstract List<PlannedOrderItemDto> copyPlannedOrderItems(List<PlannedOrderItemDto> plannedOrderItems);
}
