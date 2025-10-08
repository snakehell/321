package com.icicall.lukoil.superproject.common.web.portshipments;

import com.icicall.lukoil.superproject.common.oiltypes.OilTypeDto;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeDto;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.LoadingDatesSearchCriteria;
import com.icicall.lukoil.superproject.common.web.tankerloads.LoadingStatus;
import lombok.Builder;
import lombok.Value;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

@Value
@Builder
public class PortShipmentSearchCriteria implements LoadingDatesSearchCriteria {
    String username;
    YearMonth since;
    YearMonth till;
    RouteNodeDto port;
    LoadingStatus loadingStatus;
    MaterialTechnicalResourceNodeDto mtrNode;
    OilTypeDto oilType;
    Collection<UUID> customerIds;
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
