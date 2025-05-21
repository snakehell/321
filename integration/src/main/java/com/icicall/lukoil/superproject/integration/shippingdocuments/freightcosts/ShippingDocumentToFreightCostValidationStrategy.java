package com.icicall.lukoil.superproject.integration.shippingdocuments.freightcosts;

import com.icicall.lukoil.superproject.application.shippingdocuments.ShippingDocumentFieldHandler;
import com.icicall.lukoil.superproject.application.shippingdocuments.freightcosts.FreightCosts;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.OrderService;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.ShippingDocument;
import com.icicall.lukoil.superproject.integration.exporter.ExportResult;
import com.icicall.lukoil.superproject.integration.shippingdocuments.ShippingDocumentValidationStrategy;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

import static java.lang.String.format;

@Component
@Qualifier("shippingDocumentToFreightCost")
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ShippingDocumentToFreightCostValidationStrategy extends ShippingDocumentValidationStrategy {
    FreightCosts freightCosts;

    public ShippingDocumentToFreightCostValidationStrategy(ShippingDocumentFieldHandler fieldHandler,
                                                           FreightCosts freightCosts) {
        super(fieldHandler);
        this.freightCosts = freightCosts;
    }

    @Override
    protected void validateSpecific(ShippingDocument entity, ExportResult.Builder exportResult) {
        if (!StringUtils.hasText(entity.getPaymentAssignmentNumber())) {
            exportResult.addError(format("У заказа %s отсутствует номер ЗП", entity.getId()));
        }
        if (!StringUtils.hasText(entity.getRouteTelegramNumber())) {
            exportResult.addError(format("У заказа %s отсутствует номер МП", entity.getId()));
        }
        if (!freightCosts.isFreightCostsExists(entity.getId())) {
            exportResult.addError(format("У заказа %s отсутствует фрахтовые расходы для передачи", entity.getId()));
        }

        //TODO: dummy, check request status instead
        boolean paymentAssignmentSent = Objects.requireNonNullElse(entity.getServices(), List.<OrderService>of())
                .stream()
                .flatMap(s -> s.getPayments().stream())
                .filter(p -> !p.isDeleted())
                .filter(p -> Objects.requireNonNullElse(p.getPaymentSum(), BigDecimal.ZERO).signum() != 0)
                .allMatch(p -> StringUtils.hasText(p.getExternalCode()));

        if (!paymentAssignmentSent) {
            exportResult.addError(format("ЗП по заказу %s не принята в SAP", entity.getId()));
        }
    }
}
