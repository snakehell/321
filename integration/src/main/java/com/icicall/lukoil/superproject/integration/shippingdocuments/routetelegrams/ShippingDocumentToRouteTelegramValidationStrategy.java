package com.icicall.lukoil.superproject.integration.shippingdocuments.routetelegrams;

import com.icicall.lukoil.superproject.application.shippingdocuments.ShippingDocumentFieldHandler;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.ShippingDocument;
import com.icicall.lukoil.superproject.integration.exporter.ExportResult;
import com.icicall.lukoil.superproject.integration.shippingdocuments.ShippingDocumentValidationStrategy;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

@Component
@Qualifier("shippingDocumentToRouteTelegram")
public class ShippingDocumentToRouteTelegramValidationStrategy extends ShippingDocumentValidationStrategy {

    public ShippingDocumentToRouteTelegramValidationStrategy(ShippingDocumentFieldHandler fieldMapper) {
        super(fieldMapper);
    }

    @Override
    protected void validateSpecific(ShippingDocument entity, ExportResult.Builder exportResult) {
        //TODO: implement
    }
}
