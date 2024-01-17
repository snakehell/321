package com.icicall.lukoil.superproject.db.converters;

import com.icicall.lukoil.superproject.common.uploads.UploadDocumentEventSource;
import org.jooq.impl.EnumConverter;

public class UploadDocumentSourceConverter extends EnumConverter<String, UploadDocumentEventSource> {
    public UploadDocumentSourceConverter() {
        super(String.class, UploadDocumentEventSource.class);
    }
}
