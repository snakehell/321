package com.icicall.lukoil.superproject.integration.shippingdocuments.paymentassignments;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.icicall.lukoil.superproject.application.shippingdocuments.DocumentsExtractor;
import com.icicall.lukoil.superproject.application.shippingdocuments.ShippingDocumentFieldHandler;
import com.icicall.lukoil.superproject.application.shippingdocuments.shippingdocumentcodes.ShippingDocumentCodeService;
import com.icicall.lukoil.superproject.application.uploads.UploadDocumentService;
import com.icicall.lukoil.superproject.common.KsssCodeConstants;
import com.icicall.lukoil.superproject.common.uploads.UploadDocumentDto;
import com.icicall.lukoil.superproject.domain.main.currencies.Currency;
import com.icicall.lukoil.superproject.domain.main.requests.IntegrationRequestBody;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.OrderService;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.PaymentDocument;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.ServicePayment;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.ShippingDocument;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.ShippingDocumentCode;
import com.icicall.lukoil.superproject.integration.exporter.ConvertEntityToRequestDtoStrategy;
import com.icicall.lukoil.superproject.integration.exporter.ExportResult;
import com.icicall.lukoil.superproject.integration.utils.EntityUtils;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Value;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.UUID;

import static java.text.MessageFormat.format;
import static java.util.Comparator.comparing;
import static java.util.Comparator.naturalOrder;
import static java.util.Comparator.nullsFirst;
import static java.util.stream.Collectors.groupingBy;
import static java.util.stream.Collectors.maxBy;
import static java.util.stream.Collectors.toList;

