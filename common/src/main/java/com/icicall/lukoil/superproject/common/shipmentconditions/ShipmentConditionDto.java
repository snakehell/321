package com.icicall.lukoil.superproject.common.shipmentconditions;

import com.icicall.lukoil.superproject.common.Identifiable;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.UUID;

@Data
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class ShipmentConditionDto implements Serializable, Identifiable {
    @EqualsAndHashCode.Include
    UUID id;
    String code;
    String name;
}
