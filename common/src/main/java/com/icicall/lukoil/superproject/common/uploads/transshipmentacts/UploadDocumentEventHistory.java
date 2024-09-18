package com.icicall.lukoil.superproject.common.uploads.transshipmentacts;

import com.icicall.lukoil.superproject.common.uploads.UploadDocumentEventDto;
import com.icicall.lukoil.superproject.common.uploads.UploadResult;
import com.icicall.lukoil.superproject.common.uploads.UploadStatus;
import lombok.Builder;
import lombok.Value;

import java.util.List;

@Value
@Builder
public class UploadDocumentEventHistory {
    UploadDocumentEventDto event;

    UploadStatus parsingStatus;
    List<UploadResult.Message> parsingMessages;

    UploadStatus processingStatus;
    List<ProcessedActPosition> receipts;
    List<ProcessedActPosition> dispatches;

    UploadStatus savingStatus;
}
