package com.icicall.lukoil.superproject.common.web.plannedorders;

import com.icicall.lukoil.superproject.common.Identifiable;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NonNull;
import lombok.experimental.FieldDefaults;

import java.io.Serializable;
import java.util.Comparator;
import java.util.Optional;
import java.util.UUID;

@Data
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class ProducerRouteNodeDto implements Serializable, Identifiable<UUID>, Comparable<ProducerRouteNodeDto>  {
    UUID id;
    Integer sortNumber;
    @EqualsAndHashCode.Include
    CounterpartyDto producer;
    @EqualsAndHashCode.Include
    RouteNodeDto departurePoint;
    boolean selected;
    boolean endOfThePeriodRemainsEqualZero;

    // используется для группировки, унификации, заполнения данных по сортировке
    ProducerRouteNodeGroupKey groupKey;

    @Override
    public int compareTo(@NonNull ProducerRouteNodeDto other) {
        return Comparator.comparing((ProducerRouteNodeDto producerRouteNode) -> Optional.ofNullable(producerRouteNode)
                        .map(ProducerRouteNodeDto::getGroupKey)
                        .orElse(null), Comparator.nullsLast(Comparator.naturalOrder()))
                .thenComparing(producerRouteNode -> Optional.ofNullable(producerRouteNode)
                        .map(ProducerRouteNodeDto::getDeparturePoint)
                        .map(RouteNodeDto::getSiknNumber)
                        .orElse(null), Comparator.nullsLast(Comparator.naturalOrder()))
                .thenComparing(producerRouteNode -> Optional.ofNullable(producerRouteNode)
                        .map(ProducerRouteNodeDto::getDeparturePoint)
                        .map(RouteNodeDto::getName)
                        .orElse(null), Comparator.nullsLast(Comparator.naturalOrder()))
                .compare(this, other);
    }
}
