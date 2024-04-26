package com.icicall.lukoil.superproject.upload.files.importer.shippingdocuments;

import com.icicall.lukoil.superproject.common.uploads.UploadDocumentDto;
import com.icicall.lukoil.superproject.common.uploads.UploadDocumentEventStatus;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.ShippingDocument;
import lombok.Value;

import java.util.List;

@Value
public class ShippingDocumentTextsEvent {
    ShippingDocument shippingDocument;
    List<UploadDocumentDto> uploadDocuments;
    String notifyType;
    UploadDocumentEventStatus uploadDocumentEventStatus;
}
