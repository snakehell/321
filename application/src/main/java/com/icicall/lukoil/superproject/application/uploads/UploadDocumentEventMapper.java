package com.icicall.lukoil.superproject.application.uploads;

import com.icicall.lukoil.superproject.application.DtoMapper;
import com.icicall.lukoil.superproject.application.Entities;
import com.icicall.lukoil.superproject.common.uploads.UploadConfigurationDto;
import com.icicall.lukoil.superproject.common.uploads.UploadDocumentEventDto;
import com.icicall.lukoil.superproject.domain.main.uploads.UploadConfiguration;
import com.icicall.lukoil.superproject.domain.main.uploads.UploadDocumentEvent;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

import static com.icicall.lukoil.superproject.application.uploads.UploadDocumentEventMapper.MethodNames.CONVERT_TO_INSTANT;
import static com.icicall.lukoil.superproject.application.uploads.UploadDocumentEventMapper.MethodNames.CONVERT_TO_LOCAL_DATE_TIME;
import static com.icicall.lukoil.superproject.application.uploads.UploadDocumentEventMapper.MethodNames.CONVERT_TO_UPLOAD_CONFIGURATION;
import static com.icicall.lukoil.superproject.application.uploads.UploadDocumentEventMapper.MethodNames.CONVERT_TO_UPLOAD_CONFIGURATION_DTO;

@Mapper
public abstract class UploadDocumentEventMapper implements DtoMapper<UploadDocumentEvent, UploadDocumentEventDto> {
    @Autowired
    Entities entities;

    @Mapping(target = "createdTimestamp", ignore = true)
    @Mapping(target = "occurrenceTimestamp", source = "occurrenceTimestamp", qualifiedByName = CONVERT_TO_INSTANT)
    @Mapping(target = "uploadTimestamp", source = "uploadTimestamp", qualifiedByName = CONVERT_TO_INSTANT)
    @Mapping(target = "processedTimestamp", source = "processedTimestamp", qualifiedByName = CONVERT_TO_INSTANT)
    @Mapping(target = "uploadConfiguration",
            source = "uploadConfiguration",
            qualifiedByName = CONVERT_TO_UPLOAD_CONFIGURATION)
    public abstract UploadDocumentEvent mapToEntity(UploadDocumentEventDto dto);

    @Override
    @Mapping(target = "occurrenceTimestamp",
            source = "occurrenceTimestamp",
            qualifiedByName = CONVERT_TO_LOCAL_DATE_TIME)
    @Mapping(target = "uploadTimestamp", source = "uploadTimestamp", qualifiedByName = CONVERT_TO_LOCAL_DATE_TIME)
    @Mapping(target = "processedTimestamp", source = "processedTimestamp", qualifiedByName = CONVERT_TO_LOCAL_DATE_TIME)
    @Mapping(target = "uploadConfiguration",
            source = "uploadConfiguration",
            qualifiedByName = CONVERT_TO_UPLOAD_CONFIGURATION_DTO)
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

    @Named(CONVERT_TO_UPLOAD_CONFIGURATION)
    UploadConfiguration convertToUploadConfiguration(UploadConfigurationDto uploadConfiguration) {
        if (uploadConfiguration != null) {
            return entities.get(uploadConfiguration.getId(), UploadConfiguration.class);
        }
        return null;
    }

    @Named(CONVERT_TO_UPLOAD_CONFIGURATION_DTO)
    UploadConfigurationDto convertToUploadConfigurationDto(UploadConfiguration uploadConfiguration) {
        if (uploadConfiguration != null) {
            return new UploadConfigurationDto(uploadConfiguration.getId(),
                    uploadConfiguration.getName(),
                    uploadConfiguration.getDisplayName());
        }
        return null;
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    static final class MethodNames {
        static final String CONVERT_TO_INSTANT = "convertToInstant";
        static final String CONVERT_TO_LOCAL_DATE_TIME = "convertToLocalDateTime";
        static final String CONVERT_TO_UPLOAD_CONFIGURATION = "convertToUploadConfiguration";
        static final String CONVERT_TO_UPLOAD_CONFIGURATION_DTO = "convertToUploadConfigurationDto";
    }
}
