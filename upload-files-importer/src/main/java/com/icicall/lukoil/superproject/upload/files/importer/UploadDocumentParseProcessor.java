package com.icicall.lukoil.superproject.upload.files.importer;

import com.icicall.lukoil.superproject.application.shippingdocuments.DocumentsExtractor;
import com.icicall.lukoil.superproject.application.shippingdocuments.ShippingDocumentService;
import com.icicall.lukoil.superproject.common.mailings.routetelegramsummary.MessageType;
import com.icicall.lukoil.superproject.common.uploads.DataType;
import com.icicall.lukoil.superproject.common.uploads.UploadDocumentEventDto;
import com.icicall.lukoil.superproject.common.uploads.UploadResult;
import com.icicall.lukoil.superproject.common.uploads.UploadStatus;
import com.icicall.lukoil.superproject.common.uploads.filescontent.UploadDocumentContentDto;
import com.icicall.lukoil.superproject.common.uploads.filescontent.tn.PaymentAssignmentDocumentDto;
import com.icicall.lukoil.superproject.common.uploads.filescontent.tn.RouteTelegramDocumentDto;
import com.icicall.lukoil.superproject.common.web.shippingdocuments.ShippingDocumentSearchCriteria;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.PaymentDocument;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.RouteTelegramDocument;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.ShippingDocument;
import com.icicall.lukoil.superproject.parser.FileType;
import com.icicall.lukoil.superproject.parser.Parser;
import com.icicall.lukoil.superproject.parser.Result;
import com.icicall.lukoil.superproject.parser.UploadConfigurationDto;
import com.icicall.lukoil.superproject.upload.files.importer.config.UploadDocumentImportProcessingConfig;
import com.icicall.lukoil.superproject.upload.files.importer.events.RouteTelegramSummaryImportCompleteEvent;
import com.icicall.lukoil.superproject.upload.files.importer.events.ShippingDocumentImportCompleteEvent;
import com.icicall.lukoil.superproject.upload.files.importer.events.UploadDocumentImportCompleteEventUtils;
import com.icicall.lukoil.superproject.upload.files.importer.events.UploadEntity;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.ResourceBundle;

import static com.icicall.lukoil.superproject.common.uploads.DataType.TN_DP_PAY;
import static com.icicall.lukoil.superproject.common.uploads.DataType.TN_MPDOC;
import static com.icicall.lukoil.superproject.common.uploads.DataType.TN_PAYMENT_DOCUMENT;
import static com.icicall.lukoil.superproject.common.uploads.DataType.TN_ROUTE_TELEGRAM_RECEIPTS;
import static com.icicall.lukoil.superproject.common.uploads.DataType.TN_ROUTE_TELEGRAM_RECONCILIATION;
import static org.springframework.util.StringUtils.getFilename;
import static org.springframework.util.StringUtils.getFilenameExtension;
import static org.springframework.util.StringUtils.stripFilenameExtension;

