package com.icicall.lukoil.superproject.upload.files.importer;

import com.icicall.lukoil.superproject.common.uploads.UploadDocumentEventDto;
import com.icicall.lukoil.superproject.domain.main.uploads.UploadDocumentEvent;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

import static com.icicall.lukoil.superproject.upload.files.importer.UploadDocumentEventMapper.MethodNames.CONVERT_TO_INSTANT;

@Mapper
public abstract class UploadDocumentEventMapper {
    @Mapping(target = "createdTimestamp", ignore = true)
    @Mapping(target = "uploadTimestamp", source = "uploadTimestamp", qualifiedByName = CONVERT_TO_INSTANT)
    @Mapping(target = "processedTimestamp", source = "processedTimestamp", qualifiedByName = CONVERT_TO_INSTANT)
    @Mapping(target = "status", ignore = true)
    abstract UploadDocumentEvent mapToEntity(UploadDocumentEventDto dto);

    @Named(CONVERT_TO_INSTANT)
    Instant convertToInstant(LocalDateTime localDateTime) {
        if (localDateTime != null) {
            return Instant.from(localDateTime.atZone(ZoneId.systemDefault()));
        }
        return null;
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    static final class MethodNames {
        static final String CONVERT_TO_INSTANT = "convertToInstant";
    }
}
