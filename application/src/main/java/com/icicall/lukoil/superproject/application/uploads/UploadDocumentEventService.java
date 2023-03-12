package com.icicall.lukoil.superproject.application.uploads;

import com.icicall.lukoil.superproject.common.uploads.SearchCriteria;
import com.icicall.lukoil.superproject.common.uploads.UploadDocumentDto;
import com.icicall.lukoil.superproject.common.uploads.UploadDocumentEventDto;
import com.icicall.lukoil.superproject.common.uploads.UploadDocumentHeaderDto;
import com.icicall.lukoil.superproject.common.uploads.UploadDocumentState;
import com.icicall.lukoil.superproject.common.uploads.filescontent.UploadDocumentContentDto;
import com.icicall.lukoil.superproject.domain.main.uploads.UploadDocumentEvent;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.validation.constraints.NotNull;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UploadDocumentEventService {

    UploadDocumentEventsQuery uploadDocumentEventsQuery;
    UploadDocumentEvents uploadDocumentEvents;
    UploadDocumentEventMapper mapper;
    UploadDocumentContentMapper uploadDocumentContentMapper;
    ApplicationEventPublisher publisher;

    public List<UploadDocumentEventDto> getAll(SearchCriteria searchCriteria) {
        return uploadDocumentEventsQuery.perform(searchCriteria);
    }

    @Transactional
    public void upload(UploadDocumentEventDto uploadDocumentEventDto, byte[] content) {
        UploadDocumentEvent entity = mapper.mapToEntity(uploadDocumentEventDto);
        entity.setUploadTimestamp(Instant.now());
        entity.setProcessedTimestamp(Instant.now());
        entity.setStatus(UploadDocumentEvent.Status.PARSING_ERROR);

        uploadDocumentEvents.add(entity);

        publisher.publishEvent(buildEvent(uploadDocumentEventDto, content));
    }

    private SaveUploadedFileEvent buildEvent(UploadDocumentEventDto uploadDocumentEventDto, byte[] content) {
        UploadDocumentHeaderDto uploadDocumentHeaderDto = UploadDocumentHeaderDto.builder()
                .id(uploadDocumentEventDto.getUploadDocumentHeaderId())
                .fileName(uploadDocumentEventDto.getFileName())
                .contentType(uploadDocumentEventDto.getContentType())
                .description(uploadDocumentEventDto.getDescription())
                .state(UploadDocumentState.CREATED)
                .dataType(uploadDocumentEventDto.getDataType())
                .username(uploadDocumentEventDto.getUploadUsername())
                .build();
        UploadDocumentDto uploadDocumentDto = UploadDocumentDto.builder()
                .header(uploadDocumentHeaderDto)
                .content(content)
                .build();
        return new SaveUploadedFileEvent(uploadDocumentDto);
    }

    public List<? extends UploadDocumentContentDto> getFileContent(@NotNull UUID uploadDocumentEventId) {
        return uploadDocumentEvents.getFileContent(uploadDocumentEventId)
                .stream()
                .map(uploadDocumentContentMapper::mapToDto)
                .collect(Collectors.toList());
    }
}
