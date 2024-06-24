package com.icicall.lukoil.superproject.upload.files.importer;

import com.icicall.lukoil.superproject.application.uploads.UploadDocumentContentMapper;
import com.icicall.lukoil.superproject.application.uploads.UploadDocumentContents;
import com.icicall.lukoil.superproject.application.uploads.UploadDocumentEventMapper;
import com.icicall.lukoil.superproject.application.uploads.UploadDocumentEventService;
import com.icicall.lukoil.superproject.application.uploads.UploadDocuments;
import com.icicall.lukoil.superproject.common.uploads.UploadDocumentEventDto;
import com.icicall.lukoil.superproject.common.uploads.UploadDocumentEventStatus;
import com.icicall.lukoil.superproject.common.uploads.UploadResult;
import com.icicall.lukoil.superproject.common.uploads.filescontent.UploadDocumentContentDto;
import com.icicall.lukoil.superproject.domain.main.uploads.ProcessingStatus;
import com.icicall.lukoil.superproject.domain.main.uploads.UploadDocumentEvent;
import com.icicall.lukoil.superproject.parser.FileType;
import com.icicall.lukoil.superproject.parser.UploadConfigurationDto;
import com.icicall.lukoil.superproject.upload.files.importer.config.UploadDocumentImportProcessingConfig;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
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

import static org.springframework.util.StringUtils.getFilenameExtension;

