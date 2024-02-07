package com.icicall.lukoil.superproject.common.tankers;

import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class TankerSearchCriteria {
    String name;
    String imo;
    String mmsi;
    String subSubType;
    CargoType typeCargoType;
    @Builder.Default
    boolean onlyActive = true;
    Boolean draft;
    Integer id;
}
