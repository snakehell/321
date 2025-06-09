package com.icicall.lukoil.superproject.common.web.tankerloads;

import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.enums.ReadinessStatus;
import lombok.Builder;
import lombok.Singular;
import lombok.Value;

import java.time.LocalDate;
import java.util.Collection;
import java.util.UUID;

@Value
@Builder
public class TankerloadPositionsSearchCriteria {
    Integer tankerId;
    UUID transshipmentPointId;
    @Singular(ignoreNullCollections = true)
    Collection<Integer> planBatchIds;
    Boolean initial;
    UUID tankerloadId;
    Collection<UUID> tankerloadIds;
    CargoType cargoType;
    UUID materialId;
    LocalDate date;
    Boolean draft;
    UUID currentTankerloadPositionId;
    ReadinessStatus readinessStatus;
    boolean onlyActive;
    UUID shipmentConditionId;
}
