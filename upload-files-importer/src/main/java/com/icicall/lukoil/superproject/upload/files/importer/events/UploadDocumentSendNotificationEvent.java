package com.icicall.lukoil.superproject.upload.files.importer.events;

import com.icicall.lukoil.superproject.common.uploads.DataType;
import com.icicall.lukoil.superproject.common.uploads.UploadDocumentHeaderDto;
import com.icicall.lukoil.superproject.common.uploads.UploadResult;
import com.icicall.lukoil.superproject.common.uploads.UploadStatus;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.ShippingDocument;
import lombok.Builder;
import lombok.NonNull;
import lombok.Value;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

@Value
@Builder
public class UploadDocumentSendNotificationEvent {
    boolean checkSentNotification;
    @NonNull
    DataType dataType;
    @NonNull
    String fileName;
    UploadStatus uploadStatus;
    Collection<UploadDocumentHeaderDto> uploadDocumentHeaders;
    ShippingDocument shippingDocument;
    String description;
    LocalDateTime uploadTimestamp;
    List<UploadResult.Message> messages;
}
