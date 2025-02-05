package com.icicall.lukoil.superproject.upload.files.importer;

import com.icicall.lukoil.superproject.application.shippingdocuments.DocumentsExtractor;
import com.icicall.lukoil.superproject.application.shippingdocuments.ShippingDocumentService;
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
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Objects;
import java.util.Optional;
import java.util.ResourceBundle;

import static com.icicall.lukoil.superproject.common.uploads.DataType.TN_DP_PAY;
import static com.icicall.lukoil.superproject.common.uploads.DataType.TN_MPDOC;
import static com.icicall.lukoil.superproject.common.uploads.DataType.TN_PAYMENT_DOCUMENT;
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

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public <T extends UploadDocumentContentDto> UploadResult<Collection<T>> process(
            UploadDocumentEventDto uploadDocumentEventDto,
            Collection<UploadConfigurationDto<T>> uploadConfigurations,
            byte[] content) {
        UploadResult.Builder<Collection<T>> parsingResultBuilder = UploadResult.builder();

        Optional<Parser> found = Optional.ofNullable(getFilenameExtension(uploadDocumentEventDto.getFileName()))
                .flatMap(FileType::get)
                .flatMap(parsersFactory::findParser);

        if (found.isPresent()) {
            Parser parser = found.get();

            //TODO: refactor!!!
            if (parser.processedFileType() == FileType.FPT) {
                uploadConfigurations = buildFptUploadConfigurations(uploadDocumentEventDto);
                if (uploadConfigurations.isEmpty()) {
                    String message = filesImporterMessagesBundle.getString("unknownObject")
                                    + " " + stripFilenameExtension(getFilename(uploadDocumentEventDto.getFileName()))
                                    + ".dbf";
                    return parsingResultBuilder.addError(UploadResult.Category.MISSING_ENTITY, message)
                            .withStatus(UploadStatus.PARSING_ERROR)
                            .build();
                }
            }

            Result<T> parsingResult = parser.parse(content, uploadConfigurations);

            parsingResultBuilder.addUploadConfiguration(
                    buildUploadConfigurationDto(parsingResult.getUploadConfiguration()));
            parsingResult.getMessages()
                    .forEach(m -> addParsingMessage(m, parsingResultBuilder));

            if (parsingResult.hasErrors()) {
                parsingResultBuilder.addError(filesImporterMessagesBundle.getString("errorDueFileParsing"))
                        .withStatus(UploadStatus.PARSING_ERROR);
            } else {
                parsingResultBuilder.addInfo(filesImporterMessagesBundle.getString("successfullyParsed"))
                        .withStatus(UploadStatus.PARSED);
            }

            Objects.requireNonNullElse(parsingResult.getResult(), Collections.<T>emptyList())
                    .forEach(r -> {
                        r.setFileName(uploadDocumentEventDto.getFileName());
                        r.setUploadDocumentHeaderId(uploadDocumentEventDto.getUploadDocumentHeaderId());
                    });
            log.info("fileFormatFound");
            return parsingResultBuilder.withObject(parsingResult.getResult()).build();
        } else {
            return parsingResultBuilder.addError(UploadResult.Category.MISSING_PARSER,
                            filesImporterMessagesBundle.getString("fileFormatUnknown"))
                    .withStatus(UploadStatus.PARSING_ERROR)
                    .build();
        }
    }

    private <T extends UploadDocumentContentDto> void addParsingMessage(
            Result.Message message, UploadResult.Builder<Collection<T>> uploadResultBuilder) {
        switch (message.getType()) {
            case INFO:      uploadResultBuilder.addInfo(message.getMessage());
                break;
            case WARNING:   uploadResultBuilder.addWarning(message.getMessage());
                break;
            case ERROR:     uploadResultBuilder.addError(message.getMessage());
                break;
            default:    throw new IllegalArgumentException("Unknown message type: " + message.getType());
        }
    }

    private <T extends UploadDocumentContentDto> Collection<UploadConfigurationDto<T>> buildFptUploadConfigurations(
            UploadDocumentEventDto uploadDocumentEventDto) {
        Optional<ShippingDocument> found = Arrays.stream(uploadDocumentEventDto.getFileName()
                        .split("_"))
                .findFirst()
                .map(n -> ShippingDocumentSearchCriteria.builder().paymentAssignmentNumber(n).build())
                .flatMap(shippingDocumentService::find);

        if (found.isPresent()) {
            ShippingDocument shippingDocument = found.get();
            DataType dataType = uploadDocumentEventDto.getDataType();

            if (dataType == TN_PAYMENT_DOCUMENT) {
                Collection<PaymentDocument> documents =
                        DocumentsExtractor.get(shippingDocument.getTexts(), PaymentDocument.class);
                documents.removeIf(d -> Boolean.TRUE.equals(d.getTariffChanges()));
                return uploadConfigurationService.buildFptUploadConfigurations(
                        uploadDocumentEventDto.getDataType(),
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
                        uploadDocumentEventDto.getDataType(),
                        documents,
                        PaymentAssignmentDocumentDto.Fields.text,
                        PaymentAssignmentDocumentDto.Fields.documentTypeId,
                        () -> (T) new PaymentAssignmentDocumentDto(shippingDocument.getExternalCode()));
            }

            if (dataType == TN_MPDOC) {
                return uploadConfigurationService.buildFptUploadConfigurations(
                        uploadDocumentEventDto.getDataType(),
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
}
