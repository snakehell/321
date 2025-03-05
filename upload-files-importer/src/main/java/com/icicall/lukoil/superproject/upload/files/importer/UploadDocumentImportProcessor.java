package com.icicall.lukoil.superproject.upload.files.importer;

import com.icicall.lukoil.superproject.common.uploads.DataType;
import com.icicall.lukoil.superproject.common.uploads.UploadDocumentEventDto;
import com.icicall.lukoil.superproject.common.uploads.UploadResult;
import com.icicall.lukoil.superproject.common.uploads.filescontent.UploadDocumentContentDto;
import com.icicall.lukoil.superproject.common.uploads.filescontent.tn.OrderDto;
import com.icicall.lukoil.superproject.common.uploads.filescontent.tn.OrderRemovalDocumentDto;
import com.icicall.lukoil.superproject.common.uploads.filescontent.tn.PaymentAssignmentDocumentDto;
import com.icicall.lukoil.superproject.common.uploads.filescontent.tn.RouteTelegramCorrectionDocumentDto;
import com.icicall.lukoil.superproject.common.uploads.filescontent.tn.RouteTelegramDocumentDto;
import com.icicall.lukoil.superproject.common.uploads.filescontent.tn.RouteTelegramReceiptDto;
import com.icicall.lukoil.superproject.common.uploads.filescontent.tn.RouteTelegramReconciliationDto;
import com.icicall.lukoil.superproject.common.uploads.filescontent.tn.ServiceDto;
import com.icicall.lukoil.superproject.common.uploads.filescontent.tn.ServicePaymentDto;
import com.icicall.lukoil.superproject.common.uploads.filescontent.tn.TariffCatalogItemDto;
import com.icicall.lukoil.superproject.common.uploads.filescontent.tn.TariffSectionDto;
import com.icicall.lukoil.superproject.common.uploads.filescontent.transshipment.TransshipmentActMigrationDto;
import com.icicall.lukoil.superproject.common.web.utils.ObjectUtils;
import com.icicall.lukoil.superproject.domain.main.routes.Route;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.ShippingDocument;
import com.icicall.lukoil.superproject.upload.files.importer.config.UploadDocumentImportProcessingConfig;
import com.icicall.lukoil.superproject.upload.files.importer.events.RouteTelegramSummaryImportCompleteEvent;
import com.icicall.lukoil.superproject.upload.files.importer.events.RouteTelegramSummaryImportCompleteEvent.RouteTelegramSummaryImportCompleteEventBuilder;
import com.icicall.lukoil.superproject.upload.files.importer.events.ShippingDocumentImportCompleteEvent;
import com.icicall.lukoil.superproject.upload.files.importer.events.ShippingDocumentImportCompleteEvent.ShippingDocumentImportCompleteEventBuilder;
import com.icicall.lukoil.superproject.upload.files.importer.events.UploadDocumentImportCompleteEvent.UploadDocumentImportCompleteEventBuilder;
import com.icicall.lukoil.superproject.upload.files.importer.events.UploadEntity;
import com.icicall.lukoil.superproject.upload.files.importer.impl.Config;
import com.icicall.lukoil.superproject.upload.files.importer.impl.UploadDocumentStagedImporter;
import com.icicall.lukoil.superproject.upload.files.importer.orderremovaldocuments.OrderRemovalDocumentsData;
import com.icicall.lukoil.superproject.upload.files.importer.orderservices.OrderServicesData;
import com.icicall.lukoil.superproject.upload.files.importer.paymentassignmentremovaldocuments.PaymentAssignmentRemovalDocumentsData;
import com.icicall.lukoil.superproject.upload.files.importer.paymentdocuments.PaymentCorrectionDocumentsData;
import com.icicall.lukoil.superproject.upload.files.importer.paymentdocuments.PaymentDocumentsData;
import com.icicall.lukoil.superproject.upload.files.importer.routetelegrams.RouteTelegramCorrectionDocumentsData;
import com.icicall.lukoil.superproject.upload.files.importer.routetelegrams.RouteTelegramDocumentsData;
import com.icicall.lukoil.superproject.upload.files.importer.routeteleramreconciliations.RouteTelegramReconciliationImporter;
import com.icicall.lukoil.superproject.upload.files.importer.servicepayments.ServicePaymentsData;
import com.icicall.lukoil.superproject.upload.files.importer.tariffcatalogitems.TariffCatalogItemImporter;
import com.icicall.lukoil.superproject.upload.files.importer.transshipmentacts.RouteTelegramReceiptImporter;
import com.icicall.lukoil.superproject.upload.files.importer.transshipmentacts.migration.TransshipmentActMigrationImporter;
import com.icicall.lukoil.superproject.upload.files.importer.utils.ProcessingStatusUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collection;
import java.util.ResourceBundle;

