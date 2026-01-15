package com.icicall.lukoil.superproject.integration.shippingdocuments.routetelegrams;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.icicall.lukoil.superproject.application.shippingdocuments.ShippingDocumentFieldHandler;
import com.icicall.lukoil.superproject.common.KsssCodeConstants;
import com.icicall.lukoil.superproject.domain.main.requests.IntegrationRequestBody;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.ShippingDocument;
import com.icicall.lukoil.superproject.integration.exporter.ConvertEntityToRequestDtoStrategy;
import com.icicall.lukoil.superproject.integration.exporter.ExportResult;
import com.icicall.lukoil.superproject.integration.utils.EntityUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class ConvertShippingDocumentToRouteTelegramDtoStrategy implements
        ConvertEntityToRequestDtoStrategy<Collection<ShippingDocument>, Collection<RouteTelegramDto>> {
    ShippingDocumentFieldHandler fieldHandler;

    @Override
    public Collection<RouteTelegramDto> convert(
            Collection<ShippingDocument> shippingDocuments, ExportResult.Builder exportResult) {
        return shippingDocuments.stream()
                .map(t -> {
                    val planBatch = t.getPlanBatch();

                    RouteTelegramDto dto = new RouteTelegramDto();

                    dto.setId(t.getId().toString());
                    dto.setNumber(t.getRouteTelegramNumber());
                    dto.setDate(t.getRouteTelegramDate());
                    dto.setPaymentAssignmentNumber(t.getPaymentAssignmentNumber());
                    dto.setPaymentAssignmentDate(t.getPaymentAssignmentDate());
                    dto.setPlanBatchNumber(planBatch.getId().toString());
                    dto.setMaterialCode(planBatch.getMaterial().getCode());
                    dto.setQuantityIn(fieldHandler.defineQuantityIn(t).get());
                    dto.setQuantityOut(fieldHandler.defineQuantityOut(t).get());
                    dto.setUomCode(KsssCodeConstants.Uom.TON);
                    dto.setDeparturePointCode(fieldHandler.getDeparturePoint(t).getCode());
                    dto.setDestinationPointCode(fieldHandler.getDestinationPoint(t).getCode());
                    dto.setShippingPeriod(planBatch.getShippingPeriod().atEndOfMonth());
                    dto.setDeleted(EntityUtils.resolveDeletedSign(t.isDeleted()));
                    dto.setInnerNominationNumber(t.getRouteTelegramExternalCode());

                    //TODO: check fields - quantityOver

                    return dto;
                })
                .collect(Collectors.toList());
    }

    @Override
    public Collection<IntegrationRequestBody> convert(Collection<ShippingDocument> entity,
                                                      Collection<RouteTelegramDto> requestDto,
                                                      ObjectMapper objectMapper) throws JsonProcessingException {
        Collection<IntegrationRequestBody> bodies = new ArrayList<>(entity.size());

        for (ShippingDocument shippingDocument : entity) {
            Optional<RouteTelegramDto> dto = find(shippingDocument, requestDto);
            if (dto.isPresent()) {
                bodies.add(convert(shippingDocument, dto.get(), objectMapper));
            } else {
                log.error("Integration route telegram DTO for shipping document {} not found",
                        shippingDocument.getId());
            }
        }

        return bodies;
    }

    private IntegrationRequestBody convert(ShippingDocument shippingDocument,
                                           RouteTelegramDto dto,
                                           ObjectMapper objectMapper) throws JsonProcessingException {
        IntegrationRequestBody integrationRequestBody = new IntegrationRequestBody();
        integrationRequestBody.setEntityId(shippingDocument.getId().toString());
        integrationRequestBody.setSerializedBody(objectMapper.writeValueAsString(dto));

        return integrationRequestBody;
    }

    private Optional<RouteTelegramDto> find(ShippingDocument entity, Collection<RouteTelegramDto> requestDto) {
        val entityId = entity.getId().toString();

        return requestDto.stream()
                .filter(d -> entityId.equals(d.getId()))
                .findFirst();
    }
}
