package com.icicall.lukoil.superproject.application.uploads;

import com.icicall.lukoil.superproject.common.uploads.SearchCriteria;
import com.icicall.lukoil.superproject.common.uploads.UploadDocumentDto;
import com.icicall.lukoil.superproject.common.uploads.UploadDocumentEventDto;
import com.icicall.lukoil.superproject.common.uploads.UploadDocumentHeaderDto;
import com.icicall.lukoil.superproject.common.uploads.UploadDocumentState;
import com.icicall.lukoil.superproject.common.uploads.filescontent.UploadDocumentContentDto;
import com.icicall.lukoil.superproject.common.uploads.stages.UploadDocumentStageDto;
import com.icicall.lukoil.superproject.domain.main.uploads.UploadDocumentEvent;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import javax.validation.constraints.NotNull;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.domain.main.uploads.ProcessingStatus.Status.FAILED;
import static com.icicall.lukoil.superproject.domain.main.uploads.ProcessingStatus.Status.UPLOADED;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UploadDocumentEventService {
    UploadDocumentEvents uploadDocumentEvents;
    UploadDocumentEventsQuery uploadDocumentEventsQuery;
    UploadDocumentContents uploadDocumentContents;
    UploadDocumentStageService uploadDocumentStageService;
    UploadDocumentContentMapper uploadDocumentContentMapper;
    UploadDocumentEventMapper uploadDocumentEventMapper;
    ApplicationEventPublisher publisher;

    public List<UploadDocumentEventDto> getAll(SearchCriteria searchCriteria) {
        return uploadDocumentEventsQuery.perform(searchCriteria);
    }

    public List<? extends UploadDocumentContentDto> getFileContent(@NotNull UUID uploadDocumentEventId) {
        return uploadDocumentContents.getFileContent(uploadDocumentEventId, null)
                .stream()
                .map(uploadDocumentContentMapper::mapToDto)
                .collect(Collectors.toList());
    }

    public List<? extends UploadDocumentContentDto> getFileContentToProcess(@NotNull UUID uploadDocumentEventId) {
        return uploadDocumentContents.getFileContent(uploadDocumentEventId, List.of(UPLOADED, FAILED))
                .stream()
                .map(uploadDocumentContentMapper::mapToDto)
                .collect(Collectors.toList());
    }

    public UploadDocumentEventDto get(@NonNull UUID id) {
        return uploadDocumentEventMapper.mapToDto(uploadDocumentEvents.get(id));
    }

    @Transactional
    public UploadDocumentEvent save(UploadDocumentEventDto event) {
        return uploadDocumentEvents.add(uploadDocumentEventMapper.mapToEntity(event));
    }

    @Transactional
    public <T> UploadDocumentEvent save(UploadDocumentEventDto event, UploadDocumentStageDto<T> stage) {
        return save(event, List.of(stage));
    }

    @Transactional
    public <T> UploadDocumentEvent save(UploadDocumentEventDto event, Collection<UploadDocumentStageDto<T>> stages) {
        UploadDocumentEvent saved = uploadDocumentEvents.add(uploadDocumentEventMapper.mapToEntity(event));

        stages.forEach(st -> uploadDocumentStageService.ensure(st, saved.getId()));

        return saved;
    }

    @Transactional
    public <T> void save(UploadDocumentEventDto event,
                         UploadDocumentStageDto<T> stage,
                         Collection<? extends UploadDocumentContentDto> fileContent) {
        UploadDocumentEvent savedEvent = uploadDocumentEvents.add(uploadDocumentEventMapper.mapToEntity(event));
        uploadDocumentStageService.ensure(stage, event.getId());

        if (!CollectionUtils.isEmpty(fileContent)) {
            fileContent.stream()
                    .map(uploadDocumentContentMapper::mapToEntity)
                    .forEach(f -> {
                        f.setUploadDocumentEvent(savedEvent);
                        uploadDocumentContents.add(f);
                    });
        }
    }

    public void saveUploadedFile(UploadDocumentEventDto uploadDocumentEventDto, byte[] content) {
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

        publisher.publishEvent(new SaveUploadedFileEvent(uploadDocumentDto));
    }
}
