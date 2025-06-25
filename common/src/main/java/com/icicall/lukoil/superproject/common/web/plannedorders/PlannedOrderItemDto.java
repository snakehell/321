package com.icicall.lukoil.superproject.common.web.plannedorders;

import com.icicall.lukoil.superproject.common.Identifiable;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeDto;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import com.icicall.lukoil.superproject.common.web.salesplaces.SalesPlaceDto;
import com.icicall.lukoil.superproject.common.web.utils.BigDecimalUtils;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.FieldDefaults;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.UUID;

import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractField;

@Data
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class PlannedOrderItemDto implements Serializable, Identifiable<UUID> {
    UUID id;
    MaterialTechnicalResourceNodeDto product;
    @EqualsAndHashCode.Include
    SalesPlaceDto salesPlace;
    @EqualsAndHashCode.Include
    RouteNodeDto departurePoint;
    @EqualsAndHashCode.Include
    CounterpartyDto producer;
    BigDecimal amount;
    PlannedOrderItemDto previousItem;
    @EqualsAndHashCode.Include
    ItemType type;
    SalesPlaceDirection direction;
    boolean disabled;

    public boolean isChanged() {
        return (previousItem != null && direction != previousItem.getDirection())
                || !BigDecimalUtils.isEqual(amount, extractField(previousItem, PlannedOrderItemDto::getAmount), true);
    }
}
