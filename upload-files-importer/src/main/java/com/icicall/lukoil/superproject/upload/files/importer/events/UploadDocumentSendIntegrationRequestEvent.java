package com.icicall.lukoil.superproject.upload.files.importer.events;

import com.icicall.lukoil.superproject.common.uploads.DataType;
import com.icicall.lukoil.superproject.common.uploads.UploadStatus;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.ShippingDocument;
import lombok.NonNull;
import lombok.Value;

@Value
public class UploadDocumentSendIntegrationRequestEvent {
    @NonNull
    DataType dataType;
    @NonNull
    String fileName;
    UploadStatus uploadStatus;
    ShippingDocument shippingDocument;
}
