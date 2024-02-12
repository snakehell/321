package com.icicall.lukoil.superproject.common.web.transportationorders.orderplacements;

import com.icicall.lukoil.superproject.common.web.enums.ReadinessStatus;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchType;
import com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderDto;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class PlanBatchOrderPlacementDto {
    @EqualsAndHashCode.Include
    Integer id;
    PlanBatchType planBatchType;
    ReadinessStatus readinessStatus;
    BigDecimal volume;
    String cargoName;
    String producer;
    String departurePoint;
    String destinationPoint;
    String consignee;
    String consignor;
    String tariffPayer;
    boolean headLossCalculated;
    Integer outgoingNumber;
    TransportationOrderDto lastUnloadedOrder;
    String monthlyRequestNumber;
    boolean modified;

    boolean selected;

    /**
     * Поле используется только в чузере множественного заказа.
     */
    PlanBatchOrderPlacementGroupRow groupKey;

    public boolean isDraft() {
        return getReadinessStatus() == ReadinessStatus.DRAFT;
    }
}