@Component
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class ConvertShippingDocumentToPaymentAssignmentDtoStrategy implements
        ConvertEntityToRequestDtoStrategy<Collection<ShippingDocument>, Collection<PaymentAssignmentDto>> {
    ShippingDocumentCodeService shippingDocumentCodeService;
    UploadDocumentService uploadDocumentService;
    ShippingDocumentFieldHandler fieldHandler;
    ResourceBundle messagesBundle;

    @Override
    public Collection<PaymentAssignmentDto> convert(
            Collection<ShippingDocument> shippingDocuments, ExportResult.Builder exportResult) {
        Map<Group, Collection<ServicePayment>> paymentAssignments = new HashMap<>();
        shippingDocuments.forEach(t -> t.getServices()
                .stream()
                .flatMap(s -> s.getPayments().stream())
                .filter(p -> Objects.requireNonNullElse(p.getPaymentSum(), BigDecimal.ZERO).signum() != 0)
                .forEach(p -> paymentAssignments.computeIfAbsent(new Group(t, p), k -> new ArrayList<>()).add(p)));

        return paymentAssignments.entrySet()
                .stream()
                .map(e -> {
                    ShippingDocument shippingDocument = e.getKey().getShippingDocument();
                    Collection<PaymentDocument> paymentDocuments = findPaymentDocuments(shippingDocument);
                    PaymentAssignmentDto paymentAssignmentDto = buildPaymentAssignment(shippingDocument,
                                    paymentDocuments,
                                    e.getKey().getCurrency(),
                                    exportResult);
                    paymentAssignmentDto.setPositions(e.getValue()
                            .stream()
                            .map(p -> buildPosition(p, paymentDocuments))
                            .collect(toList()));

                    return paymentAssignmentDto;
                })
                .collect(toList());
    }

    @Override
    public Collection<IntegrationRequestBody> convert(Collection<ShippingDocument> entity,
                                                      Collection<PaymentAssignmentDto> requestDto,
                                                      ObjectMapper objectMapper) throws JsonProcessingException {
        Collection<IntegrationRequestBody> bodies = new ArrayList<>();

        for (ShippingDocument shippingDocument : entity) {
            Collection<PaymentAssignmentDto> dto = find(shippingDocument, requestDto);
            if (!dto.isEmpty()) {
                bodies.add(convert(shippingDocument, dto, objectMapper));
            } else {
                log.error("Integration payment assignment DTO for shipping document {} not found",
                        shippingDocument.getId());
            }
        }

        return bodies;
    }

    private IntegrationRequestBody convert(ShippingDocument shippingDocument,
                                           Collection<PaymentAssignmentDto> dto,
                                           ObjectMapper objectMapper) throws JsonProcessingException {
        IntegrationRequestBody integrationRequestBody = new IntegrationRequestBody();
        integrationRequestBody.setEntityId(shippingDocument.getId().toString());
        integrationRequestBody.setSerializedBody(objectMapper.writeValueAsString(dto));

        return integrationRequestBody;
    }

    private PaymentAssignmentDto buildPaymentAssignment(ShippingDocument shippingDocument,
                                                        Collection<PaymentDocument> paymentDocuments,
                                                        Currency currency,
                                                        ExportResult.Builder exportResult) {
        PaymentAssignmentDto paymentAssignment = new PaymentAssignmentDto();

        paymentAssignment.setId(findPaymentAssignmentCode(shippingDocument, currency));
        paymentAssignment.setNumber(shippingDocument.getPaymentAssignmentNumber());
        paymentAssignment.setDate(shippingDocument.getPaymentAssignmentDate());
        paymentAssignment.setPlanBatchCode(shippingDocument.getPlanBatch().getId().toString());
        paymentAssignment.setMaterialCode(shippingDocument.getPlanBatch().getMaterial().getCode());
        paymentAssignment.setQuantityIn(fieldHandler.defineQuantityIn(shippingDocument).get());
        paymentAssignment.setQuantityOut(fieldHandler.defineQuantityOut(shippingDocument).get());
        paymentAssignment.setUomCode(KsssCodeConstants.Uom.TON);
        paymentAssignment.setShippingPeriod(shippingDocument.getShippingPeriod().atEndOfMonth());
        paymentAssignment.setPurchaseContractRegistryNumber(
                shippingDocument.getPlanBatch().getTransportationContract().getCode());
        paymentAssignment.setTransportationOrderExternalCode(shippingDocument.getOrderNumber());
        paymentAssignment.setDeparturePointCode(shippingDocument.getDeparturePoint().getCode());
        paymentAssignment.setDestinationPointCode(
                fieldHandler.defineDestinationPoint(shippingDocument).get().getCode());

        paymentAssignment.setPaymentDocuments(buildPaymentDocuments(paymentDocuments, exportResult));

        //TODO: resolve compound sign

        return paymentAssignment;
    }

    private Collection<PaymentDocument> findPaymentDocuments(ShippingDocument shippingDocument) {
        return DocumentsExtractor.get(shippingDocument.getTexts(), PaymentDocument.class)
                .stream()
                .collect(groupingBy(PaymentDocument::getDocumentTypeId,
                        maxBy(comparing(PaymentDocument::getTariffChanges, nullsFirst(naturalOrder()))
                                .thenComparing(PaymentDocument::getCreateDate))))
                .values()
                .stream()
                .filter(Optional::isPresent)
                .map(Optional::get)
                .collect(toList());
    }

    private String findPaymentAssignmentCode(@NotNull ShippingDocument shippingDocument,
                                             @NotNull Currency currency) {
        return shippingDocument.getCodes()
                .stream()
                .filter(c -> Objects.equals(currency.getName(), c.getProperty()))
                .findFirst()
                .orElseGet(() -> {
                    ShippingDocumentCode code = new ShippingDocumentCode();
                    code.setShippingDocument(shippingDocument);
                    code.setCodeType(ShippingDocumentCode.EntityCodeType.PAYMENT_ASSIGNMENT);
                    code.setProperty(currency.getName());
                    code.setValue(UUID.randomUUID().toString());
                    return shippingDocumentCodeService.save(code);
                })
                .getValue();
    }

    private Collection<PaymentDocumentDto> buildPaymentDocuments(Collection<PaymentDocument> paymentDocuments,
                                                                 ExportResult.Builder exportResult) {
        if (CollectionUtils.isEmpty(paymentDocuments)) {
            exportResult.addError(messagesBundle.getString("emptyPaymentDocuments"));
            return Collections.emptyList();
        }

        return paymentDocuments.stream()
                .map(paymentDocument -> {
                    if (paymentDocument.getDocumentHeaderId() == null) {
                        exportResult.addError(
                                format(messagesBundle.getString("unknownUploadDocumentForPaymentDocument"),
                                        paymentDocument.getDocumentPostfix()));
                        return null;
                    }
                    try {
                        UploadDocumentDto uploadDocument =
                                uploadDocumentService.getDocumentDtoByHeaderId(paymentDocument.getDocumentHeaderId());

                        PaymentDocumentDto dto = new PaymentDocumentDto();
                        dto.setDocumentPostfix(paymentDocument.getDocumentPostfix());
                        dto.setText(new String(uploadDocument.getContent(), StandardCharsets.UTF_8));

                        return dto;
                    } catch (Exception e) {
                        exportResult.addError(
                                format(messagesBundle.getString("unknownUploadDocumentIdForPaymentDocument"),
                                        paymentDocument.getDocumentHeaderId(),
                                        paymentDocument.getDocumentPostfix()));
                        return null;
                    }
                })
                .filter(Objects::nonNull)
                .collect(toList());
    }

    private PaymentAssignmentPositionDto buildPosition(ServicePayment servicePayment,
                                                       Collection<PaymentDocument> paymentDocuments) {
        PaymentAssignmentPositionDto dto = new PaymentAssignmentPositionDto();

        dto.setId(servicePayment.getId().toString());
        dto.setServiceProviderCode(servicePayment.getOrderService().getServiceProvider().getCode());
        dto.setServiceSerialNumber(String.valueOf(servicePayment.getOrderService().getServiceSerialNumber()));
        dto.setServiceCode(servicePayment.getService().getCode());
        dto.setUomCode(KsssCodeConstants.Uom.TON);
        dto.setCurrencyCode(servicePayment.getCurrency().getCode());
        dto.setQuantityIn(servicePayment.getQuantityIn());
        dto.setQuantityOut(servicePayment.getQuantityOut());
        dto.setTariff(fieldHandler.calcTariff(servicePayment));
        dto.setPaymentSum(servicePayment.getPaymentSum());
        dto.setVat(servicePayment.getTaxSum());

        if (servicePayment.getTaxRate() != null) {
            dto.setVatRate(servicePayment.getTaxRate().intValue());
        }

        boolean deletedShippingDocument = servicePayment.getOrderService()
                .getShippingDocument()
                .isDeleted();

        dto.setDeleted(EntityUtils.resolveDeletedSign(servicePayment.isDeleted() || deletedShippingDocument));
        dto.setTariffSections(buildTariffSections(servicePayment.getOrderService()));

        findPaymentDocument(paymentDocuments, servicePayment.getPaymentAssignmentOrderNumber())
                .ifPresent(pd -> {
                    dto.setPaymentCode(pd.getPaymentCode());
                    dto.setDocumentPostfix(pd.getDocumentPostfix());
                    dto.setBankAccount(pd.getBankAccount());
                    dto.setCorrespondentAccount(pd.getCorrespondentAccount());
                    dto.setBic(pd.getBic());
                });

        if (servicePayment.getRelatedServicePayment() != null) {
            dto.setParentPositionId(servicePayment.getRelatedServicePayment().getId().toString());
        }

        return dto;
    }

    private Collection<TariffSectionDto> buildTariffSections(OrderService orderService) {
        return orderService.getShippingDocument()
                .getRoute()
                .getRouteSections()
                .stream()
                .filter(s ->
                        Objects.equals(s.getTariffSection().getServiceProvider(), orderService.getServiceProvider()))
                .map(s -> new TariffSectionDto(s.getTariffSection().getCode(), s.getOrdinal().toString()))
                .collect(toList());
    }

    private Optional<PaymentDocument> findPaymentDocument(Collection<PaymentDocument> paymentDocuments,
                                                          Integer paymentAssignmentOrderNumber) {
        return paymentDocuments.stream()
                .filter(pd -> Objects.equals(pd.getPaymentAssignmentOrderNumber(), paymentAssignmentOrderNumber))
                .findFirst();
    }

    private Collection<PaymentAssignmentDto> find(ShippingDocument entity,
                                                  Collection<PaymentAssignmentDto> requestDto) {
        val entityId = entity.getPlanBatch().getId().toString();

        return requestDto.stream()
                .filter(d -> entityId.equals(d.getPlanBatchCode()))
                .collect(toList());
    }

    @Value
    private static class Group {
        ShippingDocument shippingDocument;
        Currency currency;

        Group(ShippingDocument shippingDocument, ServicePayment servicePayment) {
            this.shippingDocument = shippingDocument;
            this.currency = servicePayment.getCurrency();
        }
    }
}
