package com.icicall.lukoil.superproject.common.tankers;

import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import lombok.Builder;
import lombok.Value;

import java.time.LocalDate;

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
    @Builder.Default
    boolean searchByActiveName = true;
    LocalDate tankerNameSearchDate;
}
