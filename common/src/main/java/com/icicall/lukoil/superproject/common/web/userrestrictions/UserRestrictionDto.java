package com.icicall.lukoil.superproject.common.web.userrestrictions;

import com.icicall.lukoil.superproject.common.Identifiable;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeDto;
import com.icicall.lukoil.superproject.common.web.salesplaces.SalesPlaceDto;
import com.icicall.lukoil.superproject.common.web.shipmentconditions.ShipmentConditionDto;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.FieldDefaults;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class UserRestrictionDto implements Serializable, Identifiable<String>  {
    @EqualsAndHashCode.Include
    String username;

    @Builder.Default
    List<UserRestrictionElementDto> elements = new ArrayList<>();

    @Builder.Default
    List<CargoType> permittedCargoTypes = new ArrayList<>();

    @Builder.Default
    List<CounterpartyDto> permittedProducers = new ArrayList<>();

    @Builder.Default
    List<SalesPlaceDto> permittedSalesPlaces = new ArrayList<>();

    @Builder.Default
    List<MaterialTechnicalResourceNodeDto> permittedProducts = new ArrayList<>();

    @Builder.Default
    List<UserRestrictionRouteNodesDto> permittedRouteNodes = new ArrayList<>();

    @Builder.Default
    List<ShipmentConditionDto> permittedShipmentConditions = new ArrayList<>();

    @Override
    public String getId() {
        return username;
    }
}
