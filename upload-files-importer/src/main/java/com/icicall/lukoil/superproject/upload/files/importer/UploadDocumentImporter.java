package com.icicall.lukoil.superproject.upload.files.importer;

import com.icicall.ideal.integrator.importer.api.Config;
import com.icicall.ideal.integrator.importer.api.DefaultImporterImpl;
import com.icicall.ideal.integrator.importer.api.Importer;
import com.icicall.ideal.integrator.importer.api.Status;
import com.icicall.lukoil.superproject.application.transportationorders.TransportationOrderService;
import com.icicall.lukoil.superproject.application.uploads.SaveUploadedFileEvent;
import com.icicall.lukoil.superproject.application.uploads.UploadDocumentContentMapper;
import com.icicall.lukoil.superproject.application.uploads.UploadDocumentContents;
import com.icicall.lukoil.superproject.application.uploads.UploadDocumentEvents;
import com.icicall.lukoil.superproject.common.uploads.DataType;
import com.icicall.lukoil.superproject.common.uploads.UploadDocumentDto;
import com.icicall.lukoil.superproject.common.uploads.UploadDocumentEventDto;
import com.icicall.lukoil.superproject.common.uploads.UploadDocumentEventStatus;
import com.icicall.lukoil.superproject.common.uploads.UploadDocumentHeaderDto;
import com.icicall.lukoil.superproject.common.uploads.UploadDocumentState;
import com.icicall.lukoil.superproject.common.uploads.UploadResult;
import com.icicall.lukoil.superproject.common.uploads.filescontent.UploadDocumentContentDto;
import com.icicall.lukoil.superproject.common.uploads.filescontent.tn.OrderDto;
import com.icicall.lukoil.superproject.common.uploads.filescontent.tn.PaymentAssignmentDocumentDto;
import com.icicall.lukoil.superproject.common.uploads.filescontent.tn.RouteTelegramReceiptDto;
import com.icicall.lukoil.superproject.common.uploads.filescontent.tn.ServiceDto;
import com.icicall.lukoil.superproject.common.uploads.filescontent.tn.ServicePaymentDto;
import com.icicall.lukoil.superproject.common.uploads.filescontent.tn.TariffSectionDto;
import com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderSearchCriteria;
import com.icicall.lukoil.superproject.domain.main.routes.Route;
import com.icicall.lukoil.superproject.domain.main.transportationorders.TransportationOrder;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentAct;
import com.icicall.lukoil.superproject.domain.main.uploads.ProcessingStatus;
import com.icicall.lukoil.superproject.domain.main.uploads.UploadDocumentEvent;
import com.icicall.lukoil.superproject.parser.FileType;
import com.icicall.lukoil.superproject.parser.Parser;
import com.icicall.lukoil.superproject.parser.Result;
import com.icicall.lukoil.superproject.parser.UploadConfigurationDto;
import com.icicall.lukoil.superproject.parser.UploadConfigurationValueDto;
import com.icicall.lukoil.superproject.upload.files.importer.orderservices.OrderServicesData;
import com.icicall.lukoil.superproject.upload.files.importer.paymentdocuments.PaymentDocumentsData;
import com.icicall.lukoil.superproject.upload.files.importer.servicepayments.ServicePaymentsData;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.common.uploads.DataType.TN_PAYMENT_DOCUMENT;
import static com.icicall.lukoil.superproject.common.uploads.DataType.TN_ROUTE_TELEGRAM_RECEIPTS;
import static org.springframework.util.StringUtils.getFilenameExtension;

