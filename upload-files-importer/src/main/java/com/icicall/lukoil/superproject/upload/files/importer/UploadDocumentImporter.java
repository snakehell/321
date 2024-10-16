package com.icicall.lukoil.superproject.upload.files.importer;

import com.icicall.lukoil.superproject.application.uploads.UploadDocumentEventService;
import com.icicall.lukoil.superproject.application.uploads.UploadDocumentStageService;
import com.icicall.lukoil.superproject.application.uploads.UploadDocuments;
import com.icicall.lukoil.superproject.common.uploads.UploadDocumentEventDto;
import com.icicall.lukoil.superproject.common.uploads.UploadResult;
import com.icicall.lukoil.superproject.common.uploads.UploadStatus;
import com.icicall.lukoil.superproject.common.uploads.filescontent.UploadDocumentContentDto;
import com.icicall.lukoil.superproject.common.uploads.shippingdocuments.ProcessingResult;
import com.icicall.lukoil.superproject.common.uploads.stages.UploadDocumentStageDto;
import com.icicall.lukoil.superproject.parser.FileType;
import com.icicall.lukoil.superproject.parser.UploadConfigurationDto;
import com.icicall.lukoil.superproject.upload.files.importer.config.UploadDocumentImportProcessingConfig;
import com.icicall.lukoil.superproject.upload.files.importer.utils.ProcessingStatusUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.StringJoiner;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.common.uploads.stages.UploadDocumentStageType.PARSING;
import static com.icicall.lukoil.superproject.common.uploads.stages.UploadDocumentStageType.PROCESSING;
import static com.icicall.lukoil.superproject.common.uploads.stages.UploadDocumentStageType.SAVING;
import static org.springframework.util.StringUtils.getFilenameExtension;

