package com.icicall.lukoil.superproject.application.shippingdocuments.freightcosts;

import com.icicall.lukoil.superproject.domain.main.shippingdocuments.ShippingDocument;

import java.time.LocalDate;
import java.util.List;

public interface ShippingDocumentsToExportFreightCostsQuery {
    List<ShippingDocument> perform(LocalDate since, LocalDate till);
}
