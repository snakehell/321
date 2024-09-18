package com.icicall.lukoil.superproject.upload.files.importer;

import com.icicall.lukoil.superproject.application.uploads.UploadDocumentContentMapper;
import com.icicall.lukoil.superproject.application.uploads.UploadDocumentContents;
import com.icicall.lukoil.superproject.application.uploads.UploadDocumentEventService;
import com.icicall.lukoil.superproject.application.uploads.UploadDocuments;
import com.icicall.lukoil.superproject.common.uploads.UploadDocumentEventDto;
import com.icicall.lukoil.superproject.common.uploads.UploadResult;
import com.icicall.lukoil.superproject.common.uploads.UploadStatus;
import com.icicall.lukoil.superproject.common.uploads.filescontent.UploadDocumentContentDto;
import com.icicall.lukoil.superproject.common.uploads.stages.UploadDocumentStageDto;
import com.icicall.lukoil.superproject.domain.main.uploads.ProcessingStatus;
import com.icicall.lukoil.superproject.domain.main.uploads.UploadDocumentEvent;
import com.icicall.lukoil.superproject.parser.UploadConfigurationDto;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

import static com.icicall.lukoil.superproject.common.uploads.stages.UploadDocumentStageType.PARSING;

@Service
@Transactional
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UploadDocumentParser {
    ParserUploadConfigurationService uploadConfigurationService;
    UploadDocumentEventService uploadDocumentEventService;
    UploadDocuments uploadDocuments;
    UploadDocumentContents uploadDocumentContents;
    UploadDocumentContentMapper uploadDocumentContentMapper;
    UploadDocumentParseProcessor parseProcessor;

    public <T extends UploadDocumentContentDto> UploadResult<Collection<T>> parseData(
            UploadDocumentEventDto uploadDocumentEventDto,
            byte[] content) {

        List<UploadConfigurationDto<T>> uploadConfigurations =
                uploadConfigurationService.find(uploadDocumentEventDto.getDataType());

        return doParse(uploadDocumentEventDto, uploadConfigurations, content);
    }

    public <T extends UploadDocumentContentDto> UploadResult<Collection<T>> parseData(
            UploadDocumentEventDto uploadDocumentEventDto,
            Collection<UploadConfigurationDto<T>> uploadConfigurations,
            byte[] content) {
        return doParse(uploadDocumentEventDto, uploadConfigurations, content);
    }

    public <T extends UploadDocumentContentDto> UploadResult<Collection<T>> reparseData(
            UploadDocumentEventDto uploadDocumentEventDto) {

        List<UploadConfigurationDto<T>> uploadConfigurations =
                uploadConfigurationService.find(uploadDocumentEventDto.getDataType());

        byte[] content = uploadDocuments.getDocumentByHeader(uploadDocumentEventDto.getUploadDocumentHeaderId())
                .getContent();

        return doParse(uploadDocumentEventDto, uploadConfigurations, content);
    }

    private <T extends UploadDocumentContentDto> UploadResult<Collection<T>> doParse(
            UploadDocumentEventDto uploadDocumentEventDto,
            Collection<UploadConfigurationDto<T>> uploadConfigurations,
            byte[] content) {
        UploadDocumentStageDto.UploadDocumentStageDtoBuilder<Object> stageBuilder = UploadDocumentStageDto.builder()
                .type(PARSING)
                .startTimestamp(LocalDateTime.now());

        UploadResult<Collection<T>> parsingResult =
                parseProcessor.process(uploadDocumentEventDto, uploadConfigurations, content);

        stageBuilder.endTimestamp(LocalDateTime.now());

        uploadDocumentEventDto.setUploadConfiguration(parsingResult.getUploadConfiguration());

        if (parsingResult.hasErrors()) {
            uploadDocumentEventDto.setStatus(UploadStatus.PARSING_ERROR);
        } else {
            uploadDocumentEventDto.setStatus(UploadStatus.PARSED);
        }

        String description = parsingResult.getMessagesText();
        uploadDocumentEventDto.setDescription(description);
        stageBuilder.description(description)
                .status(uploadDocumentEventDto.getStatus())
                .details(parsingResult.getMessages());

        UploadDocumentEvent savedUploadDocumentEvent =
                uploadDocumentEventService.save(uploadDocumentEventDto, stageBuilder.build());

        addProcessingStatus(Objects.requireNonNullElse(parsingResult.getObject(), Collections.emptyList()),
                parsingResult.hasErrors(),
                parsingResult.getMessagesText(),
                savedUploadDocumentEvent,
                Instant.now());

        uploadDocumentEventService.saveUploadedFile(uploadDocumentEventDto, content);

        return parsingResult;
    }

    private <T extends UploadDocumentContentDto> void addProcessingStatus(Collection<T> uploadData,
                                                                          boolean parsingFailed,
                                                                          String parsingMessage,
                                                                          UploadDocumentEvent uploadDocumentEvent,
                                                                          Instant processedTimestamp) {
        ProcessingStatus.Status status;

        if (parsingFailed) {
            status = ProcessingStatus.Status.UPLOAD_FAILED;
        } else {
            status = ProcessingStatus.Status.UPLOADED;
        }
        ProcessingStatus processingStatus = new ProcessingStatus(
                status,
                processedTimestamp,
                parsingMessage);

        uploadData.stream()
                .map(uploadDocumentContentMapper::mapToEntity)
                .forEach(f -> {
                    f.setUploadDocumentEvent(uploadDocumentEvent);
                    f.setProcessingStatus(processingStatus);
                    uploadDocumentContents.add(f);
                });
    }
}
