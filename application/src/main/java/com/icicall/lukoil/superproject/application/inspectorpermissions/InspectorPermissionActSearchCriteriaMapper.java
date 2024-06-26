package com.icicall.lukoil.superproject.application.inspectorpermissions;

import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActDto;
import com.icicall.lukoil.superproject.common.web.inspectorpermissions.InspectorPermissionActSearchCriteria;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import com.icicall.lukoil.superproject.domain.main.routenodes.RouteNode;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentAct;
import lombok.Value;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.Named;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.BiConsumer;

import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractField;
import static java.util.stream.Collectors.groupingBy;

@Mapper
public abstract class InspectorPermissionActSearchCriteriaMapper {

    @Mapping(target = "productId", source = "material.id")
    @Mapping(target = "portId", source = "destinationPoint", qualifiedByName = "getDestinationPointFromActDto")
    public abstract InspectorPermissionActSearchCriteria mapToActPermissionSearchCriteria(TransshipmentActDto act);

    @Mapping(target = "productId", source = "material.id")
    @Mapping(target = "portId", source = "destinationPoint", qualifiedByName = "getDestinationPointFromAct")
    public abstract InspectorPermissionActSearchCriteria mapToActPermissionSearchCriteria(TransshipmentAct act);

    @Named("getDestinationPointFromActDto")
    protected UUID getDestinationPointFromActDto(RouteNodeDto routeNodeDto) {
        return extractField(routeNodeDto, RouteNodeDto::getId);
    }

    @Named("getDestinationPointFromAct")
    protected UUID getDestinationPointFromActDto(RouteNode routeNodeDto) {
        return extractField(routeNodeDto, RouteNode::getId);
    }

    @AfterMapping
    protected void fillShipmentsAndProducer(
            @MappingTarget InspectorPermissionActSearchCriteria.InspectorPermissionActSearchCriteriaBuilder builder,
            TransshipmentActDto act) {
        List<UUID> producersId = new ArrayList<>();
        List<UUID> shipmentsId = new ArrayList<>();

        act.getPositions()
                .stream()
                .collect(groupingBy(pos -> {
                    UUID planBatchProducerId = null;

                    if (pos.getPlanBatch() != null && pos.getPlanBatch().getProducer() != null) {
                        planBatchProducerId = pos.getPlanBatch().getProducer().getId();
                    }

                    return new GroupForProducerAndShipments(
                            pos.getShipment() != null
                                    ? pos.getShipment().getId()
                                    : null,
                            pos.getShipment() != null
                                    ? pos.getShipment().getRefinery().getId()
                                    : null,
                            planBatchProducerId,
                            pos.getInventoryPositionSurplus() != null
                                    ? pos.getInventoryPositionSurplus().getRefinery().getId()
                                    : null);
                }))
                .forEach(getShipmentProducerIdConsumer(producersId, shipmentsId));

        builder.producersId(producersId)
                .shipmentsId(shipmentsId);
    }

    @AfterMapping
    protected void fillShipmentsAndProducer(
            @MappingTarget InspectorPermissionActSearchCriteria.InspectorPermissionActSearchCriteriaBuilder builder,
            TransshipmentAct act) {
        List<UUID> producersId = new ArrayList<>();
        List<UUID> shipmentsId = new ArrayList<>();

        act.getPositions()
                .stream()
                .collect(groupingBy(pos -> {
                    UUID planBatchProducerId = null;

                    if (pos.getPlanBatch() != null && pos.getPlanBatch().getProducer() != null) {
                        planBatchProducerId = pos.getPlanBatch().getProducer().getId();
                    }

                    return new GroupForProducerAndShipments(
                            pos.getShipment() != null
                                    ? pos.getShipment().getId()
                                    : null,
                            pos.getShipment() != null
                                    ? pos.getShipment().getRefinery().getId()
                                    : null,
                            planBatchProducerId,
                            pos.getInventoryPositionSurplus() != null
                                    ? pos.getInventoryPositionSurplus().getRefinery().getId()
                                    : null);
                })).forEach(getShipmentProducerIdConsumer(producersId, shipmentsId));

        builder.producersId(producersId)
                .shipmentsId(shipmentsId);
    }

    protected <U> BiConsumer<GroupForProducerAndShipments, U> getShipmentProducerIdConsumer(List<UUID> producersId,
                                                                                            List<UUID> shipmentsId) {
        return (k, v) -> {
            if (k.getShipmentId() != null) {
                shipmentsId.add(k.getShipmentId());
                producersId.add(k.getShipmentProducerId());
                return;
            }

            if (k.getPlanBatchProducerId() != null) {
                producersId.add(k.getPlanBatchProducerId());
                return;
            }

            if (k.getInventoryPositionProducerId() != null) {
                producersId.add(k.getInventoryPositionProducerId());
            }
        };
    }

    @Value
    private static class GroupForProducerAndShipments {
        UUID shipmentId;
        UUID shipmentProducerId;
        UUID planBatchProducerId;
        UUID inventoryPositionProducerId;
    }
}
