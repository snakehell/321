package com.icicall.lukoil.superproject.common.web.tankerloads;

import com.icicall.lukoil.superproject.common.oiltypes.OilTypeDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.enums.ShippingPeriodType;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeDto;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import lombok.Builder;
import lombok.Value;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

@Value
@Builder
public class SearchCriteria implements LoadingDatesSearchCriteria {
    String username;
    ShippingPeriodType periodType;
    YearMonth month;
    YearMonth since;
    YearMonth till;
    CargoType cargoType;
    RouteNodeDto port;
    LoadingStatus loadingStatus;
    MaterialTechnicalResourceNodeDto mtrNode;
    OilTypeDto oilType;
    Collection<UUID> customerIds;
    boolean showDeleted;
    String tankerFlag;
    Collection<UUID> unloadPointIds;
    Collection<Integer> tankerIds;
    UUID tankerTypeId;
    UUID tankerSubTypeId;
    UUID tankerSubSubTypeId;
    List<UUID> surveyorIds;
    UUID shipmentConditionId;
    LocalDate charterPartyDateSince;
    LocalDate charterPartyDateTill;
    LocalDate shipDateSince;
    LocalDate shipDateTill;
    LocalDate billOfLadingDateSince;
    LocalDate billOfLadingDateTill;
    String position;
}
