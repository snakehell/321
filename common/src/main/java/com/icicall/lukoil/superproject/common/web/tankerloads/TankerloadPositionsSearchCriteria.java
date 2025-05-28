package com.icicall.lukoil.superproject.common.web.tankerloads;

import com.icicall.lukoil.superproject.common.tankers.TankerDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.enums.ReadinessStatus;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeDto;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import lombok.Builder;
import lombok.Singular;
import lombok.Value;

import java.time.LocalDate;
import java.util.Collection;
import java.util.UUID;

@Value
@Builder
public class TankerloadPositionsSearchCriteria {
    TankerDto tanker;
    RouteNodeDto transshipmentPoint;
    @Singular(ignoreNullCollections = true)
    Collection<Integer> planBatchIds;
    Boolean initial;
    UUID tankerloadId;
    CargoType cargoType;
    MaterialTechnicalResourceNodeDto material;
    LocalDate date;
    Boolean draft;
    UUID currentTankerloadPositionId;
    ReadinessStatus readinessStatus;
    boolean onlyActive;
    UUID shipmentConditionId;
}
