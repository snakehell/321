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
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import java.util.function.Predicate;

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
    Integer sortNumber;

    public boolean producerRouteNodeExists(@NonNull CounterpartyDto producer,
                                           @NonNull RouteNodeDto departurePoint) {
        return producerRouteNodes.stream()
                .anyMatch(p -> departurePoint.equals(p.getDeparturePoint())
                        && producer.equals(p.getProducer()));
    }

    public void updateSelectedAllSalesPlaces() {
        selectedAllSalesPlaces = isAllSelected(groupedSalesPlaces, SettingSalesPlaceDto::isSelected);
    }

    public void updateSelectedAllProducerRouteNodes() {
        selectedAllProducerRouteNodes = isAllSelected(producerRouteNodes, ProducerRouteNodeDto::isSelected);
    }

    private <T> boolean isAllSelected(Collection<T> collection, Predicate<T> predicate) {
        return !collection.isEmpty()
                && collection.stream()
                .allMatch(predicate);
    }
}
