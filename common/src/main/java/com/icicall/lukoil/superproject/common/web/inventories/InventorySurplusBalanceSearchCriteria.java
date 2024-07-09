package com.icicall.lukoil.superproject.common.web.inventories;

import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import lombok.NonNull;
import lombok.Value;

import java.time.LocalDate;
import java.util.UUID;

@Value
public class InventorySurplusBalanceSearchCriteria {
    @NonNull
    UUID transshipmentPointId;
    @NonNull
    UUID mtrId;
    @NonNull
    CargoType cargoType;
    LocalDate dateSince;
    LocalDate dateTill;
    UUID producerId;
}
