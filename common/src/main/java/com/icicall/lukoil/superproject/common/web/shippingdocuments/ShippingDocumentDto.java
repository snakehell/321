package com.icicall.lukoil.superproject.common.web.shippingdocuments;

import com.icicall.lukoil.superproject.common.Identifiable;
import com.icicall.lukoil.superproject.common.web.enums.PaymentOrderStatus;
import com.icicall.lukoil.superproject.common.web.planbatches.PipeTransportation;
import com.icicall.lukoil.superproject.common.web.routes.RouteDto;
import com.icicall.lukoil.superproject.common.web.utils.StringUtils;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class ShippingDocumentDto implements Serializable, Identifiable<UUID>, PipeTransportation {
    @EqualsAndHashCode.Include
    UUID id;
    String orderNumber;
    StatusDto status;
    String paymentAssignmentNumber;
    LocalDate paymentAssignmentDate;
    String routeTelegramNumber;
    LocalDate routeTelegramDate;
    RouteDto route;
    BigDecimal reconciliationRouteTelegramMass;
    BigDecimal reconciliationActualMass;
    boolean deleted;
    PaymentOrderStatus paymentOrderStatus;
    List<OrderServiceDto> services;
    List<DocumentTextDto> texts;

    @Override
    public BigDecimal getQuantityIn() {
        if (services == null || services.isEmpty()) {
            return null;
        }
        return services.stream()
                .filter(s -> s.getPayments() != null && !s.getPayments().isEmpty())
                .min(Comparator.comparing(OrderServiceDto::getProviderSerialNumber)
                        .thenComparing(OrderServiceDto::getServiceSerialNumber))
                .stream()
                .flatMap(s -> s.getPayments().stream())
                .filter(p -> p.getRelatedServicePaymentId() == null)
                .max(Comparator.comparing(ServicePaymentDto::getQuantityOut))
                .map(ServicePaymentDto::getQuantityIn)
                .orElse(null);
    }

    @Override
    public BigDecimal getQuantityOut() {
        if (services == null || services.isEmpty()) {
            return null;
        }
        return services.stream()
                .filter(s -> s.getPayments() != null && !s.getPayments().isEmpty())
                .max(Comparator.comparing(OrderServiceDto::getProviderSerialNumber)
                        .thenComparing(OrderServiceDto::getServiceSerialNumber))
                .stream()
                .flatMap(s -> s.getPayments().stream())
                .filter(p -> p.getRelatedServicePaymentId() == null)
                .min(Comparator.comparing(ServicePaymentDto::getQuantityOut))
                .map(ServicePaymentDto::getQuantityOut)
                .orElse(null);
    }

    public boolean isRouteTelegramExists() {
        return !StringUtils.isBlank(routeTelegramNumber) || routeTelegramDate != null;
    }
}
