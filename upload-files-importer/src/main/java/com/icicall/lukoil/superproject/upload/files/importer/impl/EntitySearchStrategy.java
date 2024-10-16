package com.icicall.lukoil.superproject.upload.files.importer.impl;

import com.icicall.lukoil.superproject.common.uploads.UploadResult;

import java.util.Optional;

public interface EntitySearchStrategy<D, E> {
    Optional<E> findCorrespondingEntity(D dto, UploadResult.Builder<E> status);
}
