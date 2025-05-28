package com.icicall.lukoil.superproject.common.web.plannedorders;

import com.icicall.lukoil.superproject.common.Identifiable;
import com.icicall.lukoil.superproject.common.contracts.ContractDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.FieldDefaults;

import java.io.Serializable;
import java.time.Instant;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class PlannedOrderDto implements Serializable, Identifiable<UUID> {
    @EqualsAndHashCode.Include
    UUID id;
    YearMonth period;
    CargoType cargoType;
    String outgoingNumber;
    LocalDate letterDate;
    int changeNumber;
    PlannedOrderType type;
    ContractDto transportationContract;
    Instant lastChangeTimestamp;
    @Builder.Default
    List<SettingDto> settings = new ArrayList<>();
    @Builder.Default
    List<PlannedOrderItemDto> plannedOrderItems = new ArrayList<>();

    boolean initiated;

    public boolean isFirstVersion() {
        return getChangeNumber() == 0;
    }
}
