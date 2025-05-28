package com.icicall.lukoil.superproject.common.web.tankerloads;

import com.icicall.lukoil.superproject.common.Identifiable;
import com.icicall.lukoil.superproject.common.contracts.ContractDto;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.enums.ReadinessStatus;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeDto;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchDto;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NonNull;
import lombok.ToString;
import lombok.experimental.FieldDefaults;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.UUID;

import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractField;

@Data
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TankerloadPositionDto implements Serializable, Identifiable<UUID> {

    @EqualsAndHashCode.Include
    @Builder.Default
    UUID id = UUID.randomUUID();
    Integer billOfLadingPlanNumber;
    @ToString.Exclude
    PlanBatchDto planBatch;
    @ToString.Exclude
    TankerloadDto tankerload;
    LoadingInstructionDto loadingInstruction;
    BigDecimal netVolume;
    MaterialTechnicalResourceNodeDto material;
    boolean initial;
    boolean balance;
    ContractDto salesContract;
    TankerloadPositionShipmentStatus tankerloadPositionShipmentStatus;
    boolean deleted;
    boolean copyOrNew;

    public boolean isAssociatedWithBuyer(@NonNull CounterpartyDto buyer) {
        return planBatch != null
                && planBatch.getReadinessStatus() == ReadinessStatus.COMPLETE
                && buyer.equals(planBatch.getCustomer());
    }

    public boolean isNotLinkedWithDeletedPlanBatch() {
        return !extractField(planBatch, PlanBatchDto::isDeleted, false);
    }
}
