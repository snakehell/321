package com.icicall.lukoil.superproject.upload.files.importer;

import com.icicall.ideal.integrator.importer.api.Config;
import com.icicall.ideal.integrator.importer.api.Importer;
import com.icicall.ideal.integrator.importer.api.Status;
import com.icicall.lukoil.superproject.common.uploads.DataType;
import com.icicall.lukoil.superproject.common.uploads.UploadDocumentEventStatus;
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
import com.icicall.lukoil.superproject.domain.main.routes.Route;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.ShippingDocument;
import com.icicall.lukoil.superproject.domain.main.tariffsections.TariffSection;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentAct;
import com.icicall.lukoil.superproject.upload.files.importer.orderremovaldocuments.OrderRemovalDocumentsData;
import com.icicall.lukoil.superproject.upload.files.importer.orderservices.OrderServicesData;
import com.icicall.lukoil.superproject.upload.files.importer.paymentdocuments.PaymentDocumentsData;
import com.icicall.lukoil.superproject.upload.files.importer.routetelegrams.RouteTelegramCorrectionDocumentsData;
import com.icicall.lukoil.superproject.upload.files.importer.routetelegrams.RouteTelegramDocumentsData;
import com.icicall.lukoil.superproject.upload.files.importer.routeteleramreconciliations.RouteTelegramReconciliationImporter;
import com.icicall.lukoil.superproject.upload.files.importer.servicepayments.ServicePaymentsData;
import com.icicall.lukoil.superproject.upload.files.importer.tariffcatalogitems.TariffCatalogItemImporter;
import com.icicall.lukoil.superproject.upload.files.importer.transshipmentacts.migration.TransshipmentActMigrationImporter;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.Collection;
import java.util.ResourceBundle;
import java.util.UUID;
import java.util.function.Function;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UploadDocumentImportProcessor {
    ResourceBundle filesImporterMessagesBundle;
    UploadDocumentsImportConfig importConfigFactory;
    @com.icicall.ideal.integrator.importer.impl.Transactional
    Importer importer;
    TransshipmentActMigrationImporter transshipmentActMigrationImporter;
    RouteTelegramReconciliationImporter routeTelegramReconciliationImporter;
    TariffCatalogItemImporter tariffCatalogItemImporter;

    @Transactional
    public Collection<UploadResult<UUID>> process(Collection<? extends UploadDocumentContentDto> data,
                                                  DataType dataType) {
        UploadResult.CollectionBuilder<UUID> importResultBuilder = UploadResult.collectionBuilder();

        if (dataType == DataType.TN_ORDERS) {
            Config<OrderDto, ShippingDocument> config = importConfigFactory.shippingDocumentImportConfiguration();

            data.forEach(d -> {
                Status<ShippingDocument> status = importer.importData((OrderDto) d, config);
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
        } else if (dataType == DataType.TN_MPDOC) {
            Config<Collection<RouteTelegramDocumentDto>, RouteTelegramDocumentsData> config =
                    importConfigFactory.routeTelegramDocumentImportConfiguration();

            Status<RouteTelegramDocumentsData> status =
                    importer.importData((Collection<RouteTelegramDocumentDto>) data, config);
            status.getMessages().forEach(m -> addImportMessage(m, null, importResultBuilder));
            if (status.hasErrors()) {
                importResultBuilder.withStatus(UploadDocumentEventStatus.PROCESSING_ERROR, null);
            } else {
                importResultBuilder.withStatus(UploadDocumentEventStatus.SUCCESS, null);
            }
        } else if (dataType == DataType.TN_DOP_MP) {
            Config<Collection<RouteTelegramCorrectionDocumentDto>, RouteTelegramCorrectionDocumentsData> config =
                    importConfigFactory.routeTelegramCoerrectionDocumentImportConfiguration();

            Status<RouteTelegramCorrectionDocumentsData> status =
                    importer.importData((Collection<RouteTelegramCorrectionDocumentDto>) data, config);
            status.getMessages().forEach(m -> addImportMessage(m, null, importResultBuilder));
            if (status.hasErrors()) {
                importResultBuilder.withStatus(UploadDocumentEventStatus.PROCESSING_ERROR, null);
            } else {
                importResultBuilder.withStatus(UploadDocumentEventStatus.SUCCESS, null);
            }
        } else if (dataType == DataType.TN_REMOV) {
            Config<Collection<OrderRemovalDocumentDto>, OrderRemovalDocumentsData> config =
                    importConfigFactory.orderRemovalDocumentImportConfiguration();

            Status<OrderRemovalDocumentsData> status =
                    importer.importData((Collection<OrderRemovalDocumentDto>) data, config);
            status.getMessages().forEach(m -> addImportMessage(m, null, importResultBuilder));
            if (status.hasErrors()) {
                importResultBuilder.withStatus(UploadDocumentEventStatus.PROCESSING_ERROR, null);
            } else {
                importResultBuilder.withStatus(UploadDocumentEventStatus.SUCCESS, null);
            }
        } else if (dataType == DataType.TN_TARIFF_CATALOG) {
            Collection<Status<TariffSection>> statuses =
                    tariffCatalogItemImporter.doImport((Collection<TariffCatalogItemDto>) data);

            processStatuses(statuses, TariffSection::getId, importResultBuilder);
        } else if (dataType == DataType.TN_ROUTE_TELEGRAM_RECEIPTS) {
            Config<RouteTelegramReceiptDto, TransshipmentAct> config =
                    importConfigFactory.tnTransshipmentActImportConfiguration();

            data.forEach(d -> {
                Status<TransshipmentAct> status = importer.importData((RouteTelegramReceiptDto) d, config);
                status.getMessages().forEach(m -> addImportMessage(m, (d).getId(), importResultBuilder));

                boolean systemErrorExists = isSystemErrorExists(status.getMessages());

                if (systemErrorExists) {
                    importResultBuilder.withStatus(UploadDocumentEventStatus.SYS_ERROR, d.getId());
                } else if (status.hasErrors()) {
                    importResultBuilder.withStatus(UploadDocumentEventStatus.PROCESSING_ERROR, d.getId());
                } else {
                    importResultBuilder.withStatus(UploadDocumentEventStatus.SUCCESS, d.getId());
                }
            });
        } else if (dataType == DataType.TN_ROUTE_TELEGRAM_RECONCILIATION) {
            routeTelegramReconciliationImporter.doImport((Collection<RouteTelegramReconciliationDto>) data,
                    importResultBuilder);
        } else if (dataType == DataType.MIGRATION_TRANSSHIPMENT_ACT_UPLOADS) {
            Collection<Status<TransshipmentAct>> statuses =
                    transshipmentActMigrationImporter.doImport((Collection<TransshipmentActMigrationDto>) data);

            processStatuses(statuses, TransshipmentAct::getId, importResultBuilder);
        } else {
            importResultBuilder.withStatus(UploadDocumentEventStatus.SYS_ERROR, null);
            importResultBuilder.addError(filesImporterMessagesBundle.getString("processingSequenceIsNotDefined"), null);
        }

        return importResultBuilder.build();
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

    private <T> void processStatuses(Collection<Status<T>> statuses,
                                     Function<T, UUID> extractId,
                                     UploadResult.CollectionBuilder<UUID> importResultBuilder) {
        statuses.forEach(status -> {
            UUID id = status.getResult()
                    .map(extractId)
                    .orElse(null);
            status.getMessages().forEach(m -> addImportMessage(m, id, importResultBuilder));

            boolean systemErrorExists = isSystemErrorExists(status.getMessages());

            if (systemErrorExists) {
                importResultBuilder.withStatus(UploadDocumentEventStatus.SYS_ERROR, id);
            } else if (status.hasErrors()) {
                importResultBuilder.withStatus(UploadDocumentEventStatus.PROCESSING_ERROR, id);
            } else {
                importResultBuilder.withStatus(UploadDocumentEventStatus.SUCCESS, id);
            }
        });
    }

    private boolean isSystemErrorExists(@NonNull Collection<Status.Message> messages) {
        return messages.stream()
                .map(Status.Message::getMarker)
                .anyMatch("SysError"::equals);
    }
}
