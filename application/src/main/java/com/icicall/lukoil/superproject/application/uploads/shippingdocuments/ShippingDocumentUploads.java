package com.icicall.lukoil.superproject.application.uploads.shippingdocuments;

import com.icicall.lukoil.superproject.domain.main.shippingdocuments.ShippingDocumentUpload;
import lombok.NonNull;

import java.util.Optional;

public interface ShippingDocumentUploads {

    Optional<ShippingDocumentUpload> find(@NonNull String paymentAssignmentNumber);

    ShippingDocumentUpload add(@NonNull ShippingDocumentUpload shippingDocumentUpload);
}
