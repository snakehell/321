package com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts;

import com.icicall.lukoil.superproject.common.web.cargomovement.ActionType;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.cargomovement.Operation;
import com.icicall.lukoil.superproject.common.web.shipmentconditions.ShipmentConditionDto;
import lombok.Builder;
import lombok.Value;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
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
    LocalDate dateSince;
    LocalDate dateTill;
    TransshipmentActTypeDto actType;
    ShipmentConditionDto shipmentCondition;
    Collection<UUID> shipmentIds;
    UUID excludedTransshipmentActId;
    LocalDate actDate;
    UUID transshipmentPointId;
    List<ActionType> actionTypes;
    //TODO: combine into one condition shipmentCode + onlyFirstTransportLeg
    String shipmentCode;
    Boolean onlyFirstTransportLeg;
    Collection<UUID> destinationPointIds;
    UUID materialId;
    /**
     * Признак необходимости поиска актов отгрузки, созданных на основе отгрузки (то есть у которых ActionType=Dispatch,
     * transshipmentFromShipment=true), который явялется дополнением к указываемым actionTypes.
     */
    Boolean transshipmentFromShipment;
    String username;
    Collection<UUID> previousActIds;
}
