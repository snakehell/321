package com.icicall.lukoil.superproject.common.web.riverloads;

import com.icicall.lukoil.superproject.common.Identifiable;
import com.icicall.lukoil.superproject.common.tankers.TankerDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadCommentDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadPositionDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class RiverloadReportDto implements Serializable, Identifiable<UUID> {
    @EqualsAndHashCode.Include
    UUID id;
    RiverloadGroupItem portAndBerth;
    LocalDate approachDate;
    LocalDate shippingDate;
    Integer number;
    TankerDto tanker;
    VettingInspectionStatus vettingInspectionStatus;
    boolean deleted;
    BigDecimal netVolume;
    TankerloadCommentDto comment;
    @Builder.Default
    List<TankerloadPositionDto> positions = new ArrayList<>();

    public BigDecimal getPlannedNetLoadingMass() {
        return positions.stream()
                .filter(p -> !p.isDeleted())
                .map(TankerloadPositionDto::getNetVolume)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
