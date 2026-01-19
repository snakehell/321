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
import java.util.Locale;
import java.util.UUID;
import java.util.function.Predicate;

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

    public String getName(Locale locale) {
        String salesPlaceName = getSalesPlace() != null
                ? " - " + getSalesPlace().getLocalizedName(locale)
                : "";

        return String.format("%s / %s%s",
                getProducer().getLocalizedName(locale),
                getDeparturePoint().getLocalizedName(locale),
                salesPlaceName);
    }

    /**
     * Метод, который проверяет, есть ли в доступных для выбора и планирования продуктах грузопотока
     * подходящий по условию(predicate) продукт.
     */
    public boolean hasProductMatching(Predicate<MaterialTechnicalResourceNodeDto> predicate) {
        return products.stream()
                .filter(MaterialTechnicalResourceNodeDto::isEligibleForPlanning)
                .anyMatch(predicate);
    }
}
