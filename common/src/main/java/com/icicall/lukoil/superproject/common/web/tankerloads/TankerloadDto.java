package com.icicall.lukoil.superproject.common.web.tankerloads;

import com.icicall.lukoil.superproject.common.Identifiable;
import com.icicall.lukoil.superproject.common.tankers.TankerDto;
import com.icicall.lukoil.superproject.common.web.amounts.AmountDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.enums.ReadinessStatus;
import com.icicall.lukoil.superproject.common.web.riverloads.VettingInspectionStatus;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import com.icicall.lukoil.superproject.common.web.shipmentconditions.ShipmentConditionDto;
import com.icicall.lukoil.superproject.common.web.unloadpoints.UnloadPointDto;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.FieldDefaults;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.YearMonth;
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
    UnloadPointDto unloadPoint;
    LocalDate shippingDateSince;
    LocalDate shippingDateTill;
    TankerDto tanker;
    AmountDto plannedGrossLoadingVolume;
    AmountDto plannedNetLoadingVolume;
    String loadingOrderPosition;
    String berth;
    String tankerFlag;
    boolean deleted;
    YearMonth planBatchSince;
    YearMonth planBatchTill;
    CounterpartyDto surveyor;
    boolean transferring;
    Integer originalCertificatesNumber;
    ShipmentConditionDto shipmentCondition;
    LocalDate approachDate;
    LocalDate shippingDate;
    VettingInspectionStatus vettingInspectionStatus;
    @Builder.Default
    ReadinessStatus readinessStatus = ReadinessStatus.COMPLETE;
    @Builder.Default
    List<TankerloadPositionDto> tankerloadPositions = new ArrayList<>();
    @Builder.Default
    List<LoadingInstructionDto> loadingInstructions = new ArrayList<>();
    @Builder.Default
    List<TankerloadCommentDto> tankerloadComments = new ArrayList<>();

    public LocalDate resolveTankerloadDateToTankerName() {
        if (transferring) {
            return planBatchTill == null
                    ? null
                    : planBatchTill.atEndOfMonth();
        }

        return shippingDateTill;
    }

    public boolean isComplete() {
        return readinessStatus == ReadinessStatus.COMPLETE;
    }
}
