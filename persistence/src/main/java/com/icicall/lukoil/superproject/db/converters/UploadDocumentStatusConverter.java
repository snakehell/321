package com.icicall.lukoil.superproject.db.converters;

import com.icicall.lukoil.superproject.common.uploads.UploadDocumentEventStatus;
import org.jooq.impl.EnumConverter;

public class UploadDocumentStatusConverter extends EnumConverter<String, UploadDocumentEventStatus> {
    public UploadDocumentStatusConverter() {
        super(String.class, UploadDocumentEventStatus.class);
    }
}
