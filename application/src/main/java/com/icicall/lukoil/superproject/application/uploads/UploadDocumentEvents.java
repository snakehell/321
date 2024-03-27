package com.icicall.lukoil.superproject.application.uploads;

import com.icicall.lukoil.superproject.domain.main.uploads.UploadDocumentEvent;
import lombok.NonNull;

import java.util.UUID;

public interface UploadDocumentEvents {

    UploadDocumentEvent add(UploadDocumentEvent uploadDocumentEvent);

    UploadDocumentEvent get(@NonNull UUID id);
}
