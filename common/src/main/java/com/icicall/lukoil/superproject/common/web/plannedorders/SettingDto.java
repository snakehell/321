package com.icicall.lukoil.superproject.common.web.plannedorders;

import com.icicall.lukoil.superproject.common.Identifiable;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeDto;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NonNull;
import lombok.experimental.FieldDefaults;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Data
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class SettingDto implements Serializable, Identifiable<UUID> {
    @EqualsAndHashCode.Include
    UUID id;
    MaterialTechnicalResourceNodeDto product;
    @Builder.Default
    List<ProducerRouteNodeDto> producerRouteNodes = new ArrayList<>();
    @Builder.Default
    List<SettingSalesPlaceDto> groupedSalesPlaces = new ArrayList<>();
    boolean selectedAllSalesPlaces;
    boolean selectedAllProducerRouteNodes;
    boolean showSalesPlaces;

    public boolean producerRouteNodeExists(@NonNull CounterpartyDto producer,
                                           @NonNull RouteNodeDto departurePoint) {
        return producerRouteNodes.stream()
                .anyMatch(p -> departurePoint.equals(p.getDeparturePoint())
                        && producer.equals(p.getProducer()));
    }

    public SettingDto copySetting() {
        return SettingDto.builder()
                .id(UUID.randomUUID())
                .groupedSalesPlaces(cloneSalesPlaces())
                .product(getProduct())
                .producerRouteNodes(cloneProducerRouteNodes())
                .selectedAllProducerRouteNodes(isSelectedAllProducerRouteNodes())
                .selectedAllSalesPlaces(isSelectedAllSalesPlaces())
                .showSalesPlaces(isShowSalesPlaces())
                .build();
    }

    private List<SettingSalesPlaceDto> cloneSalesPlaces() {
        return getGroupedSalesPlaces().stream()
                .map(this::cloneSalesPlace)
                .collect(Collectors.toList());
    }

    private SettingSalesPlaceDto cloneSalesPlace(SettingSalesPlaceDto salesPlace) {
        return SettingSalesPlaceDto.builder()
                .id(UUID.randomUUID())
                .selected(salesPlace.isSelected())
                .salesPlace(salesPlace.getSalesPlace())
                .comment(salesPlace.getComment())
                .direction(salesPlace.getDirection())
                .producerRouteNode(salesPlace.getProducerRouteNode())
                .build();
    }

    private List<ProducerRouteNodeDto> cloneProducerRouteNodes() {
        return getProducerRouteNodes().stream()
                .map(this::cloneProducerRouteNode)
                .collect(Collectors.toList());
    }

    private ProducerRouteNodeDto cloneProducerRouteNode(ProducerRouteNodeDto producerRouteNode) {
        return ProducerRouteNodeDto.builder()
                .id(UUID.randomUUID())
                .selected(producerRouteNode.isSelected())
                .departurePoint(producerRouteNode.getDeparturePoint())
                .producer(producerRouteNode.getProducer())
                .sortNumber(producerRouteNode.getSortNumber())
                .groupKey(producerRouteNode.getGroupKey())
                .endOfThePeriodRemainsEqualZero(producerRouteNode.isEndOfThePeriodRemainsEqualZero())
                .build();
    }
}
