package com.icicall.lukoil.superproject.common.tankertypes;

import com.icicall.lukoil.superproject.common.Identifiable;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class TankerTypeDto implements Serializable, Identifiable<UUID> {
    @EqualsAndHashCode.Include
    UUID id;
    String name;
    boolean subTypeNullable;
    boolean subSubTypeNullable;
    CargoType cargoType;
    List<TankerSubTypeDto> subTypes;
    List<TankerSubSubTypeDto> subSubTypes;
}
