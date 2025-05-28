package com.icicall.lukoil.superproject.common.web.tankerloads;

import com.icicall.lukoil.superproject.common.oiltypes.OilTypeDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.enums.ShippingPeriodType;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeDto;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import lombok.Builder;
import lombok.Value;

import java.time.YearMonth;
import java.util.List;
import java.util.UUID;

@Value
@Builder
public class SearchCriteria {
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
    CounterpartyDto customer;
    boolean showDeleted;
    String tankerFlag;
    UUID unloadPointId;
    Integer tankerId;
    UUID tankerTypeId;
    UUID tankerSubTypeId;
    UUID tankerSubSubTypeId;
    List<UUID> surveyorIds;
    UUID shipmentConditionId;
}
