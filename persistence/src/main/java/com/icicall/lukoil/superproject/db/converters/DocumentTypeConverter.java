package com.icicall.lukoil.superproject.db.converters;

import com.icicall.lukoil.superproject.common.responsiblepersons.DocumentType;
import org.jooq.impl.EnumConverter;

public class DocumentTypeConverter extends EnumConverter<String, DocumentType> {
    public DocumentTypeConverter() {
        super(String.class, DocumentType.class);
    }
}
