package com.icicall.lukoil.superproject.application.uploads;

import com.icicall.lukoil.superproject.common.uploads.UploadDocumentDto;
import lombok.Value;

@Value
public class SaveUploadedFileEvent {
    UploadDocumentDto uploadDocumentDto;
}
