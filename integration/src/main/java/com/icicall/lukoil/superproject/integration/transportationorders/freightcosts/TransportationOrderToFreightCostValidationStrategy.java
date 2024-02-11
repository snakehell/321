package com.icicall.lukoil.superproject.integration.transportationorders.freightcosts;

import com.icicall.lukoil.superproject.application.transportationorders.TransportationOrderFieldMapper;
import com.icicall.lukoil.superproject.domain.main.transportationorders.OrderService;
import com.icicall.lukoil.superproject.domain.main.transportationorders.TransportationOrder;
import com.icicall.lukoil.superproject.integration.exporter.ExportResult;
import com.icicall.lukoil.superproject.integration.transportationorders.TransportationOrderValidationStrategy;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

import static java.lang.String.format;

@Component
@Qualifier("transportationOrderToFreightCost")
public class TransportationOrderToFreightCostValidationStrategy extends TransportationOrderValidationStrategy {

    public TransportationOrderToFreightCostValidationStrategy(TransportationOrderFieldMapper fieldMapper) {
        super(fieldMapper);
    }

    @Override
    protected void validateSpecific(TransportationOrder entity, ExportResult.Builder exportResult) {
        if (!StringUtils.hasText(entity.getPaymentAssignmentNumber())) {
            exportResult.addError(format("У заказа %s отсутствует номер ЗП", entity.getId()));
        }
        if (!StringUtils.hasText(entity.getRouteTelegramNumber())) {
            exportResult.addError(format("У заказа %s отсутствует номер МП", entity.getId()));
        }
        if (fieldMapper.defineQuantityIn(entity).isEmpty()) {
            exportResult.addError(format("У заказа %s отсутствует объем на голове", entity.getId()));
        }
        if (fieldMapper.defineQuantityOut(entity).isEmpty()) {
            exportResult.addError(format("У заказа %s отсутствует объем на конце", entity.getId()));
        }
        if (entity.getClosureQuantity() == null && entity.getClosureQuantity().signum() != 0) {
            if (fieldMapper.defineQuantityOut(entity).isEmpty()) {
                exportResult.addError(format("У заказа %s отсутствует объем при закрытии", entity.getId()));
            }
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
