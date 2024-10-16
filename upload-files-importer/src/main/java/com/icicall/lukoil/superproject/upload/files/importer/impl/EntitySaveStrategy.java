package com.icicall.lukoil.superproject.upload.files.importer.impl;

import com.icicall.lukoil.superproject.common.uploads.UploadResult;

public interface EntitySaveStrategy<E> {
    E save(E entity, UploadResult.Builder<E> status);
}
