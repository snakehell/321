package com.icicall.lukoil.superproject.application.uploads;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.icicall.lukoil.superproject.common.uploads.UploadDocumentNotificationDto;
import com.icicall.lukoil.superproject.common.uploads.stages.UploadDocumentStageDto;
import com.icicall.lukoil.superproject.domain.main.uploads.UploadDocumentNotification;
import com.icicall.lukoil.superproject.domain.main.uploads.stages.UploadDocumentStage;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.Named;
import org.springframework.beans.factory.annotation.Autowired;

import static com.icicall.lukoil.superproject.application.uploads.UploadDocumentEventMapper.MethodNames.CONVERT_TO_INSTANT;

@Mapper(uses = UploadDocumentEventMapper.class)
public abstract class UploadDocumentObjectsMapper {

    @Autowired
    private ObjectMapper objectMapper;

    @Mapping(target = "startTimestamp", source = "startTimestamp", qualifiedByName = CONVERT_TO_INSTANT)
    @Mapping(target = "endTimestamp", source = "endTimestamp", qualifiedByName = CONVERT_TO_INSTANT)
    @Mapping(target = "serializedDetails",
            source = "details",
            qualifiedByName = MethodNames.CONVERT_TO_SERIALIZED_DETAILS)
    public abstract UploadDocumentStage mapToEntity(UploadDocumentStageDto<?> dto,
                                                    @MappingTarget UploadDocumentStage entity);

    @Mapping(target = "timestamp", source = "timestamp", qualifiedByName = CONVERT_TO_INSTANT)
    @Mapping(target = "serializedDetails",
            source = "details",
            qualifiedByName = MethodNames.CONVERT_TO_SERIALIZED_DETAILS)
    public abstract UploadDocumentNotification mapToEntity(UploadDocumentNotificationDto<?> dto,
                                                           @MappingTarget UploadDocumentNotification entity);

    @Named(MethodNames.CONVERT_TO_SERIALIZED_DETAILS)
    String convertToSerializedDetails(Object details) throws JsonProcessingException {
        if (details != null) {
            return objectMapper.writeValueAsString(details);
        }
        return null;
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    static final class MethodNames {
        static final String CONVERT_TO_SERIALIZED_DETAILS = "convertToSerializedDetails";
    }
}