import static com.icicall.lukoil.superproject.common.uploads.UploadStatus.SYS_ERROR;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UploadDocumentImportProcessor {
    ResourceBundle filesImporterMessagesBundle;
    UploadDocumentsImportConfig importConfigFactory;
    UploadDocumentStagedImporter importer;
    TransshipmentActMigrationImporter transshipmentActMigrationImporter;
    RouteTelegramReconciliationImporter routeTelegramReconciliationImporter;
    RouteTelegramReceiptImporter routeTelegramReceiptImporter;
    TariffCatalogItemImporter tariffCatalogItemImporter;
    ApplicationEventPublisher eventPublisher;

    @Transactional
    public <T extends UploadDocumentContentDto> Collection<UploadResult<?>> process(Collection<T> data,
                                                  UploadDocumentEventDto uploadDocumentEvent,
                                                  UploadDocumentImportProcessingConfig importProcessingConfig) {
        Collection<UploadResult<?>> uploadResults = new ArrayList<>();
        DataType dataType = uploadDocumentEvent.getDataType();

        if (dataType == DataType.TN_ORDERS) {
            Config<OrderDto, ShippingDocument> config = importConfigFactory.shippingDocumentImportConfiguration();

            data.forEach(d -> {
                UploadResult<ShippingDocument> status = importer.importData((OrderDto) d, config);
                uploadResults.add(status);

                ProcessingStatusUtils.fillProcessingStatus(d, status);

                ShippingDocumentImportCompleteEvent importCompleteEvent = getShippingDocumentImportCompleteEventBuilder(
                        dataType, uploadDocumentEvent, importProcessingConfig)
                        .result(UploadEntity.builder()
                                .uploadStatus(status.getStatus())
                                .shippingDocument(status.getObject())
                                .messages(status.getMessages())
                                .build())
                        .build();
                eventPublisher.publishEvent(importCompleteEvent);
            });
        } else if (dataType == DataType.TN_TARIFF_SECTIONS) {
            Config<Collection<TariffSectionDto>, Route> config = importConfigFactory.routeSectionImportConfiguration();

            UploadResult<Route> status = importer.importData((Collection<TariffSectionDto>) data, config);
            uploadResults.add(status);

            ProcessingStatusUtils.fillProcessingStatus(data, status);
        } else if (dataType == DataType.TN_SERVICE) {
            Config<Collection<ServiceDto>, OrderServicesData> config =
                    importConfigFactory.orderServiceImportConfiguration();

            UploadResult<OrderServicesData> status = importer.importData((Collection<ServiceDto>) data, config);
            uploadResults.add(status);

            ProcessingStatusUtils.fillProcessingStatus(data, status);

            ShippingDocumentImportCompleteEvent importCompleteEvent = getShippingDocumentImportCompleteEventBuilder(
                    dataType, uploadDocumentEvent, importProcessingConfig)
                    .result(UploadEntity.builder()
                            .uploadStatus(status.getStatus())
                            .messages(status.getMessages())
                            .build())
                    .build();
            eventPublisher.publishEvent(importCompleteEvent);
        } else if (dataType == DataType.TN_SERVICE_PAYMENTS) {
            Config<Collection<ServicePaymentDto>, ServicePaymentsData> config =
                    importConfigFactory.servicePaymentImportConfiguration();

            UploadResult<ServicePaymentsData> status =
                    importer.importData((Collection<ServicePaymentDto>) data, config);
            uploadResults.add(status);

            ProcessingStatusUtils.fillProcessingStatus(data, status);

            ShippingDocumentImportCompleteEvent importCompleteEvent = getShippingDocumentImportCompleteEventBuilder(
                    dataType, uploadDocumentEvent, importProcessingConfig)
                    .result(UploadEntity.builder()
                            .uploadStatus(status.getStatus())
                            .messages(status.getMessages())
                            .build())
                    .build();
            eventPublisher.publishEvent(importCompleteEvent);
        } else if (dataType == DataType.TN_PAYMENT_DOCUMENT) {
            Config<Collection<PaymentAssignmentDocumentDto>, PaymentDocumentsData> config =
                    importConfigFactory.paymentDocumentImportConfiguration();

            UploadResult<PaymentDocumentsData> status =
                    importer.importData((Collection<PaymentAssignmentDocumentDto>) data, config);
            uploadResults.add(status);

            ProcessingStatusUtils.fillProcessingStatus(data, status);

            ShippingDocumentImportCompleteEvent importCompleteEvent = getShippingDocumentImportCompleteEventBuilder(
                    dataType, uploadDocumentEvent, importProcessingConfig)
                    .result(UploadEntity.builder()
                            .uploadStatus(status.getStatus())
                            .uploadDocuments(ObjectUtils.extractField(status.getObject(),
                                    PaymentDocumentsData::getUploadDocuments))
                            .shippingDocument(ObjectUtils.extractField(status.getObject(),
                                    PaymentDocumentsData::getShippingDocument))
                            .messages(status.getMessages())
                            .build())
                    .build();
            eventPublisher.publishEvent(importCompleteEvent);
        } else if (dataType == DataType.TN_DP_PAY) {
            Config<Collection<PaymentAssignmentDocumentDto>, PaymentCorrectionDocumentsData> config =
                    importConfigFactory.paymentCorrectionDocumentImportConfiguration();

            UploadResult<PaymentCorrectionDocumentsData> status =
                    importer.importData((Collection<PaymentAssignmentDocumentDto>) data, config);
            uploadResults.add(status);

            ProcessingStatusUtils.fillProcessingStatus(data, status);

            ShippingDocumentImportCompleteEvent importCompleteEvent = getShippingDocumentImportCompleteEventBuilder(
                    dataType, uploadDocumentEvent, importProcessingConfig)
                    .result(UploadEntity.builder()
                            .uploadStatus(status.getStatus())
                            .uploadDocuments(ObjectUtils.extractField(status.getObject(),
                                    PaymentCorrectionDocumentsData::getUploadDocuments))
                            .shippingDocument(ObjectUtils.extractField(status.getObject(),
                                    PaymentCorrectionDocumentsData::getShippingDocument))
                            .messages(status.getMessages())
                            .build())
                    .build();
            eventPublisher.publishEvent(importCompleteEvent);
        } else if (dataType == DataType.TN_MPDOC) {
            Config<Collection<RouteTelegramDocumentDto>, RouteTelegramDocumentsData> config =
                    importConfigFactory.routeTelegramDocumentImportConfiguration();

            UploadResult<RouteTelegramDocumentsData> status =
                    importer.importData((Collection<RouteTelegramDocumentDto>) data, config);
            uploadResults.add(status);

            ProcessingStatusUtils.fillProcessingStatus(data, status);

            ShippingDocumentImportCompleteEvent importCompleteEvent = getShippingDocumentImportCompleteEventBuilder(
                    dataType, uploadDocumentEvent, importProcessingConfig)
                    .result(UploadEntity.builder()
                            .uploadStatus(status.getStatus())
                            .uploadDocuments(ObjectUtils.extractField(status.getObject(),
                                            RouteTelegramDocumentsData::getUploadDocuments))
                            .shippingDocument(ObjectUtils.extractField(status.getObject(),
                                    RouteTelegramDocumentsData::getShippingDocument))
                            .messages(status.getMessages())
                            .build())
                    .build();
            eventPublisher.publishEvent(importCompleteEvent);
        } else if (dataType == DataType.TN_DOP_MP) {
            Config<Collection<RouteTelegramCorrectionDocumentDto>, RouteTelegramCorrectionDocumentsData> config =
                    importConfigFactory.routeTelegramCoerrectionDocumentImportConfiguration();

            UploadResult<RouteTelegramCorrectionDocumentsData> status =
                    importer.importData((Collection<RouteTelegramCorrectionDocumentDto>) data, config);
            uploadResults.add(status);

            ProcessingStatusUtils.fillProcessingStatus(data, status);

            ShippingDocumentImportCompleteEvent importCompleteEvent = getShippingDocumentImportCompleteEventBuilder(
                    dataType, uploadDocumentEvent, importProcessingConfig)
                    .result(UploadEntity.builder()
                            .uploadStatus(status.getStatus())
                            .uploadDocuments(ObjectUtils.extractField(status.getObject(),
                                            RouteTelegramCorrectionDocumentsData::getUploadDocuments))
                            .shippingDocument(ObjectUtils.extractField(status.getObject(),
                                            RouteTelegramCorrectionDocumentsData::getShippingDocument))
                            .messages(status.getMessages())
                            .build())
                    .build();
            eventPublisher.publishEvent(importCompleteEvent);
        } else if (dataType == DataType.TN_REMOV_ZP) {
            Config<Collection<OrderRemovalDocumentDto>, PaymentAssignmentRemovalDocumentsData> config =
                    importConfigFactory.paymentAssignmentRemovalDocumentImportConfiguration();

            UploadResult<PaymentAssignmentRemovalDocumentsData> status =
                    importer.importData((Collection<OrderRemovalDocumentDto>) data, config);
            uploadResults.add(status);

            ProcessingStatusUtils.fillProcessingStatus(data, status);

            ShippingDocumentImportCompleteEvent importCompleteEvent = getShippingDocumentImportCompleteEventBuilder(
                    dataType, uploadDocumentEvent, importProcessingConfig)
                    .result(UploadEntity.builder()
                            .uploadStatus(status.getStatus())
                            .uploadDocuments(ObjectUtils.extractField(status.getObject(),
                                            PaymentAssignmentRemovalDocumentsData::getUploadDocuments))
                            .shippingDocument(ObjectUtils.extractField(status.getObject(),
                                            PaymentAssignmentRemovalDocumentsData::getShippingDocument))
                            .description(ObjectUtils.extractField(status.getObject(),
                                            PaymentAssignmentRemovalDocumentsData::getDescription))
                            .messages(status.getMessages())
                            .build())
                    .build();
            eventPublisher.publishEvent(importCompleteEvent);
        } else if (dataType == DataType.TN_REMOV) {
            Config<Collection<OrderRemovalDocumentDto>, OrderRemovalDocumentsData> config =
                    importConfigFactory.orderRemovalDocumentImportConfiguration();

            UploadResult<OrderRemovalDocumentsData> status =
                    importer.importData((Collection<OrderRemovalDocumentDto>) data, config);
            uploadResults.add(status);

            ProcessingStatusUtils.fillProcessingStatus(data, status);

            ShippingDocumentImportCompleteEvent importCompleteEvent = getShippingDocumentImportCompleteEventBuilder(
                    dataType, uploadDocumentEvent, importProcessingConfig)
                    .result(UploadEntity.builder()
                            .uploadStatus(status.getStatus())
                            .uploadDocuments(ObjectUtils.extractField(status.getObject(),
                                    OrderRemovalDocumentsData::getUploadDocuments))
                            .shippingDocument(ObjectUtils.extractField(status.getObject(),
                                    OrderRemovalDocumentsData::getShippingDocument))
                            .description(ObjectUtils.extractField(status.getObject(),
                                    OrderRemovalDocumentsData::getDescription))
                            .messages(status.getMessages())
                            .build())
                    .build();
            eventPublisher.publishEvent(importCompleteEvent);
        } else if (dataType == DataType.TN_TARIFF_CATALOG) {
            uploadResults.addAll(tariffCatalogItemImporter.doImport((Collection<TariffCatalogItemDto>) data));
        } else if (dataType == DataType.TN_ROUTE_TELEGRAM_RECEIPTS) {
            RouteTelegramSummaryImportCompleteEventBuilder<?, ?> importCompleteEventBuilder =
                    getRouteTelegramSummaryImportCompleteEventBuilder(dataType,
                            uploadDocumentEvent,
                            importProcessingConfig);

            uploadResults.addAll(routeTelegramReceiptImporter.doImport(
                    (Collection<RouteTelegramReceiptDto>) data, importCompleteEventBuilder));

            eventPublisher.publishEvent(importCompleteEventBuilder.build());
        } else if (dataType == DataType.TN_ROUTE_TELEGRAM_RECONCILIATION) {
            RouteTelegramSummaryImportCompleteEventBuilder<?, ?> importCompleteEventBuilder =
                    getRouteTelegramSummaryImportCompleteEventBuilder(dataType,
                            uploadDocumentEvent,
                            importProcessingConfig);

            uploadResults.addAll(routeTelegramReconciliationImporter.doImport(
                    (Collection<RouteTelegramReconciliationDto>) data, importCompleteEventBuilder));

            eventPublisher.publishEvent(importCompleteEventBuilder.build());
        } else if (dataType == DataType.MIGRATION_TRANSSHIPMENT_ACT_UPLOADS) {
            uploadResults.addAll(
                    transshipmentActMigrationImporter.doImport((Collection<TransshipmentActMigrationDto>) data));
        } else {
            UploadResult status = UploadResult.builder()
                    .addError(UploadResult.Category.MISSING_PARSER,
                            filesImporterMessagesBundle.getString("processingSequenceIsNotDefined"))
                    .withStatus(SYS_ERROR)
                    .build();
            uploadResults.add(status);

            ProcessingStatusUtils.fillProcessingStatus(data, status);

            ShippingDocumentImportCompleteEvent importCompleteEvent = getShippingDocumentImportCompleteEventBuilder(
                    dataType, uploadDocumentEvent, importProcessingConfig)
                    .result(UploadEntity.builder()
                            .uploadStatus(status.getStatus())
                            .messages(status.getMessages())
                            .build())
                    .build();

            eventPublisher.publishEvent(importCompleteEvent);
        }

        return uploadResults;
    }

    private ShippingDocumentImportCompleteEventBuilder<?, ?> getShippingDocumentImportCompleteEventBuilder(
            DataType dataType,
            UploadDocumentEventDto uploadDocumentEvent,
            UploadDocumentImportProcessingConfig importProcessingConfig) {
        ShippingDocumentImportCompleteEventBuilder<?, ?> importCompleteEventBuilder =
                ShippingDocumentImportCompleteEvent.builder();
        fillUploadDocumentImportCompleteEventBuilder(
                importCompleteEventBuilder, dataType, uploadDocumentEvent, importProcessingConfig);
        return importCompleteEventBuilder;
    }

    private RouteTelegramSummaryImportCompleteEventBuilder<?, ?> getRouteTelegramSummaryImportCompleteEventBuilder(
            DataType dataType,
            UploadDocumentEventDto uploadDocumentEvent,
            UploadDocumentImportProcessingConfig importProcessingConfig) {
        RouteTelegramSummaryImportCompleteEventBuilder<?, ?> importCompleteEventBuilder =
                RouteTelegramSummaryImportCompleteEvent.builder();
        fillUploadDocumentImportCompleteEventBuilder(
                importCompleteEventBuilder, dataType, uploadDocumentEvent, importProcessingConfig);
        return importCompleteEventBuilder;
    }

    private <T> void fillUploadDocumentImportCompleteEventBuilder(
            UploadDocumentImportCompleteEventBuilder<T, ?, ?> event,
            DataType dataType,
            UploadDocumentEventDto uploadDocumentEvent,
            UploadDocumentImportProcessingConfig importProcessingConfig) {
        event.dataType(dataType)
                .fileName(uploadDocumentEvent.getFileName())
                .uploadTimestamp(uploadDocumentEvent.getUploadTimestamp())
                .sendNotification(importProcessingConfig.isSendNotification())
                .checkSentNotification(importProcessingConfig.isCheckSentNotification())
                .sendIntegrationRequest(importProcessingConfig.isSendIntegrationRequest());
    }
}
