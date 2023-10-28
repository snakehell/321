package com.icicall.lukoil.superproject.common.web.shipmentconditions;

import com.icicall.lukoil.superproject.common.Identifiable;
import com.icicall.lukoil.superproject.common.KsssCodeConstants;
import com.icicall.lukoil.superproject.common.web.enums.TransportationType;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.UUID;

@Data
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class ShipmentConditionDto implements Serializable, Identifiable<UUID> {
    @EqualsAndHashCode.Include
    UUID id;
    String code;
    String name;
    boolean visible;
    TransportationType transportationType;

    public boolean isPipe() {
        return KsssCodeConstants.ShipmentCondition.PIPE.equals(code);
    }

    public boolean isSea() {
        return KsssCodeConstants.ShipmentCondition.SEA.equals(code);
    }

    public boolean isRiver() {
        return KsssCodeConstants.ShipmentCondition.RIVER.equals(code);
    }

    public boolean isRailway() {
        return KsssCodeConstants.ShipmentCondition.RAILWAY.equals(code);
    }
}
