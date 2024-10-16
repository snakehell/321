package com.icicall.lukoil.superproject.upload.files.importer.impl;

import com.icicall.lukoil.superproject.common.uploads.UploadResult;

public interface DtoValidationStrategy<D> {
    void validate(D dto, UploadResult.Builder status);
}
