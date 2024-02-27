package com.icicall.lukoil.superproject.common.web.tankerloads;

import com.icicall.lukoil.superproject.common.Identifiable;
import com.icicall.lukoil.superproject.common.tankers.TankerDto;
import com.icicall.lukoil.superproject.common.utils.DateUtils;
import com.icicall.lukoil.superproject.common.web.amounts.AmountDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import com.icicall.lukoil.superproject.common.web.unloadpoints.UnloadPointDto;
import com.icicall.lukoil.superproject.common.web.utils.StringUtils;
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
import java.util.stream.Collectors;
import java.util.stream.Stream;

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
    String flag;
    boolean deleted;
    YearMonth planBatchSince;
    YearMonth planBatchTill;
    boolean transferring;
    @Builder.Default
    List<TankerloadPositionDto> tankerloadPositions = new ArrayList<>();
    @Builder.Default
    List<LoadingInstructionDto> loadingInstructions = new ArrayList<>();

    @Override
    public String toString() {
        String tankerName = tanker != null
                ? tanker.getEnglishName()
                : null;
        return Stream.of(loadingOrderPosition,
                        DateUtils.getDateInterval(shippingDateSince, shippingDateTill),
                        tankerName)
                .filter(s -> !StringUtils.isBlank(s))
                .collect(Collectors.joining(", "));
    }
}
