package com.icicall.lukoil.superproject.application.uploads;

import com.icicall.lukoil.superproject.application.DtoMapper;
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

import static com.icicall.lukoil.superproject.application.uploads.UploadDocumentEventMapper.MethodNames.CONVERT_TO_INSTANT;
import static com.icicall.lukoil.superproject.application.uploads.UploadDocumentEventMapper.MethodNames.CONVERT_TO_LOCAL_DATE_TIME;

@Mapper
public abstract class UploadDocumentEventMapper implements DtoMapper<UploadDocumentEvent, UploadDocumentEventDto> {
    @Mapping(target = "createdTimestamp", ignore = true)
    @Mapping(target = "occurrenceTimestamp", source = "occurrenceTimestamp", qualifiedByName = CONVERT_TO_INSTANT)
    @Mapping(target = "uploadTimestamp", source = "uploadTimestamp", qualifiedByName = CONVERT_TO_INSTANT)
    @Mapping(target = "processedTimestamp", source = "processedTimestamp", qualifiedByName = CONVERT_TO_INSTANT)
    public abstract UploadDocumentEvent mapToEntity(UploadDocumentEventDto dto);

    @Override
    @Mapping(target = "occurrenceTimestamp",
            source = "occurrenceTimestamp",
            qualifiedByName = CONVERT_TO_LOCAL_DATE_TIME)
    @Mapping(target = "uploadTimestamp", source = "uploadTimestamp", qualifiedByName = CONVERT_TO_LOCAL_DATE_TIME)
    @Mapping(target = "processedTimestamp", source = "processedTimestamp", qualifiedByName = CONVERT_TO_LOCAL_DATE_TIME)
    public abstract UploadDocumentEventDto mapToDto(UploadDocumentEvent entity);

    @Named(CONVERT_TO_INSTANT)
    Instant convertToInstant(LocalDateTime localDateTime) {
        if (localDateTime != null) {
            return Instant.from(localDateTime.atZone(ZoneId.systemDefault()));
        }
        return null;
    }

    @Named(CONVERT_TO_LOCAL_DATE_TIME)
    LocalDateTime convertToLocalDateTime(Instant instant) {
        if (instant != null) {
            return LocalDateTime.ofInstant(instant, ZoneId.systemDefault());
        }
        return null;
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    static final class MethodNames {
        static final String CONVERT_TO_INSTANT = "convertToInstant";
        static final String CONVERT_TO_LOCAL_DATE_TIME = "convertToLocalDateTime";
    }
}
