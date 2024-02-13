package com.icicall.lukoil.superproject.integration.shippingdocuments.freightcosts;

import com.icicall.lukoil.superproject.application.shippingdocuments.ShippingDocumentFieldMapper;
import com.icicall.lukoil.superproject.common.KsssCodeConstants;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.ServicePayment;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.ShippingDocument;
import com.icicall.lukoil.superproject.integration.exporter.ConvertEntityToRequestDtoStrategy;
import com.icicall.lukoil.superproject.integration.exporter.ExportResult;
import com.icicall.lukoil.superproject.integration.utils.EntityUtils;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Collection;
import java.util.Objects;
import java.util.stream.Collectors;

@Component
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ConvertShippingDocumentToFreightCostDtoStrategy implements
        ConvertEntityToRequestDtoStrategy<Collection<ShippingDocument>, Collection<FreightCostDto>> {
    ShippingDocumentFieldMapper fieldMapper;

    @Override
    public Collection<FreightCostDto> convert(
            Collection<ShippingDocument> shippingDocuments, ExportResult.Builder exportResult) {
        return shippingDocuments.stream()
                .map(this::buildFreightCost)
                .collect(Collectors.toList());
    }

    private FreightCostDto buildFreightCost(ShippingDocument shippingDocument) {
        BigDecimal completionRate = shippingDocument.getClosureQuantity()
                .divide(fieldMapper.defineQuantityOut(shippingDocument).get(), 100, RoundingMode.HALF_UP);

        FreightCostDto freightCost = new FreightCostDto();

        freightCost.setPlanBatchCode(shippingDocument.getPlanBatch().getId().toString());
        freightCost.setPaymentAssignmentNumber(shippingDocument.getPaymentAssignmentNumber());
        freightCost.setPaymentAssignmentDate(shippingDocument.getPaymentAssignmentDate());
        freightCost.setMaterialCode(shippingDocument.getPlanBatch().getMaterial().getCode());
        freightCost.setQuantityOut(fieldMapper.defineQuantityOut(shippingDocument).get()
                .multiply(completionRate)
                .setScale(3, RoundingMode.HALF_UP));
        freightCost.setQuantityIn(fieldMapper.defineQuantityIn(shippingDocument).get()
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
        position.setTariff(calcTariff(servicePayment));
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

    private BigDecimal calcTariff(ServicePayment servicePayment) {
        if (servicePayment.getPaymentSum() == null) {
            return null;
        }
        return servicePayment.getPaymentSum()
                .divide(servicePayment.getQuantityIn(), 2, RoundingMode.HALF_UP);
    }
}