@Service
@Transactional
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UploadDocumentImporter {
    UploadConfigurationService uploadConfigurationService;
    UploadDocumentEvents uploadDocumentEvents;
    UploadDocumentContents uploadDocumentContents;
    UploadDocumentEventMapper mapper;
    UploadDocumentContentMapper uploadDocumentContentMapper;
    ApplicationEventPublisher publisher;
    ParsersFactory parsersFactory;
    UploadDocumentsImportConfig importConfigFactory;
    TransportationOrderService transportationOrderService;

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public <T extends UploadDocumentContentDto> Collection<UploadResult.Message> importData(
            UploadDocumentEventDto uploadDocumentEventDto,
            byte[] content) {

        List<UploadConfigurationDto<UploadDocumentContentDto>> uploadConfigurations =
                uploadConfigurationService.find(uploadDocumentEventDto.getDataType());

        return doImport(uploadDocumentEventDto, uploadConfigurations, content);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public <T extends UploadDocumentContentDto> Collection<UploadResult.Message> importData(
            UploadDocumentEventDto uploadDocumentEventDto,
            Collection<UploadConfigurationDto<T>> uploadConfigurations,
            byte[] content) {
        return doImport(uploadDocumentEventDto, uploadConfigurations, content);
    }

    private <T extends UploadDocumentContentDto> Collection<UploadResult.Message> doImport(
            UploadDocumentEventDto uploadDocumentEventDto,
            Collection<UploadConfigurationDto<T>> uploadConfigurations,
            byte[] content) {
        UploadResult.Builder parsingResultBuilder = UploadResult.builder();
        UploadResult.CollectionBuilder<UUID> importResultBuilder = UploadResult.collectionBuilder();

        Collection<T> parsedData =
                parsing(uploadDocumentEventDto, uploadConfigurations, content, parsingResultBuilder);

        if (!parsingResultBuilder.hasErrors()) {
            importing(parsedData, uploadDocumentEventDto.getDataType(), importResultBuilder);
            uploadDocumentEventDto.setProcessedTimestamp(LocalDateTime.now());
        }

        if (parsingResultBuilder.hasErrors()) {
            uploadDocumentEventDto.setStatus(UploadDocumentEventStatus.PARSING_ERROR);
        } else if (importResultBuilder.hasErrors()) {
            uploadDocumentEventDto.setStatus(UploadDocumentEventStatus.PROCESSING_ERROR);
        } else {
            uploadDocumentEventDto.setStatus(UploadDocumentEventStatus.SUCCESS);
        }

        UploadResult<UUID> parsingResult = parsingResultBuilder.build();
        Collection<UploadResult<UUID>> importResults = importResultBuilder.build();

        uploadDocumentEventDto.setDescription(buildDescription(parsingResult, importResults));

        UploadDocumentEvent savedUploadDocumentEvent =
                uploadDocumentEvents.add(mapper.mapToEntity(uploadDocumentEventDto));

        addProcessingStatus(parsedData, savedUploadDocumentEvent, parsingResult, importResults);

        publisher.publishEvent(buildEvent(uploadDocumentEventDto, content));

        Collection<UploadResult<UUID>> totalResults = new ArrayList<>();
        totalResults.add(parsingResult);
        totalResults.addAll(importResults);

        return totalResults.stream()
                .flatMap(r -> r.getMessages().stream())
                .collect(Collectors.toList());
    }

    private SaveUploadedFileEvent buildEvent(UploadDocumentEventDto uploadDocumentEventDto, byte[] content) {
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
        return new SaveUploadedFileEvent(uploadDocumentDto);
    }

    private String buildDescription(UploadResult<UUID> parsingResult,
                                    Collection<UploadResult<UUID>> importResult) {
        List<UploadResult<UUID>> totalResults = new ArrayList<>();
        totalResults.add(parsingResult);
        totalResults.addAll(importResult);

        return totalResults.stream()
                .map(UploadResult::getMessagesText)
                .collect(Collectors.joining(System.lineSeparator()));
    }

    private <T extends UploadDocumentContentDto> void addProcessingStatus(Collection<T> parsedData,
                                                              UploadDocumentEvent uploadDocumentEvent,
                                                              UploadResult<UUID> parsingResult,
                                                              Collection<UploadResult<UUID>> importResults) {
        parsedData.stream()
                .map(uploadDocumentContentMapper::mapToEntity)
                .peek(f -> {
                    f.setUploadDocumentEvent(uploadDocumentEvent);

                    ProcessingStatus.Status status;
                    String description = parsingResult.getMessagesText();

                    if (parsingResult.hasErrors()) {
                        status = ProcessingStatus.Status.FAILED;
                    } else {
                        Optional<UploadResult<UUID>> dtoImportResult = importResults.stream()
                                .filter(r -> Objects.equals(r.getObjectId(), f.getId()))
                                .findFirst()
                                .or(() -> importResults.stream().findFirst());
                        if (dtoImportResult.isEmpty()) {
                            status = ProcessingStatus.Status.FAILED;
                        } else {
                            status = dtoImportResult.get().getStatus() == UploadDocumentEventStatus.PROCESSING_ERROR
                                    ? ProcessingStatus.Status.FAILED
                                    : ProcessingStatus.Status.PROCESSED;
                            description += System.lineSeparator() + dtoImportResult.get().getMessagesText();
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

    private <T extends UploadDocumentContentDto> Collection<T> parsing(UploadDocumentEventDto uploadDocumentEventDto,
                                                       Collection<UploadConfigurationDto<T>> uploadConfigurations,
                                                       byte[] content,
                                                       UploadResult.Builder uploadResultBuilder) {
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
                    .forEach(m -> addParsingMessage(m, uploadResultBuilder));

            if (parsingResult.hasErrors()) {
                uploadResultBuilder.addError("Произошла ошибка во время разбора файла");
                uploadResultBuilder.withStatus(UploadDocumentEventStatus.PARSING_ERROR);
            } else {
                uploadResultBuilder.addInfo("Файл загружен успешно");
            }
            return parsingResult.getResult();
        } else {
            uploadResultBuilder.addError("Не найден парсер для этого типа файла");
            uploadResultBuilder.withStatus(UploadDocumentEventStatus.PARSING_ERROR);
            return Collections.emptyList();
        }
    }

    private void addParsingMessage(Result.Message message, UploadResult.Builder uploadResultBuilder) {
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

    private void importing(Collection<? extends UploadDocumentContentDto> data,
                           DataType dataType,
                           UploadResult.CollectionBuilder<UUID> importResultBuilder) {
        Importer importer = new DefaultImporterImpl();

        if (dataType == DataType.TN_ORDERS) {
            Config<OrderDto, TransportationOrder> config = importConfigFactory.transportationOrderImportConfiguration();

            data.forEach(d -> {
                Status<TransportationOrder> status = importer.importData((OrderDto) d, config);
                status.getMessages().forEach(m -> addImportMessage(m, (d).getId(), importResultBuilder));
                if (status.hasErrors()) {
                    importResultBuilder.withStatus(UploadDocumentEventStatus.PROCESSING_ERROR, d.getId());
                } else {
                    importResultBuilder.withStatus(UploadDocumentEventStatus.SUCCESS, d.getId());
                }
            });
        } else if (dataType == DataType.TN_TARIFF_SECTIONS) {
            Config<Collection<TariffSectionDto>, Route> config = importConfigFactory.routeSectionImportConfiguration();

            Status<Route> status = importer.importData((Collection<TariffSectionDto>) data, config);
            status.getMessages().forEach(m -> addImportMessage(m, null, importResultBuilder));
            if (status.hasErrors()) {
                importResultBuilder.withStatus(UploadDocumentEventStatus.PROCESSING_ERROR, null);
            } else {
                importResultBuilder.withStatus(UploadDocumentEventStatus.SUCCESS, null);
            }
        } else if (dataType == DataType.TN_SERVICE) {
            Config<Collection<ServiceDto>, OrderServicesData> config =
                    importConfigFactory.orderServiceImportConfiguration();

            Status<OrderServicesData> status = importer.importData((Collection<ServiceDto>) data, config);
            status.getMessages().forEach(m -> addImportMessage(m, null, importResultBuilder));
            if (status.hasErrors()) {
                importResultBuilder.withStatus(UploadDocumentEventStatus.PROCESSING_ERROR, null);
            } else {
                importResultBuilder.withStatus(UploadDocumentEventStatus.SUCCESS, null);
            }
        } else if (dataType == DataType.TN_SERVICE_PAYMENTS) {
            Config<Collection<ServicePaymentDto>, ServicePaymentsData> config =
                    importConfigFactory.servicePaymentImportConfiguration();

            Status<ServicePaymentsData> status = importer.importData((Collection<ServicePaymentDto>) data, config);
            status.getMessages().forEach(m -> addImportMessage(m, null, importResultBuilder));
            if (status.hasErrors()) {
                importResultBuilder.withStatus(UploadDocumentEventStatus.PROCESSING_ERROR, null);
            } else {
                importResultBuilder.withStatus(UploadDocumentEventStatus.SUCCESS, null);
            }
        } else if (dataType == DataType.TN_PAYMENT_DOCUMENT) {
            Config<Collection<PaymentAssignmentDocumentDto>, PaymentDocumentsData> config =
                    importConfigFactory.paymentDocumentImportConfiguration();

            Status<PaymentDocumentsData> status =
                    importer.importData((Collection<PaymentAssignmentDocumentDto>) data, config);
            status.getMessages().forEach(m -> addImportMessage(m, null, importResultBuilder));
            if (status.hasErrors()) {
                importResultBuilder.withStatus(UploadDocumentEventStatus.PROCESSING_ERROR, null);
            } else {
                importResultBuilder.withStatus(UploadDocumentEventStatus.SUCCESS, null);
            }
        } else if (dataType == TN_ROUTE_TELEGRAM_RECEIPTS) {
            Config<RouteTelegramReceiptDto, TransshipmentAct> config =
                    importConfigFactory.tnTransshipmentActImportConfiguration();

            data.forEach(d -> {
                Status<TransshipmentAct> status = importer.importData((RouteTelegramReceiptDto) d, config);
                status.getMessages().forEach(m -> addImportMessage(m, (d).getId(), importResultBuilder));
                if (status.hasErrors()) {
                    importResultBuilder.withStatus(UploadDocumentEventStatus.PROCESSING_ERROR, d.getId());
                } else {
                    importResultBuilder.withStatus(UploadDocumentEventStatus.SUCCESS, d.getId());
                }
            });
        } else {
            importResultBuilder.withStatus(UploadDocumentEventStatus.PROCESSING_ERROR, null);
            importResultBuilder.addError("Не определена последовательность обработки", null);
        }
    }

    private void addImportMessage(Status.Message message,
                                  UUID id,
                                  UploadResult.CollectionBuilder<UUID> importResultBuilder) {
        switch (message.getType()) {
            case INFO:      importResultBuilder.addInfo(buildImportResultMessage(message), id);
                break;
            case WARNING:   importResultBuilder.addWarning(buildImportResultMessage(message), id);
                break;
            case ERROR:     importResultBuilder.addError(buildImportResultMessage(message), id);
                break;
            default:    throw new IllegalArgumentException("Unknown message type: " + message.getType());
        }
    }

    private String buildImportResultMessage(Status.Message message) {
        if (StringUtils.hasText(message.getMarker())) {
            return message.getMarker() + ": " + message.getMessage();
        }
        return message.getMessage();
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