@Slf4j
@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UploadDocumentImporter {
    ParserUploadConfigurationService uploadConfigurationService;
    UploadDocumentEventService uploadDocumentEventService;
    UploadDocumentStageService uploadDocumentStageService;
    UploadDocuments uploadDocuments;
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
            uploadDocumentEventDto.setUploadConfiguration(parsingResult.getUploadConfiguration());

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
        final Collection<UploadDocumentStageDto<?>> stages = new ArrayList<>();
        UploadDocumentStageDto.UploadDocumentStageDtoBuilder savingStageBuilder = null;

        UploadDocumentStageDto.UploadDocumentStageDtoBuilder<List<UploadResult.Message>> parsingStageBuilder =
                UploadDocumentStageDto.<List<UploadResult.Message>>builder()
                        .type(PARSING)
                        .startTimestamp(LocalDateTime.now());

        UploadResult<Collection<T>> parsingResult =
                parser.process(uploadDocumentEventDto, uploadConfigurations, content);

        fillStage(parsingStageBuilder, LocalDateTime.now(), parsingResult);

        stages.add(parsingStageBuilder.build());

        final Collection<UploadResult.Message> messages = new ArrayList<>(parsingResult.getMessages());

        uploadDocumentEventDto.setUploadConfiguration(parsingResult.getUploadConfiguration());

        Collection<T> uploadData = parsingResult.getObject();

        if (parsingResult.hasErrors()) {
            uploadDocumentEventDto.setStatus(UploadStatus.PARSING_ERROR);
            uploadDocumentEventDto.setDescription(parsingResult.getMessagesText());

            ProcessingStatusUtils.fillProcessingStatus(parsingResult.getObject(),
                    UploadDocumentContentDto.Status.UPLOAD_FAILED,
                    parsingResult.getMessagesText());
        } else {
            final UploadDocumentStageDto.UploadDocumentStageDtoBuilder<List<ProcessingResult>> procStageBuilder =
                    UploadDocumentStageDto.<List<ProcessingResult>>builder()
                            .type(PROCESSING)
                            .startTimestamp(LocalDateTime.now());

            Collection<UploadResult<?>> importResults = importer.process(uploadData,
                    uploadDocumentEventDto.getDataType(),
                    uploadDocumentEventDto.getFileName(),
                    uploadDocumentEventDto.getUploadTimestamp(),
                    importProcessingConfig);

            uploadDocumentEventDto.setStatus(resolveProcessingStatus(importResults));
            uploadDocumentEventDto.setDescription(buildDescription(parsingResult, importResults));
            uploadDocumentEventDto.setProcessedTimestamp(LocalDateTime.now());

            messages.addAll(buildMessages(importResults));

            fillStage(procStageBuilder, uploadDocumentEventDto.getProcessedTimestamp(), importResults);

            stages.add(procStageBuilder.build());

            savingStageBuilder = UploadDocumentStageDto.builder()
                    .type(SAVING)
                    .startTimestamp(LocalDateTime.now());
        }

        uploadDocumentEventService.save(uploadDocumentEventDto, stages, uploadData);
        uploadDocumentEventService.saveUploadedFile(uploadDocumentEventDto, content);

        if (savingStageBuilder != null) {
            savingStageBuilder.endTimestamp(LocalDateTime.now())
                    .status(uploadDocumentEventDto.getStatus());
            uploadDocumentStageService.ensure(savingStageBuilder.build(), uploadDocumentEventDto.getId());
        }

        return messages;
    }

    private <T extends UploadDocumentContentDto> Collection<UploadResult.Message> doReimport(
            UploadDocumentEventDto uploadDocumentEventDto,
            Collection<T> data,
            UploadDocumentImportProcessingConfig importProcessingConfig) {
        UploadDocumentStageDto.UploadDocumentStageDtoBuilder savingStageBuilder = null;

        final UploadDocumentStageDto.UploadDocumentStageDtoBuilder<List<ProcessingResult>> procStageBuilder =
                UploadDocumentStageDto.<List<ProcessingResult>>builder()
                        .type(PROCESSING)
                        .startTimestamp(LocalDateTime.now());

        Collection<UploadResult<?>> importResults = importer.process(data,
                uploadDocumentEventDto.getDataType(),
                uploadDocumentEventDto.getFileName(),
                uploadDocumentEventDto.getUploadTimestamp(),
                importProcessingConfig);

        uploadDocumentEventDto.setStatus(resolveProcessingStatus(importResults));
        uploadDocumentEventDto.setProcessedTimestamp(LocalDateTime.now());
        uploadDocumentEventDto.setDescription(buildDescription(importResults));

        fillStage(procStageBuilder, uploadDocumentEventDto.getProcessedTimestamp(), importResults);

        if (uploadDocumentEventDto.getStatus() == UploadStatus.SUCCESS) {
            savingStageBuilder = UploadDocumentStageDto.builder()
                    .type(SAVING)
                    .startTimestamp(LocalDateTime.now());
        }

        uploadDocumentEventService.save(uploadDocumentEventDto, procStageBuilder.build(), data);

        if (savingStageBuilder != null) {
            savingStageBuilder.endTimestamp(LocalDateTime.now())
                    .status(uploadDocumentEventDto.getStatus());
            uploadDocumentStageService.ensure(savingStageBuilder.build(), uploadDocumentEventDto.getId());
        }

        return buildMessages(importResults);
    }

    private UploadStatus resolveProcessingStatus(Collection<UploadResult<?>> importResults) {
        if (isSysErrors(importResults)) {
            return UploadStatus.SYS_ERROR;
        } else if (hasErrors(importResults)) {
            return UploadStatus.PROCESSING_ERROR;
        } else {
            return UploadStatus.SUCCESS;
        }
    }

    private boolean isSysErrors(Collection<UploadResult<?>> uploadResults) {
        return Objects.requireNonNullElse(uploadResults, Collections.<UploadResult<?>>emptyList())
                .stream()
                .allMatch(s -> s.getStatus() == UploadStatus.SYS_ERROR);
    }

    private boolean hasErrors(Collection<UploadResult<?>> uploadResults) {
        return Objects.requireNonNullElse(uploadResults, Collections.<UploadResult<?>>emptyList())
                .stream()
                .anyMatch(UploadResult::hasErrors);
    }

    private String buildDescription(Collection<UploadResult<?>> importResult) {
        return buildDescription(null, importResult);
    }

    private <T extends UploadDocumentContentDto> String buildDescription(UploadResult<?> parsingResult,
                                                                         Collection<UploadResult<?>> importResult) {
        StringJoiner descriptionBuilder = new StringJoiner(System.lineSeparator());

        if (parsingResult != null) {
            descriptionBuilder.add(parsingResult.getMessagesText());
        }
        importResult.forEach(r -> descriptionBuilder.add(r.getMessagesText()));

        return descriptionBuilder.toString();
    }

    private List<UploadResult.Message> buildMessages(Collection<UploadResult<?>> importResults) {
        return importResults.stream()
                .flatMap(r -> r.getMessages().stream())
                .collect(Collectors.toList());
    }

    private <T extends UploadDocumentContentDto> void fillStage(
            UploadDocumentStageDto.UploadDocumentStageDtoBuilder<List<UploadResult.Message>> stage,
            LocalDateTime endTimestamp,
            UploadResult<Collection<T>> parsingResult) {
        stage.endTimestamp(endTimestamp)
                .status(parsingResult.getStatus())
                .description(parsingResult.getMessagesText())
                .details(parsingResult.getMessages());
    }

    private void fillStage(UploadDocumentStageDto.UploadDocumentStageDtoBuilder<List<ProcessingResult>> stage,
                           LocalDateTime endTimestamp,
                           Collection<UploadResult<?>> importResults) {
        UploadStatus status;
        if (isSysErrors(importResults)) {
            status = UploadStatus.SYS_ERROR;
        } else if (hasErrors(importResults)) {
            status = UploadStatus.PROCESSING_ERROR;
        } else {
            status = UploadStatus.PROCESSED;
        }

        stage.endTimestamp(endTimestamp)
                .status(status)
                .description(buildDescription(importResults))
                .details(buildProcessingResult(importResults));
    }

    private List<ProcessingResult> buildProcessingResult(Collection<UploadResult<?>> importResults) {
        return importResults.stream()
                .map(r -> ProcessingResult.of(r.getSource(), r.getMessages()))
                .collect(Collectors.toList());
    }
}
