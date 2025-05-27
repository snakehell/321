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
import java.util.UUID;

import static com.icicall.lukoil.superproject.common.web.plannedorders.CellState.AVAILABLE;
import static com.icicall.lukoil.superproject.common.web.plannedorders.CellState.CLOSED_FOR_EDITING;
import static com.icicall.lukoil.superproject.common.web.plannedorders.CellState.UNAVAILABLE;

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
    @EqualsAndHashCode.Include
    ItemType type;
    CellState cellState;
    SalesPlaceDirection direction;

    public void setCellState(boolean cargoFlowExists) {
        if (cargoFlowExists) {
            cellState = AVAILABLE;
            return;
        }

        cellState = amount != null
                ? UNAVAILABLE
                : CLOSED_FOR_EDITING;
    }

    public boolean isDisabled() {
        return cellState != AVAILABLE;
    }
}
