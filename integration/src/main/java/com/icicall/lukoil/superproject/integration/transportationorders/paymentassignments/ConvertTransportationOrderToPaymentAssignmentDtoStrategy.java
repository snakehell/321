package com.icicall.lukoil.superproject.integration.transportationorders.paymentassignments;

import com.icicall.lukoil.superproject.application.transportationorders.DocumentsExtractor;
import com.icicall.lukoil.superproject.application.transportationorders.TransportationOrderFieldMapper;
import com.icicall.lukoil.superproject.application.transportationorders.transportationordercodes.TransportationOrderCodeService;
import com.icicall.lukoil.superproject.application.uploads.UploadDocumentService;
import com.icicall.lukoil.superproject.common.KsssCodeConstants;
import com.icicall.lukoil.superproject.common.uploads.UploadDocumentDto;
import com.icicall.lukoil.superproject.domain.main.currencies.Currency;
import com.icicall.lukoil.superproject.domain.main.transportationorders.OrderService;
import com.icicall.lukoil.superproject.domain.main.transportationorders.PaymentDocument;
import com.icicall.lukoil.superproject.domain.main.transportationorders.ServicePayment;
import com.icicall.lukoil.superproject.domain.main.transportationorders.TransportationOrder;
import com.icicall.lukoil.superproject.domain.main.transportationorders.TransportationOrderCode;
import com.icicall.lukoil.superproject.integration.exporter.ConvertEntityToRequestDtoStrategy;
import com.icicall.lukoil.superproject.integration.exporter.ExportResult;
import com.icicall.lukoil.superproject.integration.utils.EntityUtils;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Value;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.math.RoundingMode;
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
import java.util.stream.Collectors;

import static java.text.MessageFormat.format;

