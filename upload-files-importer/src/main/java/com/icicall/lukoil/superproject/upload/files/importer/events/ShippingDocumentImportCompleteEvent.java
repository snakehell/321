package com.icicall.lukoil.superproject.upload.files.importer.events;

import lombok.EqualsAndHashCode;
import lombok.Singular;
import lombok.Value;
import lombok.experimental.SuperBuilder;

import java.util.Collection;

@Value
@SuperBuilder
@EqualsAndHashCode(callSuper = true)
public class ShippingDocumentImportCompleteEvent extends UploadDocumentImportCompleteEvent<Collection<UploadEntity>> {
    @Singular
    Collection<UploadEntity> results;
}
