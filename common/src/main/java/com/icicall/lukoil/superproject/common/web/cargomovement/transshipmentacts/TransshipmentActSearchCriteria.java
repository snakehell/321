package com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts;

import com.icicall.lukoil.superproject.common.web.cargomovement.ActionType;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.cargomovement.Operation;
import lombok.Builder;
import lombok.Value;

import java.util.Collection;
import java.util.UUID;

@Value
@Builder
public class TransshipmentActSearchCriteria {
    String number;
    Operation operation;
    CargoType cargoType;
    Collection<UUID> ids;
    Integer planBatchId;
    UUID tankerloadId;
    UUID tankerloadPositionId;
    UUID loadingInstructionId;
    Integer billOfLadingPlanNumber;
    ActionType actionType;
}
