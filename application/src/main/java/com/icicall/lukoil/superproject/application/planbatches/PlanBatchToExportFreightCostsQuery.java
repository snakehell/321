package com.icicall.lukoil.superproject.application.planbatches;

import com.icicall.lukoil.superproject.domain.main.shippingdocuments.ShippingDocument;

import java.util.List;

public interface PlanBatchToExportFreightCostsQuery {
    List<ShippingDocument> perform(Integer planBatchId);
}