@Component
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ConvertTransportationOrderToPaymentAssignmentDtoStrategy implements
        ConvertEntityToRequestDtoStrategy<Collection<TransportationOrder>, Collection<PaymentAssignmentDto>> {
    TransportationOrderCodeService transportationOrderCodeService;
    UploadDocumentService uploadDocumentService;
    TransportationOrderFieldMapper fieldMapper;
    ResourceBundle messagesBundle;

    @Override
    public Collection<PaymentAssignmentDto> convert(
            Collection<TransportationOrder> transportationOrders, ExportResult.Builder exportResult) {
        Map<Group, Collection<ServicePayment>> paymentAssignments = new HashMap<>();
        transportationOrders.forEach(t -> t.getServices()
                .stream()
                .flatMap(s -> s.getPayments().stream())
                .filter(p -> Objects.requireNonNullElse(p.getPaymentSum(), BigDecimal.ZERO).signum() != 0)
                .forEach(p -> paymentAssignments.computeIfAbsent(new Group(t, p), k -> new ArrayList<>()).add(p)));

        return paymentAssignments.entrySet()
                .stream()
                .map(e -> {
                    TransportationOrder transportationOrder = e.getKey().getTransportationOrder();
                    Collection<PaymentDocument> paymentDocuments = findPaymentDocuments(transportationOrder);
                    PaymentAssignmentDto paymentAssignmentDto = buildPaymentAssignment(transportationOrder,
                                    paymentDocuments,
                                    e.getKey().getCurrency(),
                                    exportResult);
                    paymentAssignmentDto.setPositions(e.getValue()
                            .stream()
                            .map(p -> buildPosition(p, paymentDocuments))
                            .collect(Collectors.toList()));

                    return paymentAssignmentDto;
                })
                .collect(Collectors.toList());
    }

    private PaymentAssignmentDto buildPaymentAssignment(TransportationOrder transportationOrder,
                                                        Collection<PaymentDocument> paymentDocuments,
                                                        Currency currency,
                                                        ExportResult.Builder exportResult) {
        PaymentAssignmentDto paymentAssignment = new PaymentAssignmentDto();

        paymentAssignment.setId(findPaymentAssignmentCode(transportationOrder, currency));
        paymentAssignment.setNumber(transportationOrder.getPaymentAssignmentNumber());
        paymentAssignment.setDate(transportationOrder.getPaymentAssignmentDate());
        paymentAssignment.setPlanBatchCode(transportationOrder.getPlanBatch().getId().toString());
        paymentAssignment.setMaterialCode(transportationOrder.getMaterial().getCode());
        paymentAssignment.setQuantityIn(fieldMapper.defineQuantityIn(transportationOrder).get());
        paymentAssignment.setQuantityOut(fieldMapper.defineQuantityOut(transportationOrder).get());
        paymentAssignment.setUomCode(KsssCodeConstants.Uom.TON);
        paymentAssignment.setShippingPeriod(transportationOrder.getShippingPeriod().atEndOfMonth());
        paymentAssignment.setPurchaseContractRegistryNumber(transportationOrder.getTransportationContract().getCode());
        paymentAssignment.setTransportationOrderExternalCode(transportationOrder.getNumber());
        paymentAssignment.setCompoundSign(transportationOrder.getCompounding());
        paymentAssignment.setDeparturePointCode(transportationOrder.getDeparturePoint().getCode());
        paymentAssignment.setDestinationPointCode(
                fieldMapper.defineDestinationPoint(transportationOrder).get().getCode());

        paymentAssignment.setPaymentDocuments(buildPaymentDocuments(paymentDocuments, exportResult));

        return paymentAssignment;
    }

    private Collection<PaymentDocument> findPaymentDocuments(TransportationOrder transportationOrder) {
        return DocumentsExtractor.get(transportationOrder.getDocuments(), PaymentDocument.class);
    }

    private String findPaymentAssignmentCode(@NotNull TransportationOrder transportationOrder,
                                             @NotNull Currency currency) {
        return transportationOrder.getCodes()
                .stream()
                .filter(c -> Objects.equals(currency.getName(), c.getProperty()))
                .findFirst()
                .orElseGet(() -> {
                    TransportationOrderCode code = new TransportationOrderCode();
                    code.setTransportationOrder(transportationOrder);
                    code.setCodeType(TransportationOrderCode.EntityCodeType.PAYMENT_ASSIGNMENT);
                    code.setProperty(currency.getName());
                    code.setValue(UUID.randomUUID().toString());
                    return transportationOrderCodeService.save(code);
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
                .collect(Collectors.toList());
    }

    private PaymentAssignmentPositionDto buildPosition(ServicePayment servicePayment,
                                                       Collection<PaymentDocument> paymentDocuments) {
        PaymentAssignmentPositionDto dto = new PaymentAssignmentPositionDto();

        dto.setId(servicePayment.getId().toString());
        dto.setServiceProviderCode(servicePayment.getOrderService().getServiceProvider().getCode());
        dto.setServiceCode(servicePayment.getService().getCode());
        dto.setUomCode(KsssCodeConstants.Uom.TON);
        dto.setCurrencyCode(servicePayment.getCurrency().getCode());
        dto.setQuantityIn(servicePayment.getQuantityIn());
        dto.setQuantityOut(servicePayment.getQuantityOut());
        dto.setTariff(calcTariff(servicePayment));
        dto.setPaymentSum(servicePayment.getPaymentSum());
        dto.setVat(servicePayment.getTaxSum());

        if (servicePayment.getTaxRate() != null) {
            dto.setVatRate(servicePayment.getTaxRate().intValue());
        }

        boolean deletedTransportationOrder = servicePayment.getOrderService()
                .getTransportationOrder()
                .isDeleted();

        dto.setDeleted(EntityUtils.resolveDeletedSign(servicePayment.isDeleted() || deletedTransportationOrder));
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
        return orderService.getTransportationOrder()
                .getRoute()
                .getRouteSections()
                .stream()
                .filter(s ->
                        Objects.equals(s.getTariffSection().getServiceProvider(), orderService.getServiceProvider()))
                .map(s -> new TariffSectionDto(s.getTariffSection().getCode(), s.getOrdinal().toString()))
                .collect(Collectors.toList());
    }

    private BigDecimal calcTariff(ServicePayment servicePayment) {
        if (servicePayment.getPaymentSum() == null) {
            return null;
        }

        BigDecimal quantity = servicePayment.isHeadLossCalculated()
                ? servicePayment.getQuantityIn()
                : servicePayment.getQuantityOut();

        return servicePayment.getPaymentSum()
                .divide(quantity, 2, RoundingMode.HALF_UP);
    }

    private Optional<PaymentDocument> findPaymentDocument(Collection<PaymentDocument> paymentDocuments,
                                                          Integer paymentAssignmentOrderNumber) {
        return paymentDocuments.stream()
                .filter(pd -> Objects.equals(pd.getPaymentAssignmentOrderNumber(), paymentAssignmentOrderNumber))
                .findFirst();
    }

    @Value
    private static class Group {
        TransportationOrder transportationOrder;
        Currency currency;

        Group(TransportationOrder transportationOrder, ServicePayment servicePayment) {
            this.transportationOrder = transportationOrder;
            this.currency = servicePayment.getCurrency();
        }
    }
}
