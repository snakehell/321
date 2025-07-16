package com.icicall.lukoil.superproject.common.tankers;

import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import lombok.Builder;
import lombok.Singular;
import lombok.Value;

import java.time.LocalDate;
import java.util.Collection;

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
    @Singular(ignoreNullCollections = true)
    Collection<Integer> ids;
    @Builder.Default
    boolean searchByActiveName = true;
    LocalDate tankerNameSearchDate;
}
