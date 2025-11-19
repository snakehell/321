package com.icicall.lukoil.superproject.common.integration.transshipmentacts;

import com.icicall.lukoil.superproject.common.web.cargomovement.ActionType;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActCreator;
import lombok.Builder;
import lombok.Value;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collection;
import java.util.Collections;
import java.util.UUID;

@Value
@Builder
public class TransshipmentActExistedSearchCriteria {
    String number;
    LocalDate date;
    TransshipmentActCreator creator;
    ActionType actionType;
    CargoType cargoType;
    String materialCode;
    BigDecimal documentValue;
    TransshipmentPointFilter transshipmentPointFilter;
    @Builder.Default
    Collection<PositionFilter> positionsFilter = Collections.emptyList();

    public record TransshipmentPointFilter(Collection<UUID> transshipmentPointIds, UUID transportHubId) {}

    public record PositionFilter(LocalDate documentDate,
                                 String documentNumber,
                                 String vehicleNumber,
                                 String tankerImo) {}
}
