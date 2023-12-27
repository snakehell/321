package com.icicall.lukoil.superproject.integration.planbatchlinks;

import com.icicall.lukoil.superproject.application.Entities;
import com.icicall.lukoil.superproject.application.transportationorders.TransportationOrderFieldMapper;
import com.icicall.lukoil.superproject.common.KsssCodeConstants;
import com.icicall.lukoil.superproject.domain.main.Amount;
import com.icicall.lukoil.superproject.domain.main.enums.PlanBatchType;
import com.icicall.lukoil.superproject.domain.main.planbatches.PlanBatch;
import com.icicall.lukoil.superproject.domain.main.planbatches.PlanBatchCode;
import com.icicall.lukoil.superproject.domain.main.planbatches.RelatedPlanBatch;
import com.icicall.lukoil.superproject.integration.exporter.ConvertEntityToRequestDtoStrategy;
import com.icicall.lukoil.superproject.integration.exporter.ExportResult;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.Collection;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ConvertPlanBatchToPlanBatchLinkStrategy implements
        ConvertEntityToRequestDtoStrategy<Collection<PlanBatch>, Collection<PlanBatchLink>> {
    Entities entities;
    TransportationOrderFieldMapper transportationOrderFieldMapper;

    @Override
    public Collection<PlanBatchLink> convert(Collection<PlanBatch> entity, ExportResult.Builder exportResult) {
        return entity.stream()
                .map(p -> {
                    PlanBatchLink planBatchLink = new PlanBatchLink();
                    planBatchLink.setId(findPaymentAssignmentCode(p));
                    planBatchLink.setPlanBatchNumber(p.getId().toString());
                    planBatchLink.setDeleted(resolveDeletedSign(p));
                    planBatchLink.setPositions(buildPositions(p));

                    return planBatchLink;
                })
                .collect(Collectors.toList());
    }

    private String findPaymentAssignmentCode(@NotNull PlanBatch planBatch) {
        return planBatch.getCodes()
                .stream()
                .filter(c -> c.getCodeType() == PlanBatchCode.EntityCodeType.PLAN_BATCH_LINK_OUTBOUND)
                .findFirst()
                .orElseGet(() -> {
                    PlanBatchCode code = new PlanBatchCode();
                    code.setPlanBatch(planBatch);
                    code.setCodeType(PlanBatchCode.EntityCodeType.PLAN_BATCH_LINK_OUTBOUND);
                    code.setValue(UUID.randomUUID().toString());
                    return entities.save(code);
                })
                .getValue();
    }

    private Boolean resolveDeletedSign(PlanBatch planBatch) {
        return planBatch.isDeleted() || CollectionUtils.isEmpty(planBatch.getChildPlanBatches())
                ? true
                : null;
    }

    private Collection<PlanBatchLinkPosition> buildPositions(PlanBatch planBatch) {
        return planBatch.getChildPlanBatches()
                .stream()
                .map(RelatedPlanBatch::getChildPlanBatch)
                .map(p -> {
                    PlanBatchLinkPosition position = new PlanBatchLinkPosition();
                    position.setPlanBatchNumber(p.getId().toString());

                    Quantity quantity = resolveLinkedQuantity(p);
                    position.setQuantityNet(quantity.getValue());
                    position.setUomCode(quantity.getUomCode());

                    return position;
                })
                .collect(Collectors.toList());
    }

    private Quantity resolveLinkedQuantity(PlanBatch linkedPlanBatch) {
        return Optional.of(linkedPlanBatch)
                .filter(p -> p.getBusinessOperation().getPlanBatchType() == PlanBatchType.AGENT_OIL)
                .filter(p -> p.getTransportationOrder() != null)
                .flatMap(p -> transportationOrderFieldMapper.defineQuantityOut(p.getTransportationOrder()))
                .map(v -> new Quantity(v, KsssCodeConstants.Uom.TON))
                .orElseGet(() -> new Quantity(linkedPlanBatch.getAmount()));
    }

    @Getter(AccessLevel.PRIVATE)
    @AllArgsConstructor
    private static class Quantity {
        BigDecimal value;
        String uomCode;

        public Quantity(Amount amount) {
            this.value = amount.getValue();
            this.uomCode = amount.getUom().getCode();
        }
    }
}
