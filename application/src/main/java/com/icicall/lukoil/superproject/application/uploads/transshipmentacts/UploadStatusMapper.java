package com.icicall.lukoil.superproject.application.uploads.transshipmentacts;

import com.icicall.lukoil.superproject.common.uploads.UploadStatus;
import org.mapstruct.Mapper;

@Mapper
public interface UploadStatusMapper {
    UploadStatus mapToUploadStatus(com.icicall.lukoil.superproject.domain.main.uploads.UploadStatus status);
}
