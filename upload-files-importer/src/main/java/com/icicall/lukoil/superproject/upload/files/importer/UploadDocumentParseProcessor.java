package com.icicall.lukoil.superproject.upload.files.importer;

import com.icicall.lukoil.superproject.application.transportationorders.DocumentsExtractor;
import com.icicall.lukoil.superproject.application.transportationorders.TransportationOrderService;
import com.icicall.lukoil.superproject.common.uploads.DataType;
import com.icicall.lukoil.superproject.common.uploads.UploadDocumentEventDto;
import com.icicall.lukoil.superproject.common.uploads.UploadDocumentEventStatus;
import com.icicall.lukoil.superproject.common.uploads.UploadResult;
import com.icicall.lukoil.superproject.common.uploads.filescontent.UploadDocumentContentDto;
import com.icicall.lukoil.superproject.common.uploads.filescontent.tn.PaymentAssignmentDocumentDto;
import com.icicall.lukoil.superproject.common.uploads.filescontent.tn.RouteTelegramDocumentDto;
import com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderSearchCriteria;
import com.icicall.lukoil.superproject.domain.main.transportationorders.PaymentDocument;
import com.icicall.lukoil.superproject.domain.main.transportationorders.RouteTelegramDocument;
import com.icicall.lukoil.superproject.domain.main.transportationorders.TransportationOrder;
import com.icicall.lukoil.superproject.parser.FileType;
import com.icicall.lukoil.superproject.parser.Parser;
import com.icicall.lukoil.superproject.parser.Result;
import com.icicall.lukoil.superproject.parser.UploadConfigurationDto;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Optional;
import java.util.ResourceBundle;

import static com.icicall.lukoil.superproject.common.uploads.DataType.TN_MPDOC;
import static com.icicall.lukoil.superproject.common.uploads.DataType.TN_PAYMENT_DOCUMENT;
import static org.springframework.util.StringUtils.getFilename;
import static org.springframework.util.StringUtils.getFilenameExtension;
import static org.springframework.util.StringUtils.stripFilenameExtension;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UploadDocumentParseProcessor {
    ResourceBundle filesImporterMessagesBundle;
    ParsersFactory parsersFactory;
    TransportationOrderService transportationOrderService;
    UploadConfigurationService uploadConfigurationService;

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
                    return parsingResultBuilder.addError(message).build();
                }
            }

            Result<T> parsingResult = parser.parse(content, uploadConfigurations);

            parsingResult.getMessages()
                    .forEach(m -> addParsingMessage(m, parsingResultBuilder));

            if (parsingResult.hasErrors()) {
                parsingResultBuilder.addError(filesImporterMessagesBundle.getString("errorDueFileParsing"));
                parsingResultBuilder.withStatus(UploadDocumentEventStatus.PARSING_ERROR);
            } else {
                parsingResultBuilder.addInfo(filesImporterMessagesBundle.getString("successfullyParsed"));
            }
            return parsingResultBuilder.withObject(parsingResult.getResult()).build();
        } else {
            return parsingResultBuilder.addError(filesImporterMessagesBundle.getString("missingFileTypeParser"))
                    .withStatus(UploadDocumentEventStatus.PARSING_ERROR)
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
        Optional<TransportationOrder> found = Arrays.stream(uploadDocumentEventDto.getFileName()
                        .split("_"))
                .findFirst()
                .map(n -> TransportationOrderSearchCriteria.builder().paymentAssignmentNumber(n).build())
                .flatMap(transportationOrderService::find);

        if (found.isPresent()) {
            TransportationOrder transportationOrder = found.get();
            DataType dataType = uploadDocumentEventDto.getDataType();

            if (dataType == TN_PAYMENT_DOCUMENT) {
                return uploadConfigurationService.buildFptUploadConfigurations(
                        uploadDocumentEventDto.getDataType(),
                        DocumentsExtractor.get(transportationOrder.getDocuments(), PaymentDocument.class),
                        PaymentAssignmentDocumentDto.Fields.text,
                        () -> (T) new PaymentAssignmentDocumentDto(transportationOrder.getExternalCode()));
            }

            if (dataType == TN_MPDOC) {
                return uploadConfigurationService.buildFptUploadConfigurations(
                        uploadDocumentEventDto.getDataType(),
                        DocumentsExtractor.get(transportationOrder.getDocuments(), RouteTelegramDocument.class),
                        RouteTelegramDocumentDto.Fields.text,
                        () -> (T) new RouteTelegramDocumentDto(transportationOrder.getExternalCode()));
            }
        }
        return Collections.emptyList();
    }
}
