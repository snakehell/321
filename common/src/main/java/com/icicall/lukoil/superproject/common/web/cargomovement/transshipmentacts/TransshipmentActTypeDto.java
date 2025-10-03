package com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts;

import com.icicall.lukoil.superproject.common.Identifiable;
import com.icicall.lukoil.superproject.common.web.cargomovement.ActionType;
import com.icicall.lukoil.superproject.common.web.shipmentconditions.ShipmentConditionDto;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Value;

import java.io.Serializable;
import java.util.List;
import java.util.UUID;

import static com.icicall.lukoil.superproject.common.KsssCodeConstants.ShipmentCondition.PIPE;
import static com.icicall.lukoil.superproject.common.KsssCodeConstants.ShipmentCondition.SEA;

@Value
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class TransshipmentActTypeDto implements Serializable, Identifiable<UUID> {
    @EqualsAndHashCode.Include
    UUID id;
    String name;
    ActionType actionType;
    boolean outside;
    List<ShipmentConditionDto> shipmentConditions;

    public boolean isShipmentConditionPresent(String shipmentConditionCode) {
        if (shipmentConditionCode == null || shipmentConditions == null) {
            return false;
        }

        return shipmentConditions.stream()
                .map(ShipmentConditionDto::getCode)
                .anyMatch(shipmentConditionCode::equals);
    }

    public boolean isBillOfLading(boolean outside) {
        return isBillOfLading()
                && this.outside == outside;
    }

    public boolean isBillOfLading() {
        return isDispatch()
                && isShipmentConditionPresent(SEA);
    }

    public boolean isPipeDispatch() {
        return ActionType.DISPATCH.equals(actionType)
                && isShipmentConditionPresent(PIPE);
    }

    public boolean isDispatch() {
        return actionType == ActionType.DISPATCH;
    }

    public boolean isReceipt() {
        return actionType == ActionType.RECEIPT;
    }
}
