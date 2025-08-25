package com.icicall.lukoil.superproject.common.web.plannedorders;

import com.icicall.lukoil.superproject.common.Identifiable;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeDto;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import com.icicall.lukoil.superproject.common.web.salesplaces.SalesPlaceDto;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.FieldDefaults;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class PlannedOrderItemDto implements Serializable, Identifiable<UUID>, OrderItem {
    UUID id;
    @EqualsAndHashCode.Include
    MaterialTechnicalResourceNodeDto product;
    @EqualsAndHashCode.Include
    SalesPlaceDto salesPlace;
    @EqualsAndHashCode.Include
    RouteNodeDto departurePoint;
    @EqualsAndHashCode.Include
    CounterpartyDto producer;
    BigDecimal amount;
    OrderItem previousItem;
    @EqualsAndHashCode.Include
    ItemType type;
    SalesPlaceDirection direction;
    @Builder.Default
    List<PartitionAmountDto> amounts = new ArrayList<>();
    boolean disabled;
}
