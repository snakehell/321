package com.icicall.lukoil.superproject.common.web.plannedorders;

import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NonNull;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import java.io.Serializable;
import java.util.Comparator;
import java.util.Optional;

@Getter
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class ProducerRouteNodeGroupKey implements Serializable, Comparable<ProducerRouteNodeGroupKey> {
    @EqualsAndHashCode.Include
    CounterpartyDto producer;
    @EqualsAndHashCode.Include
    RouteNodeDto routeNode;
    @Setter
    Integer sortNumber;
    @Setter
    boolean selectedGroup;

    @Override
    public int compareTo(@NonNull ProducerRouteNodeGroupKey other) {
        return Comparator.comparing((ProducerRouteNodeGroupKey groupKey) -> Optional.ofNullable(groupKey)
                        .map(ProducerRouteNodeGroupKey::getSortNumber)
                        .orElse(null), Comparator.nullsLast(Comparator.naturalOrder()))
                .thenComparing(producerRouteNode -> Optional.ofNullable(producerRouteNode)
                        .map(ProducerRouteNodeGroupKey::getProducer)
                        .map(CounterpartyDto::getName)
                        .orElse(null), Comparator.nullsLast(Comparator.naturalOrder()))
                .thenComparing(producerRouteNode -> Optional.ofNullable(producerRouteNode)
                        .map(ProducerRouteNodeGroupKey::getRouteNode)
                        .map(RouteNodeDto::getSiknNumber)
                        .orElse(null), Comparator.nullsLast(Comparator.naturalOrder()))
                .thenComparing(producerRouteNode -> Optional.ofNullable(producerRouteNode)
                        .map(ProducerRouteNodeGroupKey::getRouteNode)
                        .map(RouteNodeDto::getName)
                        .orElse(null), Comparator.nullsLast(Comparator.naturalOrder()))
                .compare(this, other);
    }
}
