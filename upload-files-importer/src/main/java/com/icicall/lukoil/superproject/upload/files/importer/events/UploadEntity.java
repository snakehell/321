package com.icicall.lukoil.superproject.upload.files.importer.events;

import com.icicall.lukoil.superproject.common.uploads.UploadDocumentDto;
import com.icicall.lukoil.superproject.common.uploads.UploadResult;
import com.icicall.lukoil.superproject.common.uploads.UploadStatus;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.ShippingDocument;
import lombok.AllArgsConstructor;
import lombok.Value;

import java.util.List;

@Value
@AllArgsConstructor
public class UploadEntity {
    UploadStatus uploadStatus;
    List<UploadDocumentDto> uploadDocuments;
    ShippingDocument shippingDocument;
    String description;
    List<UploadResult.Message> messages;

    public UploadEntity(UploadStatus uploadStatus,
                        List<UploadDocumentDto> uploadDocuments,
                        ShippingDocument shippingDocument,
                        String description) {
        this(uploadStatus, uploadDocuments, shippingDocument, description, null);
    }
}
