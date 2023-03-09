package com.icicall.lukoil.superproject.application.uploads;

import com.icicall.lukoil.superproject.common.uploads.UploadDocumentEventDto;
import com.icicall.lukoil.superproject.domain.main.uploads.UploadDocumentEvent;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper
public abstract class UploadDocumentEventMapper {
    @Mapping(target = "createdTimestamp", ignore = true)
    @Mapping(target = "uploadTimestamp", ignore = true)
    @Mapping(target = "processedTimestamp", ignore = true)
    @Mapping(target = "status", ignore = true)
    abstract UploadDocumentEvent mapToEntity(UploadDocumentEventDto dto);
}
