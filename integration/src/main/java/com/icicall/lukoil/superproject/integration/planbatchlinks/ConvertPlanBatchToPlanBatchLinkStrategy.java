package com.icicall.lukoil.superproject.integration.planbatchlinks;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.icicall.lukoil.superproject.application.Entities;
import com.icicall.lukoil.superproject.application.shippingdocuments.ShippingDocumentFieldHandler;
import com.icicall.lukoil.superproject.common.KsssCodeConstants;
import com.icicall.lukoil.superproject.domain.main.Amount;
import com.icicall.lukoil.superproject.domain.main.enums.PlanBatchType;
import com.icicall.lukoil.superproject.domain.main.planbatches.PlanBatch;
import com.icicall.lukoil.superproject.domain.main.planbatches.PlanBatchCode;
import com.icicall.lukoil.superproject.domain.main.planbatches.RelatedPlanBatch;
import com.icicall.lukoil.superproject.domain.main.requests.IntegrationRequestBody;
import com.icicall.lukoil.superproject.integration.exporter.ConvertEntityToRequestDtoStrategy;
import com.icicall.lukoil.superproject.integration.exporter.ExportResult;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class ConvertPlanBatchToPlanBatchLinkStrategy implements
        ConvertEntityToRequestDtoStrategy<Collection<PlanBatch>, Collection<PlanBatchLink>> {
    Entities entities;
    ShippingDocumentFieldHandler shippingDocumentFieldHandler;

    @Override
    public Collection<PlanBatchLink> convert(Collection<PlanBatch> entity, ExportResult.Builder exportResult) {
        return entity.stream()
                .map(p -> {
                    PlanBatchLink planBatchLink = new PlanBatchLink();
                    planBatchLink.setId(findPLanBatchLinkCode(p));
                    planBatchLink.setPlanBatchNumber(p.getId().toString());
                    planBatchLink.setDeleted(resolveDeletedSign(p));
                    planBatchLink.setPositions(buildPositions(p));

                    return planBatchLink;
                })
                .collect(Collectors.toList());
    }

    @Override
    public Collection<IntegrationRequestBody> convert(Collection<PlanBatch> entity,
                                                      Collection<PlanBatchLink> requestDto,
                                                      ObjectMapper objectMapper) throws JsonProcessingException {
        Collection<IntegrationRequestBody> bodies = new ArrayList<>(entity.size());

        for (PlanBatch planBatch : entity) {
            Optional<PlanBatchLink> dto = find(planBatch, requestDto);
            if (dto.isPresent()) {
                bodies.add(convert(planBatch, dto.get(), objectMapper));
            } else {
                log.error("Integration plan batch link DTO {} not found", planBatch.getId());
            }
        }

        return bodies;
    }

    private IntegrationRequestBody convert(PlanBatch planBatch,
                                           PlanBatchLink dto,
                                           ObjectMapper objectMapper) throws JsonProcessingException {
        IntegrationRequestBody integrationRequestBody = new IntegrationRequestBody();
        integrationRequestBody.setEntityId(planBatch.getId().toString());
        integrationRequestBody.setEntityIntegrationVersion(planBatch.getIntegrationVersion());
        integrationRequestBody.setSerializedBody(objectMapper.writeValueAsString(dto));

        return integrationRequestBody;
    }

    private String findPLanBatchLinkCode(@NotNull PlanBatch planBatch) {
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
                .filter(p -> p.getShippingDocument() != null)
                .flatMap(p -> shippingDocumentFieldHandler.defineQuantityOut(p.getShippingDocument()))
                .map(v -> new Quantity(v, KsssCodeConstants.Uom.TON))
                .orElseGet(() -> new Quantity(linkedPlanBatch.getAmount()));
    }

    private Optional<PlanBatchLink> find(PlanBatch entity, Collection<PlanBatchLink> requestDto) {
        val entityId = entity.getId().toString();

        return requestDto.stream()
                .filter(d -> entityId.equals(d.getPlanBatchNumber()))
                .findFirst();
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
