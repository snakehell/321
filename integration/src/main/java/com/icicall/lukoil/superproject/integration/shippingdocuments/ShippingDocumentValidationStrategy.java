package com.icicall.lukoil.superproject.integration.shippingdocuments;

import com.icicall.lukoil.superproject.application.shippingdocuments.ShippingDocumentFieldHandler;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.ShippingDocument;
import com.icicall.lukoil.superproject.integration.exporter.EntityValidationStrategy;
import com.icicall.lukoil.superproject.integration.exporter.ExportResult;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public abstract class ShippingDocumentValidationStrategy implements EntityValidationStrategy<ShippingDocument> {
    protected final ShippingDocumentFieldHandler fieldHandler;

    @Override
    public void validate(ShippingDocument entity, ExportResult.Builder exportResult) {
        //TODO: implement
        validateSpecific(entity, exportResult);
    }

    protected abstract void validateSpecific(ShippingDocument entity, ExportResult.Builder exportResult);
}
