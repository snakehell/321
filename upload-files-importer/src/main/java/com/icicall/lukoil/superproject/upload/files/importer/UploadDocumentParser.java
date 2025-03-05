package com.icicall.lukoil.superproject.upload.files.importer;

import com.icicall.lukoil.superproject.application.uploads.UploadDocumentEventService;
import com.icicall.lukoil.superproject.application.uploads.UploadDocuments;
import com.icicall.lukoil.superproject.common.uploads.UploadDocumentEventDto;
import com.icicall.lukoil.superproject.common.uploads.UploadResult;
import com.icicall.lukoil.superproject.common.uploads.UploadStatus;
import com.icicall.lukoil.superproject.common.uploads.filescontent.UploadDocumentContentDto;
import com.icicall.lukoil.superproject.common.uploads.stages.UploadDocumentStageDto;
import com.icicall.lukoil.superproject.parser.UploadConfigurationDto;
import com.icicall.lukoil.superproject.upload.files.importer.config.UploadDocumentImportProcessingConfig;
import com.icicall.lukoil.superproject.upload.files.importer.utils.ProcessingStatusUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
    UploadDocumentParseProcessor parseProcessor;

    public <T extends UploadDocumentContentDto> UploadResult<Collection<T>> parseData(
            UploadDocumentEventDto uploadDocumentEventDto,
            byte[] content,
            boolean saveFile,
            UploadDocumentImportProcessingConfig importProcessingConfig) {

        List<UploadConfigurationDto<T>> uploadConfigurations =
                uploadConfigurationService.find(uploadDocumentEventDto.getDataType());

        return doParse(uploadDocumentEventDto, uploadConfigurations, content, saveFile, importProcessingConfig);
    }

    //TODO: refactor
    public <T extends UploadDocumentContentDto> UploadResult<Collection<T>> parseData(
            UploadDocumentEventDto uploadDocumentEventDto,
            Collection<UploadConfigurationDto<T>> uploadConfigurations,
            byte[] content,
            boolean saveFile,
            UploadDocumentImportProcessingConfig importProcessingConfig) {
        return doParse(uploadDocumentEventDto, uploadConfigurations, content, saveFile, importProcessingConfig);
    }

    public <T extends UploadDocumentContentDto> UploadResult<Collection<T>> reparseData(
            UploadDocumentEventDto uploadDocumentEventDto,
            UploadDocumentImportProcessingConfig importProcessingConfig) {

        List<UploadConfigurationDto<T>> uploadConfigurations =
                uploadConfigurationService.find(uploadDocumentEventDto.getDataType());

        byte[] content = uploadDocuments.getDocumentByHeader(uploadDocumentEventDto.getUploadDocumentHeaderId())
                .getContent();

        return doParse(uploadDocumentEventDto, uploadConfigurations, content, false, importProcessingConfig);
    }

    private <T extends UploadDocumentContentDto> UploadResult<Collection<T>> doParse(
            UploadDocumentEventDto uploadDocumentEventDto,
            Collection<UploadConfigurationDto<T>> uploadConfigurations,
            byte[] content,
            boolean saveFile,
            UploadDocumentImportProcessingConfig importProcessingConfig) {
        UploadDocumentStageDto.UploadDocumentStageDtoBuilder<List<UploadResult.Message>> stageBuilder =
                UploadDocumentStageDto.<List<UploadResult.Message>>builder()
                        .type(PARSING)
                        .startTimestamp(LocalDateTime.now());

        UploadResult<Collection<T>> parsingResult =
                parseProcessor.process(uploadDocumentEventDto, uploadConfigurations, content, importProcessingConfig);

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

        addProcessingStatus(Objects.requireNonNullElse(parsingResult.getObject(), Collections.emptyList()),
                parsingResult.hasErrors(),
                parsingResult.getMessagesText());

        uploadDocumentEventService.save(uploadDocumentEventDto, stageBuilder.build(), parsingResult.getObject());

        if (saveFile) {
            uploadDocumentEventService.saveUploadedFile(uploadDocumentEventDto, content);
        }

        return parsingResult;
    }

    private <T extends UploadDocumentContentDto> void addProcessingStatus(Collection<T> uploadData,
                                                                          boolean parsingFailed,
                                                                          String parsingMessage) {
        UploadDocumentContentDto.Status status;

        if (parsingFailed) {
            status = UploadDocumentContentDto.Status.UPLOAD_FAILED;
        } else {
            status = UploadDocumentContentDto.Status.UPLOADED;
        }

        ProcessingStatusUtils.fillProcessingStatus(uploadData, status, parsingMessage);
    }
}
