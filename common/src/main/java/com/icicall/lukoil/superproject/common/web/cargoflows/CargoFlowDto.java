package com.icicall.lukoil.superproject.common.web.cargoflows;

import com.icicall.lukoil.superproject.common.Identifiable;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.enums.CompoundType;
import com.icicall.lukoil.superproject.common.web.enums.Market;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import com.icicall.lukoil.superproject.common.web.salesplaces.SalesPlaceDto;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.FieldDefaults;

import java.io.Serializable;
import java.util.UUID;

@Data
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class CargoFlowDto implements Serializable, Identifiable<UUID> {
    @EqualsAndHashCode.Include
    UUID id;
    CounterpartyDto producer;
    RouteNodeDto departurePoint;
    RouteNodeDto destinationPoint;
    SalesPlaceDto salesPlace;
    CompoundType compoundType;
    Market market;
    CargoType cargoType;

    public String getName() {
        String destinationPointName = this.getDestinationPoint() != null
                ? " - " + this.getDestinationPoint().getName()
                : "";

        String salesPlaceName = this.getSalesPlace() != null
                ? " - " + this.getSalesPlace().getName()
                : "";

        return String.format("%s / %s%s%s",
                this.getProducer().getName(),
                this.getDeparturePoint().getName(),
                destinationPointName,
                salesPlaceName);
    }
}
