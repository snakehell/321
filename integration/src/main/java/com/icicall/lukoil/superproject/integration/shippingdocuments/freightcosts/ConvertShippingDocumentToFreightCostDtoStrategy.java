package com.icicall.lukoil.superproject.integration.shippingdocuments.freightcosts;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.icicall.lukoil.superproject.application.shippingdocuments.ShippingDocumentFieldHandler;
import com.icicall.lukoil.superproject.common.KsssCodeConstants;
import com.icicall.lukoil.superproject.domain.main.requests.IntegrationRequestBody;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.ServicePayment;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.ShippingDocument;
import com.icicall.lukoil.superproject.integration.exporter.ConvertEntityToRequestDtoStrategy;
import com.icicall.lukoil.superproject.integration.exporter.ExportResult;
import com.icicall.lukoil.superproject.integration.utils.EntityUtils;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class ConvertShippingDocumentToFreightCostDtoStrategy implements
        ConvertEntityToRequestDtoStrategy<Collection<ShippingDocument>, Collection<FreightCostDto>> {
    ShippingDocumentFieldHandler fieldHandler;

    @Override
    public Collection<FreightCostDto> convert(
            Collection<ShippingDocument> shippingDocuments, ExportResult.Builder exportResult) {
        return shippingDocuments.stream()
                .map(this::buildFreightCost)
                .collect(Collectors.toList());
    }

    @Override
    public Collection<IntegrationRequestBody> convert(Collection<ShippingDocument> entity,
                                                      Collection<FreightCostDto> requestDto,
                                                      ObjectMapper objectMapper) throws JsonProcessingException {
        Collection<IntegrationRequestBody> bodies = new ArrayList<>(entity.size());

        for (ShippingDocument shippingDocument : entity) {
            Optional<FreightCostDto> dto = find(shippingDocument, requestDto);
            if (dto.isPresent()) {
                bodies.add(convert(shippingDocument, dto.get(), objectMapper));
            } else {
                log.error("Integration freight cost DTO for shipping document {} not found", shippingDocument.getId());
            }
        }

        return bodies;
    }

    private IntegrationRequestBody convert(ShippingDocument shippingDocument,
                                           FreightCostDto dto,
                                           ObjectMapper objectMapper) throws JsonProcessingException {
        IntegrationRequestBody integrationRequestBody = new IntegrationRequestBody();
        integrationRequestBody.setEntityId(shippingDocument.getId().toString());
        integrationRequestBody.setSerializedBody(objectMapper.writeValueAsString(dto));

        return integrationRequestBody;
    }

    private FreightCostDto buildFreightCost(ShippingDocument shippingDocument) {
        BigDecimal completionRate = shippingDocument.getClosureQuantity()
                .divide(fieldHandler.defineQuantityOut(shippingDocument).get(), 100, RoundingMode.HALF_UP);

        FreightCostDto freightCost = new FreightCostDto();

        freightCost.setPlanBatchCode(shippingDocument.getPlanBatch().getId().toString());
        freightCost.setPaymentAssignmentNumber(shippingDocument.getPaymentAssignmentNumber());
        freightCost.setPaymentAssignmentDate(shippingDocument.getPaymentAssignmentDate());
        freightCost.setMaterialCode(shippingDocument.getPlanBatch().getMaterial().getCode());
        freightCost.setQuantityOut(fieldHandler.defineQuantityOut(shippingDocument).get()
                .multiply(completionRate)
                .setScale(3, RoundingMode.HALF_UP));
        freightCost.setQuantityIn(fieldHandler.defineQuantityIn(shippingDocument).get()
                .multiply(completionRate)
                .setScale(3, RoundingMode.HALF_UP));
        freightCost.setUomCode(KsssCodeConstants.Uom.TON);
        freightCost.setPositions(buildPositions(shippingDocument, completionRate));

        return freightCost;
    }

    private Collection<FreightCostPositionDto> buildPositions(ShippingDocument shippingDocument,
                                                              BigDecimal completionRate) {
        return shippingDocument.getServices()
                .stream()
                .flatMap(i -> i.getPayments().stream())
                .filter(i -> Objects.requireNonNullElse(i.getPaymentSum(), BigDecimal.ZERO).signum() != 0)
                .map(i -> buildPosition(i, completionRate))
                .collect(Collectors.toList());
    }

    private FreightCostPositionDto buildPosition(ServicePayment servicePayment, BigDecimal completionRate) {
        FreightCostPositionDto position = new FreightCostPositionDto();

        position.setPaymentAssignmentId(servicePayment.getId().toString());
        position.setQuantityIn(servicePayment.getQuantityIn()
                .multiply(completionRate)
                .setScale(3, RoundingMode.HALF_UP));
        position.setQuantityOut(servicePayment.getQuantityOut()
                .multiply(completionRate)
                .setScale(3, RoundingMode.HALF_UP));
        position.setTariff(fieldHandler.calcTariff(servicePayment));
        position.setPaymentSum(servicePayment.getPaymentSum());
        position.setVat(servicePayment.getTaxSum());
        if (servicePayment.getTaxRate() != null) {
            position.setVatRate(servicePayment.getTaxRate().intValue());
        }
        boolean deletedShippingDocument = servicePayment.getOrderService()
                .getShippingDocument()
                .isDeleted();

        position.setDeleted(EntityUtils.resolveDeletedSign(servicePayment.isDeleted() || deletedShippingDocument));

        return position;
    }

    private Optional<FreightCostDto> find(ShippingDocument entity, Collection<FreightCostDto> requestDto) {
        val entityId = entity.getPlanBatch().getId().toString();

        return requestDto.stream()
                .filter(d -> entityId.equals(d.getPlanBatchCode()))
                .findFirst();
    }
}
