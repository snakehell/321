package com.icicall.lukoil.superproject.integration.shippingdocuments.freightcosts;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.icicall.lukoil.superproject.application.shippingdocuments.freightcosts.FreightCosts;
import com.icicall.lukoil.superproject.common.KsssCodeConstants;
import com.icicall.lukoil.superproject.domain.main.requests.IntegrationRequestBody;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.FreightCost;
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
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class ConvertShippingDocumentToFreightCostDtoStrategy implements
        ConvertEntityToRequestDtoStrategy<Collection<ShippingDocument>, Collection<FreightCostDto>> {
    FreightCosts freightCosts;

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
        Collection<FreightCost> foundFreightCosts = freightCosts.findBy(shippingDocument.getId());
        val deletedFreightCosts = foundFreightCosts.stream().allMatch(FreightCost::isDeleted);

        Collection<FreightCostPositionDto> positions = foundFreightCosts.stream()
                .map(this::buildPosition)
                .collect(Collectors.toList());

        val planBatch = shippingDocument.getPlanBatch();

        FreightCostDto freightCost = new FreightCostDto();

        freightCost.setPlanBatchCode(planBatch.getId().toString());
        freightCost.setPaymentAssignmentNumber(shippingDocument.getPaymentAssignmentNumber());
        freightCost.setPaymentAssignmentDate(shippingDocument.getPaymentAssignmentDate());
        freightCost.setMaterialCode(planBatch.getMaterial().getCode());
        freightCost.setQuantityOut(findQuantityOut(foundFreightCosts, deletedFreightCosts));
        freightCost.setQuantityIn(findQuantityIn(foundFreightCosts, deletedFreightCosts));
        freightCost.setUomCode(KsssCodeConstants.Uom.TON);
        freightCost.setPositions(positions);

        return freightCost;
    }

    private BigDecimal findQuantityOut(Collection<FreightCost> foundFreightCosts, boolean deletedFreightCosts) {
        return foundFreightCosts.stream()
                .filter(f -> deletedFreightCosts || !f.isDeleted())
                .min(Comparator.comparing(FreightCost::getQuantityOut, Comparator.naturalOrder()))
                .map(FreightCost::getQuantityOut)
                .get();
    }

    private BigDecimal findQuantityIn(Collection<FreightCost> foundFreightCosts, boolean deletedFreightCosts) {
        return foundFreightCosts.stream()
                .filter(f -> deletedFreightCosts || !f.isDeleted())
                .max(Comparator.comparing(FreightCost::getQuantityIn, Comparator.naturalOrder()))
                .map(FreightCost::getQuantityIn)
                .get();
    }

    private FreightCostPositionDto buildPosition(FreightCost freightCost) {
        FreightCostPositionDto position = new FreightCostPositionDto();

        position.setPaymentAssignmentId(freightCost.getServicePayment().getId().toString());
        position.setQuantityIn(freightCost.getQuantityIn());
        position.setQuantityOut(freightCost.getQuantityOut());
        position.setTariff(freightCost.getTariff());
        position.setPaymentSum(freightCost.getPaymentSum());
        position.setVat(freightCost.getTaxSum());
        if (freightCost.getTaxRate() != null) {
            position.setVatRate(freightCost.getTaxRate().intValue());
        }
        position.setDeleted(EntityUtils.resolveDeletedSign(freightCost.isDeleted()));

        return position;
    }

    private Optional<FreightCostDto> find(ShippingDocument entity, Collection<FreightCostDto> requestDto) {
        val entityId = entity.getPlanBatch().getId().toString();

        return requestDto.stream()
                .filter(d -> entityId.equals(d.getPlanBatchCode()))
                .findFirst();
    }
}
