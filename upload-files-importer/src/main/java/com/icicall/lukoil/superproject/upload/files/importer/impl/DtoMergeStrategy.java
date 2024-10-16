package com.icicall.lukoil.superproject.upload.files.importer.impl;

import com.icicall.lukoil.superproject.common.uploads.UploadResult;

public interface DtoMergeStrategy<D, E> {
    void merge(D dto, E entity, UploadResult.Builder<E> status);
}
