package com.icicall.lukoil.superproject.upload.files.importer;

import com.icicall.lukoil.superproject.application.shippingdocuments.ShippingDocumentService;
import com.icicall.lukoil.superproject.application.transportationorders.TransportationOrderService;
import com.icicall.lukoil.superproject.common.uploads.filescontent.tn.OrderDto;
import com.icicall.lukoil.superproject.common.uploads.filescontent.tn.OrderRemovalDocumentDto;
import com.icicall.lukoil.superproject.common.uploads.filescontent.tn.PaymentAssignmentDocumentDto;
import com.icicall.lukoil.superproject.common.uploads.filescontent.tn.RouteTelegramCorrectionDocumentDto;
import com.icicall.lukoil.superproject.common.uploads.filescontent.tn.RouteTelegramDocumentDto;
import com.icicall.lukoil.superproject.common.uploads.filescontent.tn.ServiceDto;
import com.icicall.lukoil.superproject.common.uploads.filescontent.tn.ServicePaymentDto;
import com.icicall.lukoil.superproject.common.uploads.filescontent.tn.TariffSectionDto;
import com.icicall.lukoil.superproject.domain.main.routes.Route;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.ShippingDocument;
import com.icicall.lukoil.superproject.upload.files.importer.impl.Config;
import com.icicall.lukoil.superproject.upload.files.importer.impl.DtoMergeStrategy;
import com.icicall.lukoil.superproject.upload.files.importer.impl.EntitySaveStrategy;
import com.icicall.lukoil.superproject.upload.files.importer.impl.EntitySearchStrategy;
import com.icicall.lukoil.superproject.upload.files.importer.orderremovaldocuments.OrderRemovalDocumentSearchStrategy;
import com.icicall.lukoil.superproject.upload.files.importer.orderremovaldocuments.OrderRemovalDocumentsData;
import com.icicall.lukoil.superproject.upload.files.importer.orderservices.OrderServicesData;
import com.icicall.lukoil.superproject.upload.files.importer.orderservices.OrderServicesSearchStrategy;
import com.icicall.lukoil.superproject.upload.files.importer.paymentassignmentremovaldocuments.PaymentAssignmentRemovalDocumentSearchStrategy;
import com.icicall.lukoil.superproject.upload.files.importer.paymentassignmentremovaldocuments.PaymentAssignmentRemovalDocumentsData;
import com.icicall.lukoil.superproject.upload.files.importer.paymentdocuments.PaymentCorrectionDocumentSearchStrategy;
import com.icicall.lukoil.superproject.upload.files.importer.paymentdocuments.PaymentCorrectionDocumentsData;
import com.icicall.lukoil.superproject.upload.files.importer.paymentdocuments.PaymentDocumentSearchStrategy;
import com.icicall.lukoil.superproject.upload.files.importer.paymentdocuments.PaymentDocumentsData;
import com.icicall.lukoil.superproject.upload.files.importer.routetelegrams.RouteTelegramCorrectionDocumentSearchStrategy;
import com.icicall.lukoil.superproject.upload.files.importer.routetelegrams.RouteTelegramCorrectionDocumentsData;
import com.icicall.lukoil.superproject.upload.files.importer.routetelegrams.RouteTelegramDocumentSearchStrategy;
import com.icicall.lukoil.superproject.upload.files.importer.routetelegrams.RouteTelegramDocumentsData;
import com.icicall.lukoil.superproject.upload.files.importer.servicepayments.ServicePaymentSearchStrategy;
import com.icicall.lukoil.superproject.upload.files.importer.servicepayments.ServicePaymentsData;
import com.icicall.lukoil.superproject.upload.files.importer.shippingdocuments.ShippingDocumentSearchStrategy;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.ResourceBundle;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ShippingDocumentsImportConfig {
    ResourceBundle filesImporterMessagesBundle;
    ShippingDocumentService shippingDocumentService;
    TransportationOrderService transportationOrderService;
    DtoMergeStrategy<OrderDto, ShippingDocument> shippingDocumentMergeStrategy;
    EntitySearchStrategy<Collection<TariffSectionDto>, Route> routeSearchStrategy;
    DtoMergeStrategy<Collection<TariffSectionDto>, Route> routeMergeStrategy;
    EntitySaveStrategy<Route> routeSaveStrategy;
    DtoMergeStrategy<Collection<ServiceDto>, OrderServicesData> orderServiceMergeStrategy;
    EntitySaveStrategy<OrderServicesData> orderServiceSaveStrategy;
    DtoMergeStrategy<Collection<ServicePaymentDto>, ServicePaymentsData> servicePaymentMergeStrategy;
    EntitySaveStrategy<ServicePaymentsData> servicePaymentSaveStrategy;
    DtoMergeStrategy<Collection<PaymentAssignmentDocumentDto>, PaymentDocumentsData> paymentDocumentMergeStrategy;
    EntitySaveStrategy<PaymentDocumentsData> paymentDocumentSaveStrategy;
    DtoMergeStrategy<Collection<PaymentAssignmentDocumentDto>, PaymentCorrectionDocumentsData>
            paymentCorrectionDocumentMergeStrategy;
    EntitySaveStrategy<PaymentCorrectionDocumentsData> paymentCorrectionDocumentSaveStrategy;
    DtoMergeStrategy<Collection<RouteTelegramDocumentDto>, RouteTelegramDocumentsData>
            routeTelegramDocumentMergeStrategy;
    EntitySaveStrategy<RouteTelegramDocumentsData> routeTelegramDocumentSaveStrategy;
    DtoMergeStrategy<Collection<RouteTelegramCorrectionDocumentDto>, RouteTelegramCorrectionDocumentsData>
            routeTelegramCorrectionDocumentMergeStrategy;
    EntitySaveStrategy<RouteTelegramCorrectionDocumentsData> routeTelegramCorrectionDocumentSaveStrategy;
    DtoMergeStrategy<Collection<OrderRemovalDocumentDto>, PaymentAssignmentRemovalDocumentsData>
            paymentAssignmentRemovalDocumentMergeStrategy;
    EntitySaveStrategy<PaymentAssignmentRemovalDocumentsData> paymentAssignmentRemovalDocumentSaveStrategy;
    DtoMergeStrategy<Collection<OrderRemovalDocumentDto>, OrderRemovalDocumentsData> orderRemovalDocumentMergeStrategy;
    EntitySaveStrategy<OrderRemovalDocumentsData> orderRemovalDocumentSaveStrategy;

    public Config<OrderDto, ShippingDocument> shippingDocumentImportConfiguration(boolean deletedEntity) {
        return new Config<>((dto, status) -> {},
                new ShippingDocumentSearchStrategy(filesImporterMessagesBundle,
                        shippingDocumentService,
                        transportationOrderService,
                        deletedEntity),
                () -> null,
                shippingDocumentMergeStrategy,
                (entity, status) -> shippingDocumentService.save(entity));
    }

    public Config<Collection<TariffSectionDto>, Route> routeSectionImportConfiguration(boolean deletedEntity) {
        return new Config<>((dto, status) -> {},
                routeSearchStrategy,
                () -> null,
                routeMergeStrategy,
                routeSaveStrategy);
    }

    public Config<Collection<ServiceDto>, OrderServicesData> orderServiceImportConfiguration(boolean deletedEntity) {
        return new Config<>((dto, status) -> {},
                new OrderServicesSearchStrategy(filesImporterMessagesBundle, shippingDocumentService, deletedEntity),
                () -> null,
                orderServiceMergeStrategy,
                orderServiceSaveStrategy);
    }

    public Config<Collection<ServicePaymentDto>, ServicePaymentsData> servicePaymentImportConfiguration(
            boolean deletedEntity) {
        return new Config<>((dto, status) -> {},
                new ServicePaymentSearchStrategy(filesImporterMessagesBundle, shippingDocumentService, deletedEntity),
                () -> null,
                servicePaymentMergeStrategy,
                servicePaymentSaveStrategy);
    }

    public Config<Collection<PaymentAssignmentDocumentDto>, PaymentDocumentsData> paymentDocumentImportConfiguration(
            boolean deletedEntity) {
        return new Config<>((dto, status) -> {},
                new PaymentDocumentSearchStrategy(filesImporterMessagesBundle, shippingDocumentService, deletedEntity),
                () -> null,
                paymentDocumentMergeStrategy,
                paymentDocumentSaveStrategy);
    }

    public Config<Collection<PaymentAssignmentDocumentDto>, PaymentCorrectionDocumentsData>
            paymentCorrectionDocumentImportConfiguration(boolean deletedEntity) {
        return new Config<>((dto, status) -> {},
                new PaymentCorrectionDocumentSearchStrategy(filesImporterMessagesBundle,
                        shippingDocumentService,
                        deletedEntity),
                () -> null,
                paymentCorrectionDocumentMergeStrategy,
                paymentCorrectionDocumentSaveStrategy);
    }

    public Config<Collection<RouteTelegramDocumentDto>, RouteTelegramDocumentsData>
            routeTelegramDocumentImportConfiguration(boolean deletedEntity) {
        return new Config<>((dto, status) -> {},
                new RouteTelegramDocumentSearchStrategy(filesImporterMessagesBundle,
                        shippingDocumentService,
                        deletedEntity),
                () -> null,
                routeTelegramDocumentMergeStrategy,
                routeTelegramDocumentSaveStrategy);
    }

    public Config<Collection<RouteTelegramCorrectionDocumentDto>, RouteTelegramCorrectionDocumentsData>
            routeTelegramCoerrectionDocumentImportConfiguration(boolean deletedEntity) {
        return new Config<>((dto, status) -> {},
                new RouteTelegramCorrectionDocumentSearchStrategy(filesImporterMessagesBundle,
                        shippingDocumentService,
                        deletedEntity),
                () -> null,
                routeTelegramCorrectionDocumentMergeStrategy,
                routeTelegramCorrectionDocumentSaveStrategy);
    }

    public Config<Collection<OrderRemovalDocumentDto>, PaymentAssignmentRemovalDocumentsData>
            paymentAssignmentRemovalDocumentImportConfiguration(boolean deletedEntity) {
        return new Config<>((dto, status) -> {},
                new PaymentAssignmentRemovalDocumentSearchStrategy(filesImporterMessagesBundle,
                        shippingDocumentService,
                        deletedEntity),
                () -> null,
                paymentAssignmentRemovalDocumentMergeStrategy,
                paymentAssignmentRemovalDocumentSaveStrategy);
    }

    public Config<Collection<OrderRemovalDocumentDto>, OrderRemovalDocumentsData>
            orderRemovalDocumentImportConfiguration(boolean deletedEntity) {
        return new Config<>((dto, status) -> {},
                new OrderRemovalDocumentSearchStrategy(filesImporterMessagesBundle,
                        shippingDocumentService,
                        deletedEntity),
                () -> null,
                orderRemovalDocumentMergeStrategy,
                orderRemovalDocumentSaveStrategy);
    }
}
