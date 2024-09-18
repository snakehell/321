package com.icicall.lukoil.superproject.db.converters;

import com.icicall.lukoil.superproject.common.uploads.UploadStatus;
import org.jooq.impl.EnumConverter;

public class UploadDocumentStatusConverter extends EnumConverter<String, UploadStatus> {
    public UploadDocumentStatusConverter() {
        super(String.class, UploadStatus.class);
    }
}
