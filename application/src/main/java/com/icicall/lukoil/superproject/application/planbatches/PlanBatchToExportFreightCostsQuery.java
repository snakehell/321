package com.icicall.lukoil.superproject.application.planbatches;

import com.icicall.lukoil.superproject.domain.main.shippingdocuments.ShippingDocument;

import java.util.Optional;

public interface PlanBatchToExportFreightCostsQuery {
    Optional<ShippingDocument> perform(Integer planBatchId);
}
