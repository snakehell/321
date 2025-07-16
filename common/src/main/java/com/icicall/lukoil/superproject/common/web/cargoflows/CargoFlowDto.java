package com.icicall.lukoil.superproject.common.web.cargoflows;

import com.icicall.lukoil.superproject.common.Identifiable;
import com.icicall.lukoil.superproject.common.web.businessoperations.BusinessOperationDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.enums.CompoundType;
import com.icicall.lukoil.superproject.common.web.enums.Market;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeDto;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import com.icicall.lukoil.superproject.common.web.salesplaces.SalesPlaceDto;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.FieldDefaults;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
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
    boolean active;
    List<BusinessOperationDto> businessOperations;
    @Builder.Default
    List<MaterialTechnicalResourceNodeDto> products = new ArrayList<>();

    public String getName() {
        String salesPlaceName = this.getSalesPlace() != null
                ? " - " + this.getSalesPlace().getName()
                : "";

        return String.format("%s / %s%s",
                this.getProducer().getName(),
                this.getDeparturePoint().getName(),
                salesPlaceName);
    }

    public boolean isContainedInProducts(MaterialTechnicalResourceNodeDto product) {
        return products.stream()
                .filter(MaterialTechnicalResourceNodeDto::isSelectableAndAvailableForPlanning)
                .anyMatch(p -> Objects.equals(p, product));
    }
}
