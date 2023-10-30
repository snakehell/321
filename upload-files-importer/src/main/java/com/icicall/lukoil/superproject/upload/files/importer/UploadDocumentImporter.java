package com.icicall.lukoil.superproject.upload.files.importer;

import com.icicall.lukoil.superproject.application.uploads.SaveUploadedFileEvent;
import com.icicall.lukoil.superproject.application.uploads.UploadDocumentContentMapper;
import com.icicall.lukoil.superproject.application.uploads.UploadDocumentContents;
import com.icicall.lukoil.superproject.application.uploads.UploadDocumentEventService;
import com.icicall.lukoil.superproject.application.uploads.UploadDocumentEvents;
import com.icicall.lukoil.superproject.common.uploads.UploadDocumentDto;
import com.icicall.lukoil.superproject.common.uploads.UploadDocumentEventDto;
import com.icicall.lukoil.superproject.common.uploads.UploadDocumentEventStatus;
import com.icicall.lukoil.superproject.common.uploads.UploadDocumentHeaderDto;
import com.icicall.lukoil.superproject.common.uploads.UploadDocumentState;
import com.icicall.lukoil.superproject.common.uploads.UploadResult;
import com.icicall.lukoil.superproject.common.uploads.filescontent.UploadDocumentContentDto;
import com.icicall.lukoil.superproject.domain.main.uploads.ProcessingStatus;
import com.icicall.lukoil.superproject.domain.main.uploads.UploadDocumentEvent;
import com.icicall.lukoil.superproject.parser.UploadConfigurationDto;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.StringJoiner;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UploadDocumentImporter {
    UploadConfigurationService uploadConfigurationService;
    UploadDocumentEventService uploadDocumentEventService;
    UploadDocumentEvents uploadDocumentEvents;
    UploadDocumentContents uploadDocumentContents;
    UploadDocumentEventMapper mapper;
    UploadDocumentContentMapper uploadDocumentContentMapper;
    ApplicationEventPublisher publisher;
    UploadDocumentParseProcessor parser;
    UploadDocumentImportProcessor importer;

    @Transactional
    public <T extends UploadDocumentContentDto> Collection<UploadResult.Message> importData(
            UploadDocumentEventDto uploadDocumentEventDto,
            byte[] content) {

        List<UploadConfigurationDto<UploadDocumentContentDto>> uploadConfigurations =
                uploadConfigurationService.find(uploadDocumentEventDto.getDataType());

        return doImport(uploadDocumentEventDto, uploadConfigurations, content);
    }

    @Transactional
    public <T extends UploadDocumentContentDto> Collection<UploadResult.Message> importData(
            UploadDocumentEventDto uploadDocumentEventDto,
            Collection<UploadConfigurationDto<T>> uploadConfigurations,
            byte[] content) {
        return doImport(uploadDocumentEventDto, uploadConfigurations, content);
    }

    @Transactional
    public <T extends UploadDocumentContentDto> Collection<UploadResult.Message> reimportData(
            UploadDocumentEventDto uploadDocumentEventDto) {
        Collection<? extends UploadDocumentContentDto> uploadData =
                uploadDocumentEventService.getFileContent(uploadDocumentEventDto.getId());
        return doReimport(uploadDocumentEventDto, uploadData);
    }

    private <T extends UploadDocumentContentDto> Collection<UploadResult.Message> doImport(
            UploadDocumentEventDto uploadDocumentEventDto,
            Collection<UploadConfigurationDto<T>> uploadConfigurations,
            byte[] content) {
        UploadResult<Collection<T>> parsingResult =
                parser.process(uploadDocumentEventDto, uploadConfigurations, content);

        Collection<UploadResult.Message> messages = new ArrayList<>(parsingResult.getMessages());

        Collection<UploadResult<UUID>> importResults = Collections.emptyList();

        if (parsingResult.hasErrors()) {
            uploadDocumentEventDto.setStatus(UploadDocumentEventStatus.PARSING_ERROR);
        } else {
            importResults = importer.process(parsingResult.getObject(), uploadDocumentEventDto.getDataType());
            importResults.forEach(r -> messages.addAll(r.getMessages()));
        }

        if (hasErrors(importResults)) {
            uploadDocumentEventDto.setStatus(UploadDocumentEventStatus.PROCESSING_ERROR);
        } else {
            uploadDocumentEventDto.setStatus(UploadDocumentEventStatus.SUCCESS);
        }

        uploadDocumentEventDto.setProcessedTimestamp(LocalDateTime.now());
        uploadDocumentEventDto.setDescription(buildDescription(parsingResult, importResults));

        UploadDocumentEvent savedUploadDocumentEvent =
                uploadDocumentEvents.add(mapper.mapToEntity(uploadDocumentEventDto));

        addProcessingStatus(parsingResult, savedUploadDocumentEvent, importResults);

        saveUploadedFile(uploadDocumentEventDto, content);

        return messages;
    }

    private <T extends UploadDocumentContentDto> Collection<UploadResult.Message> doReimport(
            UploadDocumentEventDto uploadDocumentEventDto,
            Collection<? extends UploadDocumentContentDto> data) {
        Collection<UploadResult<UUID>> importResults = importer.process(data, uploadDocumentEventDto.getDataType());
        Collection<UploadResult.Message> messages = new ArrayList<>();
        importResults.forEach(r -> messages.addAll(r.getMessages()));

        if (hasErrors(importResults)) {
            uploadDocumentEventDto.setStatus(UploadDocumentEventStatus.PROCESSING_ERROR);
        } else {
            uploadDocumentEventDto.setStatus(UploadDocumentEventStatus.SUCCESS);
        }

        uploadDocumentEventDto.setProcessedTimestamp(LocalDateTime.now());
        uploadDocumentEventDto.setDescription(buildDescription(importResults));

        UploadDocumentEvent savedUploadDocumentEvent =
                uploadDocumentEvents.add(mapper.mapToEntity(uploadDocumentEventDto));

        addProcessingStatus(data, savedUploadDocumentEvent, importResults);

        return messages;
    }

    private <T> boolean hasErrors(Collection<UploadResult<T>> uploadResults) {
        return Objects.requireNonNullElse(uploadResults, Collections.<UploadResult<T>>emptyList())
                .stream()
                .anyMatch(UploadResult::hasErrors);
    }

    private void saveUploadedFile(UploadDocumentEventDto uploadDocumentEventDto, byte[] content) {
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

    private String buildDescription(Collection<UploadResult<UUID>> importResult) {
        return buildDescription(null, importResult);
    }

    private String buildDescription(UploadResult<?> parsingResult, Collection<UploadResult<UUID>> importResult) {
        StringJoiner descriptionBuilder = new StringJoiner(System.lineSeparator());

        if (parsingResult != null) {
            descriptionBuilder.add(parsingResult.getMessagesText());
        }
        importResult.forEach(r -> descriptionBuilder.add(r.getMessagesText()));

        return descriptionBuilder.toString();
    }

    private <T extends UploadDocumentContentDto> void addProcessingStatus(UploadResult<Collection<T>> parsingResult,
                                                                  UploadDocumentEvent uploadDocumentEvent,
                                                                  Collection<UploadResult<UUID>> importResults) {
        addProcessingStatus(Objects.requireNonNullElse(parsingResult.getObject(), Collections.emptyList()),
                parsingResult.hasErrors(),
                parsingResult.getMessagesText(),
                uploadDocumentEvent,
                importResults);
    }

    private <T extends UploadDocumentContentDto> void addProcessingStatus(Collection<T> uploadData,
                                                                  UploadDocumentEvent uploadDocumentEvent,
                                                                  Collection<UploadResult<UUID>> importResults) {
        addProcessingStatus(uploadData, true, "", uploadDocumentEvent, importResults);
    }

    private <T extends UploadDocumentContentDto> void addProcessingStatus(Collection<T> uploadData,
                                                              boolean parsingFailed,
                                                              String parsingMessage,
                                                              UploadDocumentEvent uploadDocumentEvent,
                                                              Collection<UploadResult<UUID>> importResults) {
        uploadData.stream()
                .map(uploadDocumentContentMapper::mapToEntity)
                .peek(f -> {
                    f.setUploadDocumentEvent(uploadDocumentEvent);

                    ProcessingStatus.Status status;
                    String description = parsingMessage;

                    if (parsingFailed) {
                        status = ProcessingStatus.Status.FAILED;
                    } else {
                        Optional<UploadResult<UUID>> dtoImportResult = importResults.stream()
                                .filter(r -> Objects.equals(r.getObject(), f.getId()))
                                .findFirst()
                                .or(() -> importResults.stream().findFirst());
                        if (dtoImportResult.isEmpty()) {
                            status = ProcessingStatus.Status.FAILED;
                        } else {
                            status = dtoImportResult.get().getStatus() == UploadDocumentEventStatus.PROCESSING_ERROR
                                    ? ProcessingStatus.Status.FAILED
                                    : ProcessingStatus.Status.PROCESSED;
                            if (StringUtils.hasText(description)) {
                                description += System.lineSeparator();
                            }
                            description += dtoImportResult.get().getMessagesText();
                        }
                    }

                    ProcessingStatus processingStatus = new ProcessingStatus(
                            status,
                            uploadDocumentEvent.getProcessedTimestamp(),
                            description);
                    f.setProcessingStatus(processingStatus);
                })
                .forEach(uploadDocumentContents::add);
    }
}
