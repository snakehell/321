package com.icicall.lukoil.superproject.upload.files.importer;

import com.icicall.lukoil.superproject.application.transportationorders.TransportationOrderService;
import com.icicall.lukoil.superproject.common.uploads.UploadDocumentEventDto;
import com.icicall.lukoil.superproject.common.uploads.UploadDocumentEventStatus;
import com.icicall.lukoil.superproject.common.uploads.UploadResult;
import com.icicall.lukoil.superproject.common.uploads.filescontent.UploadDocumentContentDto;
import com.icicall.lukoil.superproject.common.uploads.filescontent.tn.PaymentAssignmentDocumentDto;
import com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderSearchCriteria;
import com.icicall.lukoil.superproject.domain.main.transportationorders.TransportationOrder;
import com.icicall.lukoil.superproject.parser.FileType;
import com.icicall.lukoil.superproject.parser.Parser;
import com.icicall.lukoil.superproject.parser.Result;
import com.icicall.lukoil.superproject.parser.UploadConfigurationDto;
import com.icicall.lukoil.superproject.parser.UploadConfigurationValueDto;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.common.uploads.DataType.TN_PAYMENT_DOCUMENT;
import static org.springframework.util.StringUtils.getFilenameExtension;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UploadDocumentParseProcessor {
    ResourceBundle filesImporterMessagesBundle;
    ParsersFactory parsersFactory;
    TransportationOrderService transportationOrderService;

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
            if (parser.processedFileType() == FileType.FPT
                    && uploadDocumentEventDto.getDataType() == TN_PAYMENT_DOCUMENT) {
                uploadConfigurations = buildFptUploadConfigurations(uploadDocumentEventDto);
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
            Collection<UploadConfigurationValueDto> values = transportationOrder.getPaymentDocuments()
                    .stream()
                    .map(pd -> new UploadConfigurationValueDto(
                            PaymentAssignmentDocumentDto.Fields.text,
                            UploadConfigurationValueDto.Placement.ROWS,
                            UploadConfigurationValueDto.SearchBinding.HEADER,
                            pd.getDocumentField() == null
                                    ? null
                                    : Integer.valueOf(pd.getDocumentField()),
                            null,
                            null,
                            Collections.emptyList()))
                    .collect(Collectors.toList());

            return List.of((UploadConfigurationDto<T>) new UploadConfigurationDto<>(
                    uploadDocumentEventDto.getDataType(),
                    uploadDocumentEventDto.getDataType().name() + " FPT version",
                    PaymentAssignmentDocumentDto.class,
                    "Cp866",
                    () -> new PaymentAssignmentDocumentDto(transportationOrder.getExternalCode()),
                    values));
        } else {
            return Collections.emptyList();
        }
    }
}
