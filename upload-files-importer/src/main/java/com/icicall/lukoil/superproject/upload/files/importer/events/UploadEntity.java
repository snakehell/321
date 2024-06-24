package com.icicall.lukoil.superproject.upload.files.importer.events;

import com.icicall.lukoil.superproject.common.uploads.UploadDocumentDto;
import com.icicall.lukoil.superproject.common.uploads.UploadDocumentEventStatus;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.ShippingDocument;
import lombok.Value;

import java.util.List;

@Value
public class UploadEntity {
    UploadDocumentEventStatus uploadDocumentEventStatus;
    List<UploadDocumentDto> uploadDocuments;
    ShippingDocument shippingDocument;
}
