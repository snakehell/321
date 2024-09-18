package com.icicall.lukoil.superproject.upload.files.importer.events;

import com.icicall.lukoil.superproject.common.uploads.DataType;
import com.icicall.lukoil.superproject.common.uploads.UploadDocumentHeaderDto;
import com.icicall.lukoil.superproject.common.uploads.UploadStatus;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.ShippingDocument;
import lombok.Builder;
import lombok.NonNull;
import lombok.Value;

import java.util.Collection;

@Value
@Builder
public class UploadDocumentSendNotificationEvent {
    @NonNull
    DataType dataType;
    @NonNull
    String fileName;
    UploadStatus uploadStatus;
    Collection<UploadDocumentHeaderDto> uploadDocumentHeaders;
    ShippingDocument shippingDocument;
}
