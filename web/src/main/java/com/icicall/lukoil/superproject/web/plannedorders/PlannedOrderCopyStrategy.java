package com.icicall.lukoil.superproject.web.plannedorders;

import com.icicall.lukoil.superproject.application.cargoflows.CargoFlowService;
import com.icicall.lukoil.superproject.common.web.cargoflows.CargoFlowDto;
import com.icicall.lukoil.superproject.common.web.cargoflows.CargoFlowSearchCriteria;
import com.icicall.lukoil.superproject.common.web.plannedorders.PlannedOrderDto;
import com.icicall.lukoil.superproject.common.web.plannedorders.PlannedOrderItemDto;
import com.icicall.lukoil.superproject.common.web.plannedorders.SettingDto;
import com.icicall.lukoil.superproject.web.CopyStrategy;
import org.mapstruct.IterableMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.NullValueMappingStrategy;
import org.mapstruct.factory.Mappers;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.YearMonth;
import java.util.List;
import java.util.stream.Collectors;

@Mapper(uses = {SettingCopyStrategy.class, PlannedOrderItemCopyStrategy.class})
public abstract class PlannedOrderCopyStrategy implements CopyStrategy<PlannedOrderDto> {

    @Autowired
    CargoFlowService cargoFlowService;

    @Override
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "outgoingNumber", ignore = true)
    @Mapping(target = "letterDate", ignore = true)
    @Mapping(target = "lastChangeTimestamp", ignore = true)
    @Mapping(target = "authorityDocument", ignore = true)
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
    @Mapping(target = "authorityDocument", ignore = true)
    @Mapping(target = "comment", ignore = true)
    @Mapping(target = "settings", source = "source", qualifiedByName = "extractValidSettings")
    public abstract PlannedOrderDto copy(PlannedOrderDto source, YearMonth period);

    @IterableMapping(nullValueMappingStrategy = NullValueMappingStrategy.RETURN_DEFAULT)
    abstract List<SettingDto> copySettings(List<SettingDto> settings);

    @IterableMapping(nullValueMappingStrategy = NullValueMappingStrategy.RETURN_DEFAULT)
    abstract List<PlannedOrderItemDto> copyPlannedOrderItems(List<PlannedOrderItemDto> plannedOrderItems);

    @Named("extractValidSettings")
    List<SettingDto> extractValidSettings(PlannedOrderDto source) {
        List<CargoFlowDto> cargoFlows = cargoFlowService.getAll(
                CargoFlowSearchCriteria.builder()
                        .transportable(true)
                        .active(true)
                        .cargoType(source.getCargoType())
                        .build());

        return source.getSettings()
                .stream()
                .map(s -> Mappers.getMapper(SettingCopyStrategy.class).copy(s, cargoFlows))
                .collect(Collectors.toList());
    }
}
