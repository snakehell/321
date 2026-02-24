package com.icicall.lukoil.superproject.common.web.tankerloads;

import com.icicall.lukoil.superproject.common.Identifiable;
import com.icicall.lukoil.superproject.common.tankers.TankerDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.utils.NameHolder;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class TankerloadReportDto implements Serializable, Identifiable<UUID> {
    @EqualsAndHashCode.Include
    UUID id;
    CargoType cargoType;
    NameHolder departurePoint;
    LocalDate shippingDateSince;
    LocalDate shippingDateTill;
    String loadingOrderPosition;
    TankerDto tanker;
    LocalDate actualLoadingDate;
    LoadingStatus loadingStatus;
    NameHolder surveyor;
    boolean deleted;

    /**
     * Учитывает существование неудаленных позиций акта и неудаленных позиций номинации.
     */
    boolean hasLinkedPositions;

    BigDecimal plannedGrossVolume;
    BigDecimal shippedVolume;
    BigDecimal shippedGross;
    BigDecimal shippedBarrels;

    UUID loadingInstructionId;
    List<NameHolder> customers;
    String loadingInstructionNumber;
    LocalDate loadingInstructionCreationDate;
    LocalDate charterPartyDate;
    List<String> contractNumbers;
    String destination;
    BigDecimal loadingInstructionVolume;
    String tankerFlag;
    List<NameHolder> cargoNames;

    public NameHolder getLoadingInstructionCustomer() {
        return !customers.isEmpty()
                ? customers.get(0)
                : null;
    }

    public boolean canBeDeleted() {
        return !deleted && !hasLinkedPositions;
    }
}