@Slf4j
@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UploadDocumentParseProcessor {
    ResourceBundle filesImporterMessagesBundle;
    ParsersFactory parsersFactory;
    ShippingDocumentService shippingDocumentService;
    ParserUploadConfigurationService uploadConfigurationService;
    ApplicationEventPublisher eventPublisher;

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public <T extends UploadDocumentContentDto> UploadResult<Collection<T>> process(
            @NonNull UploadDocumentEventDto uploadDocumentEventDto,
            @NonNull Collection<UploadConfigurationDto<T>> uploadConfigurations,
            byte[] content,
            @NonNull UploadDocumentImportProcessingConfig importProcessingConfig) {

        //TODO: refactor!!!
        boolean fptFile = Optional.ofNullable(getFilenameExtension(uploadDocumentEventDto.getFileName()))
                .flatMap(FileType::get)
                .filter(f -> f == FileType.FPT)
                .isPresent();

        if (fptFile) {
            uploadConfigurations = buildFptUploadConfigurations(uploadDocumentEventDto.getDataType(),
                    uploadDocumentEventDto.getFileName(),
                    importProcessingConfig.isDeletedEntity());
            if (uploadConfigurations.isEmpty()) {
                String message = filesImporterMessagesBundle.getString("unknownObject")
                        + " " + stripFilenameExtension(getFilename(uploadDocumentEventDto.getFileName()))
                        + ".dbf";
                return UploadResult.<Collection<T>>builder()
                        .addError(UploadResult.Category.MISSING_ENTITY, message, false)
                        .withStatus(UploadStatus.PARSING_ERROR)
                        .build();
            }
        }

        UploadResult<Collection<T>> result = process(uploadConfigurations,
                uploadDocumentEventDto.getFileName(),
                content);

        Objects.requireNonNullElse(result.getObject(), Collections.<T>emptyList())
                .forEach(r -> {
                    r.setFileName(uploadDocumentEventDto.getFileName());
                    r.setUploadDocumentHeaderId(uploadDocumentEventDto.getUploadDocumentHeaderId());
                });

        pushEvent(uploadDocumentEventDto, importProcessingConfig, result.getStatus(), result.getMessages());
        return result;
    }

    public <T extends UploadDocumentContentDto> UploadResult<Collection<T>> process(
            @NonNull Collection<UploadConfigurationDto<T>> uploadConfigurations,
            @NonNull String fileName,
            byte[] content) {
        UploadResult.Builder<Collection<T>> parsingResultBuilder = UploadResult.builder();

        Optional<FileType> foundFileType =
                Optional.ofNullable(getFilenameExtension(fileName))
                        .flatMap(FileType::get);

        if (foundFileType.isEmpty()) {
            parsingResultBuilder.addError(UploadResult.Category.MISSING_PARSER,
                            filesImporterMessagesBundle.getString("fileFormatUnknown"))
                    .withStatus(UploadStatus.PARSING_ERROR);
        }

        Optional<Parser> foundParser = foundFileType.flatMap(parsersFactory::findParser);

        if (foundParser.isEmpty()) {
            parsingResultBuilder.addError(UploadResult.Category.MISSING_PARSER,
                            filesImporterMessagesBundle.getString("fileParserUnknown"))
                    .withStatus(UploadStatus.PARSING_ERROR);
        }

        if (parsingResultBuilder.hasErrors()) {
            return parsingResultBuilder.build();
        }

        Result<T> parsingResult = foundParser.get()
                .parse(content, uploadConfigurations);

        parsingResultBuilder.addUploadConfiguration(
                buildUploadConfigurationDto(parsingResult.getUploadConfiguration()));
        parsingResult.getMessages()
                .forEach(m -> addParsingMessage(m, parsingResultBuilder));

        if (parsingResult.hasErrors()) {
            parsingResultBuilder.addError(UploadResult.Category.EXCEPTION_WHILE_PARSING,
                            filesImporterMessagesBundle.getString("errorDueFileParsing"))
                    .withStatus(UploadStatus.PARSING_ERROR);
        } else {
            parsingResultBuilder.addInfo(filesImporterMessagesBundle.getString("successfullyParsed"))
                    .withStatus(UploadStatus.PARSED);
        }

        return parsingResultBuilder.withObject(parsingResult.getResult())
                .build();
    }

    private <T extends UploadDocumentContentDto> void addParsingMessage(
            Result.Message message, UploadResult.Builder<Collection<T>> uploadResultBuilder) {
        switch (message.getType()) {
            case INFO -> uploadResultBuilder.addInfo(message.getMessage());
            case WARNING -> uploadResultBuilder.addWarning(message.getMessage());
            case ERROR -> uploadResultBuilder.addError(UploadResult.Category.EXCEPTION_WHILE_PARSING,
                    message.getMessage());
            default -> throw new IllegalArgumentException("Unknown message type: " + message.getType());
        }
    }

    private <T extends UploadDocumentContentDto> Collection<UploadConfigurationDto<T>> buildFptUploadConfigurations(
            @NonNull DataType dataType, @NonNull String fileName, boolean deletedEntity) {
        Optional<ShippingDocument> found = Arrays.stream(fileName.split("_"))
                .findFirst()
                .map(n -> ShippingDocumentSearchCriteria.builder()
                        .paymentAssignmentNumber(n)
                        .deleted(deletedEntity)
                        .build())
                .flatMap(shippingDocumentService::find);

        if (found.isPresent()) {
            ShippingDocument shippingDocument = found.get();

            if (dataType == TN_PAYMENT_DOCUMENT) {
                Collection<PaymentDocument> documents =
                        DocumentsExtractor.get(shippingDocument.getTexts(), PaymentDocument.class);
                documents.removeIf(d -> Boolean.TRUE.equals(d.getTariffChanges()));
                return uploadConfigurationService.buildFptUploadConfigurations(
                        dataType,
                        documents,
                        PaymentAssignmentDocumentDto.Fields.text,
                        PaymentAssignmentDocumentDto.Fields.documentTypeId,
                        () -> (T) new PaymentAssignmentDocumentDto(shippingDocument.getExternalCode()));
            }

            if (dataType == TN_DP_PAY) {
                Collection<PaymentDocument> documents =
                        DocumentsExtractor.get(shippingDocument.getTexts(), PaymentDocument.class);
                documents.removeIf(d -> !Boolean.TRUE.equals(d.getTariffChanges()));
                return uploadConfigurationService.buildFptUploadConfigurations(
                        dataType,
                        documents,
                        PaymentAssignmentDocumentDto.Fields.text,
                        PaymentAssignmentDocumentDto.Fields.documentTypeId,
                        () -> (T) new PaymentAssignmentDocumentDto(shippingDocument.getExternalCode()));
            }

            if (dataType == TN_MPDOC) {
                return uploadConfigurationService.buildFptUploadConfigurations(
                        dataType,
                        DocumentsExtractor.get(shippingDocument.getTexts(), RouteTelegramDocument.class),
                        RouteTelegramDocumentDto.Fields.text,
                        RouteTelegramDocumentDto.Fields.documentTypeId,
                        () -> (T) new RouteTelegramDocumentDto(shippingDocument.getExternalCode()));
            }
        }
        return Collections.emptyList();
    }

    private com.icicall.lukoil.superproject.common.uploads.UploadConfigurationDto buildUploadConfigurationDto(
            UploadConfigurationDto configuration) {
        if (configuration != null) {
            return new com.icicall.lukoil.superproject.common.uploads.UploadConfigurationDto(
                    configuration.getId(),
                    configuration.getName(),
                    configuration.getDisplayName());
        }
        return null;
    }

    //TODO: refactor
    private void pushEvent(UploadDocumentEventDto uploadDocumentEvent,
                           UploadDocumentImportProcessingConfig importProcessingConfig,
                           UploadStatus uploadStatus,
                           List<UploadResult.Message> uploadResultMessages) {
        if (uploadStatus == UploadStatus.PARSING_ERROR) {
            DataType dataType = uploadDocumentEvent.getDataType();

            if (dataType == TN_ROUTE_TELEGRAM_RECEIPTS || dataType == TN_ROUTE_TELEGRAM_RECONCILIATION) {
                List<String> messages = uploadResultMessages.stream()
                        .map(UploadResult.Message::getMessage)
                        .toList();
                RouteTelegramSummaryImportCompleteEvent importCompleteEvent =
                        UploadDocumentImportCompleteEventUtils.getRouteTelegramSummaryImportCompleteEventBuilder(
                                        dataType, uploadDocumentEvent, importProcessingConfig)
                                .results(Map.of(MessageType.PARSE_FAILED, messages))
                                .build();

                eventPublisher.publishEvent(importCompleteEvent);
            } else {
                ShippingDocumentImportCompleteEvent importCompleteEvent =
                        UploadDocumentImportCompleteEventUtils.getShippingDocumentImportCompleteEventBuilder(
                                        dataType, uploadDocumentEvent, importProcessingConfig)
                                .result(UploadEntity.builder()
                                        .uploadStatus(uploadStatus)
                                        .messages(uploadResultMessages)
                                        .build())
                                .build();

                eventPublisher.publishEvent(importCompleteEvent);
            }
        }
    }
}
