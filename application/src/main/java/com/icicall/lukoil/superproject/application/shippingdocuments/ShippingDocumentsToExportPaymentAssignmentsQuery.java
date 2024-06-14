package com.icicall.lukoil.superproject.application.shippingdocuments;

import com.icicall.lukoil.superproject.domain.main.shippingdocuments.ShippingDocument;

import java.time.LocalDate;
import java.util.List;

public interface ShippingDocumentsToExportPaymentAssignmentsQuery {
    List<ShippingDocument> perform(LocalDate since, LocalDate till);
}
