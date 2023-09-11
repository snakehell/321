package com.icicall.lukoil.superproject.common.web.tankerloads;

import com.icicall.lukoil.superproject.common.Identifiable;
import com.icicall.lukoil.superproject.common.tankers.TankerDto;
import com.icicall.lukoil.superproject.common.web.amounts.AmountDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.FieldDefaults;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TankerloadDto implements Serializable, Identifiable<UUID> {
    @EqualsAndHashCode.Include
    UUID id;
    CargoType cargoType;
    RouteNodeDto departurePoint;
    RouteNodeDto destinationPoint;
    LocalDate shippingDateSince;
    LocalDate shippingDateTill;
    CounterpartyDto customer;
    TankerDto tanker;
    AmountDto plannedGrossLoadingVolume;
    AmountDto plannedNetLoadingVolume;
    String loadingOrderPosition;
    String berth;
    LoadingInstructionDto loadingInstruction;
    @Builder.Default
    List<TankerloadPositionDto> tankerloadPositions = new ArrayList<>();
    @Builder.Default
    List<LoadingInstructionDto> loadingInstructions = new ArrayList<>();

    @Override
    public String toString() {
        String tankerload = shippingDateSince + "-" + shippingDateTill;
        if (loadingOrderPosition != null) {
            tankerload = tankerload + ", " + loadingOrderPosition;
        }
        if (tanker != null) {
            tankerload = tankerload + ", " + tanker.getEnglishName();
        }
        return tankerload;
    }
}