@Slf4j
@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UploadDocumentImporter {
    UploadConfigurationService uploadConfigurationService;
    UploadDocumentEventService uploadDocumentEventService;
    UploadDocumentContents uploadDocumentContents;
    UploadDocuments uploadDocuments;
    UploadDocumentEventMapper mapper;
    UploadDocumentContentMapper uploadDocumentContentMapper;
    UploadDocumentParseProcessor parser;
    UploadDocumentImportProcessor importer;

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public <T extends UploadDocumentContentDto> Collection<UploadResult.Message> importData(
            UploadDocumentEventDto uploadDocumentEventDto,
            byte[] content,
            UploadDocumentImportProcessingConfig importProcessingConfig) {

        List<UploadConfigurationDto<T>> uploadConfigurations =
                uploadConfigurationService.find(uploadDocumentEventDto.getDataType());

        return doImport(uploadDocumentEventDto, uploadConfigurations, content, importProcessingConfig);
    }

    @Transactional
    public <T extends UploadDocumentContentDto> Collection<UploadResult.Message> importData(
            UploadDocumentEventDto uploadDocumentEventDto,
            Collection<UploadConfigurationDto<T>> uploadConfigurations,
            byte[] content,
            UploadDocumentImportProcessingConfig importProcessingConfig) {
        return doImport(uploadDocumentEventDto, uploadConfigurations, content, importProcessingConfig);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public <T extends UploadDocumentContentDto> Collection<UploadResult.Message> reimportData(
            UploadDocumentEventDto uploadDocumentEventDto,
            UploadDocumentImportProcessingConfig importProcessingConfig) {

        log.debug("Try to reimport upload document {}, event {}",
                uploadDocumentEventDto.getFileName(),
                uploadDocumentEventDto.getId());

        Collection<? extends UploadDocumentContentDto> uploadData;

        boolean fptFile = Optional.ofNullable(getFilenameExtension(uploadDocumentEventDto.getFileName()))
                .flatMap(FileType::get)
                .filter(f -> f == FileType.FPT)
                .isPresent();

        if (fptFile) {
            byte[] content = uploadDocuments.getDocumentByHeader(uploadDocumentEventDto.getUploadDocumentHeaderId())
                    .getContent();
            UploadResult<Collection<T>> parsingResult = parser.process(uploadDocumentEventDto, List.of(), content);
            if (parsingResult.hasErrors()) {
                return List.of();
            } else {
                uploadData = parsingResult.getObject();
            }
        } else {
            uploadData = uploadDocumentEventService.getFileContentToProcess(uploadDocumentEventDto.getId());
        }

        return doReimport(uploadDocumentEventDto, uploadData, importProcessingConfig);
    }

    private <T extends UploadDocumentContentDto> Collection<UploadResult.Message> doImport(
            UploadDocumentEventDto uploadDocumentEventDto,
            Collection<UploadConfigurationDto<T>> uploadConfigurations,
            byte[] content,
            UploadDocumentImportProcessingConfig importProcessingConfig) {
        UploadResult<Collection<T>> parsingResult =
                parser.process(uploadDocumentEventDto, uploadConfigurations, content);

        Collection<UploadResult.Message> messages = new ArrayList<>(parsingResult.getMessages());

        Collection<UploadResult<UUID>> importResults = Collections.emptyList();

        if (parsingResult.hasErrors()) {
            uploadDocumentEventDto.setStatus(UploadDocumentEventStatus.PARSING_ERROR);
        } else {
            importResults = importer.process(parsingResult.getObject(),
                    uploadDocumentEventDto.getDataType(),
                    uploadDocumentEventDto.getFileName(),
                    importProcessingConfig);
            importResults.forEach(r -> messages.addAll(r.getMessages()));

            uploadDocumentEventDto.setStatus(resolveProcessingStatus(importResults));
            uploadDocumentEventDto.setProcessedTimestamp(LocalDateTime.now());
        }

        uploadDocumentEventDto.setDescription(buildDescription(parsingResult, importResults));

        UploadDocumentEvent savedUploadDocumentEvent =
                uploadDocumentEventService.save(mapper.mapToEntity(uploadDocumentEventDto));

        addProcessingStatus(parsingResult, savedUploadDocumentEvent, importResults);

        uploadDocumentEventService.saveUploadedFile(uploadDocumentEventDto, content);

        return messages;
    }

    private <T extends UploadDocumentContentDto> Collection<UploadResult.Message> doReimport(
            UploadDocumentEventDto uploadDocumentEventDto,
            Collection<? extends UploadDocumentContentDto> data,
            UploadDocumentImportProcessingConfig importProcessingConfig) {
        Collection<UploadResult<UUID>> importResults = importer.process(data,
                uploadDocumentEventDto.getDataType(),
                uploadDocumentEventDto.getFileName(),
                importProcessingConfig);
        Collection<UploadResult.Message> messages = new ArrayList<>();
        importResults.forEach(r -> messages.addAll(r.getMessages()));

        uploadDocumentEventDto.setStatus(resolveProcessingStatus(importResults));

        uploadDocumentEventDto.setProcessedTimestamp(LocalDateTime.now());
        uploadDocumentEventDto.setDescription(buildDescription(importResults));

        UploadDocumentEvent savedUploadDocumentEvent =
                uploadDocumentEventService.save(mapper.mapToEntity(uploadDocumentEventDto));

        addProcessingStatus(data, savedUploadDocumentEvent, importResults);

        return messages;
    }

    private UploadDocumentEventStatus resolveProcessingStatus(Collection<UploadResult<UUID>> importResults) {
        if (isSysErrors(importResults)) {
            return UploadDocumentEventStatus.SYS_ERROR;
        } else if (hasErrors(importResults)) {
            return UploadDocumentEventStatus.PROCESSING_ERROR;
        } else {
            return UploadDocumentEventStatus.SUCCESS;
        }
    }

    private <T> boolean isSysErrors(Collection<UploadResult<T>> uploadResults) {
        return Objects.requireNonNullElse(uploadResults, Collections.<UploadResult<T>>emptyList())
                .stream()
                .allMatch(s -> s.getStatus() == UploadDocumentEventStatus.SYS_ERROR);
    }

    private <T> boolean hasErrors(Collection<UploadResult<T>> uploadResults) {
        return Objects.requireNonNullElse(uploadResults, Collections.<UploadResult<T>>emptyList())
                .stream()
                .anyMatch(UploadResult::hasErrors);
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
        addProcessingStatus(uploadData, false, "", uploadDocumentEvent, importResults);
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
                        status = ProcessingStatus.Status.UPLOAD_FAILED;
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
