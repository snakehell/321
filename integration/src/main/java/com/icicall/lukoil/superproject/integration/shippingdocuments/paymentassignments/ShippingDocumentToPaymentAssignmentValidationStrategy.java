package com.icicall.lukoil.superproject.integration.shippingdocuments.paymentassignments;

import com.icicall.lukoil.superproject.application.shippingdocuments.ShippingDocumentFieldHandler;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.ShippingDocument;
import com.icicall.lukoil.superproject.integration.exporter.ExportResult;
import com.icicall.lukoil.superproject.integration.shippingdocuments.ShippingDocumentValidationStrategy;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

@Component
@Qualifier("shippingDocumentToPaymentAssignment")
public class ShippingDocumentToPaymentAssignmentValidationStrategy extends ShippingDocumentValidationStrategy {

    public ShippingDocumentToPaymentAssignmentValidationStrategy(ShippingDocumentFieldHandler fieldHandler) {
        super(fieldHandler);
    }

    @Override
    protected void validateSpecific(ShippingDocument entity, ExportResult.Builder exportResult) {
        //TODO: implement
    }
}
