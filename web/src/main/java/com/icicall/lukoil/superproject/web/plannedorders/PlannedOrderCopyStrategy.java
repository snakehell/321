package com.icicall.lukoil.superproject.web.plannedorders;

import com.icicall.lukoil.superproject.application.cargoflows.CargoFlowService;
import com.icicall.lukoil.superproject.common.web.cargoflows.CargoFlowDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeDto;
import com.icicall.lukoil.superproject.common.web.plannedorders.PlannedOrderCommentDto;
import com.icicall.lukoil.superproject.common.web.plannedorders.PlannedOrderDto;
import com.icicall.lukoil.superproject.common.web.plannedorders.PlannedOrderItemDto;
import com.icicall.lukoil.superproject.common.web.plannedorders.SettingDto;
import com.icicall.lukoil.superproject.web.CopyAsNew;
import com.icicall.lukoil.superproject.web.CopyStrategy;
import lombok.val;
import org.mapstruct.AfterMapping;
import org.mapstruct.IterableMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.Named;
import org.mapstruct.NullValueMappingStrategy;
import org.mapstruct.factory.Mappers;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.YearMonth;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractField;

@Mapper(uses = {SettingCopyStrategy.class, PlannedOrderItemCopyStrategy.class, PlannedOrderCommentCopyStrategy.class})
public abstract class PlannedOrderCopyStrategy implements CopyStrategy<PlannedOrderDto> {

    @Autowired
    CargoFlowService cargoFlowService;

    @Override
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "outgoingNumber", ignore = true)
    @Mapping(target = "letterDate", ignore = true)
    @Mapping(target = "lastChangeTimestamp", ignore = true)
    @Mapping(target = "authorityDocument", ignore = true)
    @Mapping(target = "changedDate", ignore = true)
    @Mapping(target = "changedOutgoingNumber", ignore = true)
    @Mapping(target = "changeNumber", expression = "java(source.getChangeNumber() + 1)")
    @Mapping(target = "comments", qualifiedBy = CopyAsNew.class)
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
    @Mapping(target = "changedDate", ignore = true)
    @Mapping(target = "changedOutgoingNumber", ignore = true)
    @Mapping(target = "settings", source = "source", qualifiedByName = "extractValidSettings")
    @Mapping(target = "comments", qualifiedBy = CopyAsNew.class)
    public abstract PlannedOrderDto copy(PlannedOrderDto source, YearMonth period);

    @IterableMapping(nullValueMappingStrategy = NullValueMappingStrategy.RETURN_DEFAULT, qualifiedBy = CopyAsNew.class)
    abstract List<SettingDto> copySettings(List<SettingDto> settings);

    @IterableMapping(nullValueMappingStrategy = NullValueMappingStrategy.RETURN_DEFAULT)
    abstract List<PlannedOrderItemDto> copyPlannedOrderItems(List<PlannedOrderItemDto> plannedOrderItems);

    @CopyAsNew
    @IterableMapping(nullValueMappingStrategy = NullValueMappingStrategy.RETURN_DEFAULT, qualifiedBy = CopyAsNew.class)
    abstract List<PlannedOrderCommentDto> copyComments(List<PlannedOrderCommentDto> comments);


    @Named("extractValidSettings")
    List<SettingDto> extractValidSettings(PlannedOrderDto source) {
        List<CargoFlowDto> cargoFlows = cargoFlowService.findCargoFlowsForPlannedOrders(source.getCargoType());

        return source.getSettings()
                .stream()
                .filter(setting -> existsInCargoFlows(setting.getProduct(), cargoFlows))
                .map(s -> Mappers.getMapper(SettingCopyStrategy.class).copy(s, cargoFlows))
                .collect(Collectors.toList());
    }

    private boolean existsInCargoFlows(MaterialTechnicalResourceNodeDto product, List<CargoFlowDto> cargoFlows) {
        return cargoFlows.stream()
                .anyMatch(c -> c.isContainedInProducts(product));
    }

    @AfterMapping
    protected PlannedOrderDto resolveComments(@MappingTarget PlannedOrderDto.PlannedOrderDtoBuilder builder) {
        PlannedOrderDto plannedOrder = builder.build();

        if (plannedOrder.getCargoType() == CargoType.OIL_PRODUCT) {
            plannedOrder.getSettings()
                    .stream()
                    .flatMap(setting -> setting.getGroupedSalesPlaces().stream())
                    .forEach(salesPlace -> {
                        if (salesPlace.getComment() != null) {
                            val comment = findComment(plannedOrder, salesPlace.getComment());
                            salesPlace.setComment(comment);
                        }
                    });
        }

        return plannedOrder;
    }

    private PlannedOrderCommentDto findComment(PlannedOrderDto plannedOrder, PlannedOrderCommentDto comment) {
        return plannedOrder.getComments()
                .stream()
                .filter(c -> Objects.equals(extractField(c, PlannedOrderCommentDto::getComment),
                                            extractField(comment, PlannedOrderCommentDto::getComment))
                            && Objects.equals(extractField(c, PlannedOrderCommentDto::getSortNumber),
                                            extractField(comment, PlannedOrderCommentDto::getSortNumber)))
                .findFirst()
                .orElse(null);
    }

}
