package com.icicall.lukoil.superproject.common.web.transportationorders.placements.multiple;

import com.icicall.lukoil.superproject.common.Identifiable;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.enums.ReadinessStatus;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchType;
import com.icicall.lukoil.superproject.common.web.responsiblepersons.authorities.AuthorityDocumentDto;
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
public class PlanBatchOrderPlacementDto implements Identifiable<Integer> {
    @EqualsAndHashCode.Include
    Integer id;
    PlanBatchType planBatchType;
    ReadinessStatus readinessStatus;
    BigDecimal volume;
    String cargoName;
    CounterpartyDto producer;
    String departurePoint;
    String destinationPoint;
    String consignee;
    String consignor;
    String tariffPayer;
    boolean headLossCalculated;
    TransportationOrderDto lastUnloadedOrder;
    String monthlyRequestNumber;
    boolean modified;
    boolean deleted;

    boolean selected;
    AuthorityDocumentDto authorityDocument;

    /**
     * Поле используется только в чузере множественного заказа.
     */
    PlanBatchOrderPlacementGroupRow groupKey;

    public boolean isDraft() {
        return getReadinessStatus() == ReadinessStatus.DRAFT;
    }
}
