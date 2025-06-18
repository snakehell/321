package com.icicall.lukoil.superproject.application.uploads;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.icicall.lukoil.superproject.common.uploads.UploadDocumentNotificationDto;
import com.icicall.lukoil.superproject.domain.main.uploads.UploadDocumentNotification;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Service
@Transactional
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UploadDocumentNotificationService {
    UploadDocumentNotifications uploadDocumentNotifications;
    UploadDocumentObjectsMapper mapper;
    ObjectMapper objectMapper;

    public <T> void save(UploadDocumentNotificationDto<T> uploadDocumentNotification) {
        UploadDocumentNotification entity = new UploadDocumentNotification();
        entity.setUploadDocumentEventId(uploadDocumentNotification.getUploadDocumentEventId());

        mapper.mapToEntity(uploadDocumentNotification, entity);
        uploadDocumentNotifications.add(entity);
    }

    @Transactional(readOnly = true)
    public <T> Optional<T> findLastNotificationDetails(
            @NonNull UUID uploadDocumentEventId,
            @NonNull String notifyType,
            @NonNull TypeReference<T> detailsTypeReference) throws JsonProcessingException {
        Optional<String> details =
                uploadDocumentNotifications.findLastNotificationDetails(uploadDocumentEventId, notifyType);
        if (details.isPresent()) {
            return Optional.ofNullable(objectMapper.readerFor(detailsTypeReference)
                    .readValue(details.get()));
        }

        return Optional.empty();
    }
}
