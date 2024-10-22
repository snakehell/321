package com.icicall.lukoil.superproject.upload.files.importer;

import com.icicall.lukoil.superproject.application.shippingdocuments.ShippingDocumentService;
import com.icicall.lukoil.superproject.application.transshipmentacts.TransshipmentActService;
import com.icicall.lukoil.superproject.common.uploads.filescontent.tn.OrderDto;
import com.icicall.lukoil.superproject.common.uploads.filescontent.tn.OrderRemovalDocumentDto;
import com.icicall.lukoil.superproject.common.uploads.filescontent.tn.PaymentAssignmentDocumentDto;
import com.icicall.lukoil.superproject.common.uploads.filescontent.tn.RouteTelegramCorrectionDocumentDto;
import com.icicall.lukoil.superproject.common.uploads.filescontent.tn.RouteTelegramDocumentDto;
import com.icicall.lukoil.superproject.common.uploads.filescontent.tn.RouteTelegramReceiptDto;
import com.icicall.lukoil.superproject.common.uploads.filescontent.tn.ServiceDto;
import com.icicall.lukoil.superproject.common.uploads.filescontent.tn.ServicePaymentDto;
import com.icicall.lukoil.superproject.common.uploads.filescontent.tn.TariffSectionDto;
import com.icicall.lukoil.superproject.domain.main.routes.Route;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.ShippingDocument;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentAct;
import com.icicall.lukoil.superproject.upload.files.importer.impl.Config;
import com.icicall.lukoil.superproject.upload.files.importer.impl.DtoMergeStrategy;
import com.icicall.lukoil.superproject.upload.files.importer.impl.DtoValidationStrategy;
import com.icicall.lukoil.superproject.upload.files.importer.impl.EntitySaveStrategy;
import com.icicall.lukoil.superproject.upload.files.importer.impl.EntitySearchStrategy;
import com.icicall.lukoil.superproject.upload.files.importer.orderremovaldocuments.OrderRemovalDocumentsData;
import com.icicall.lukoil.superproject.upload.files.importer.orderservices.OrderServicesData;
import com.icicall.lukoil.superproject.upload.files.importer.paymentassignmentremovaldocuments.PaymentAssignmentRemovalDocumentsData;
import com.icicall.lukoil.superproject.upload.files.importer.paymentdocuments.PaymentDocumentsData;
import com.icicall.lukoil.superproject.upload.files.importer.routetelegrams.RouteTelegramCorrectionDocumentsData;
import com.icicall.lukoil.superproject.upload.files.importer.routetelegrams.RouteTelegramDocumentsData;
import com.icicall.lukoil.superproject.upload.files.importer.servicepayments.ServicePaymentsData;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;

@Component
@Transactional
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class UploadDocumentsImportConfig {
    EntitySearchStrategy<OrderDto, ShippingDocument> shippingDocumentSearchStrategy;
    DtoMergeStrategy<OrderDto, ShippingDocument> shippingDocumentMergeStrategy;
    ShippingDocumentService shippingDocumentService;
    EntitySearchStrategy<Collection<TariffSectionDto>, Route> routeSearchStrategy;
    DtoMergeStrategy<Collection<TariffSectionDto>, Route> routeMergeStrategy;
    EntitySaveStrategy<Route> routeSaveStrategy;
    EntitySearchStrategy<Collection<ServiceDto>, OrderServicesData> orderServicesSearchStrategy;
    DtoMergeStrategy<Collection<ServiceDto>, OrderServicesData> orderServiceMergeStrategy;
    EntitySaveStrategy<OrderServicesData> orderServiceSaveStrategy;
    EntitySearchStrategy<Collection<ServicePaymentDto>, ServicePaymentsData> servicePaymentSearchStrategy;
    DtoMergeStrategy<Collection<ServicePaymentDto>, ServicePaymentsData> servicePaymentMergeStrategy;
    EntitySaveStrategy<ServicePaymentsData> servicePaymentSaveStrategy;
    EntitySearchStrategy<Collection<PaymentAssignmentDocumentDto>, PaymentDocumentsData> paymentDocumentSearchStrategy;
    DtoMergeStrategy<Collection<PaymentAssignmentDocumentDto>, PaymentDocumentsData> paymentDocumentMergeStrategy;
    EntitySaveStrategy<PaymentDocumentsData> paymentDocumentSaveStrategy;
    EntitySearchStrategy<Collection<RouteTelegramDocumentDto>, RouteTelegramDocumentsData>
            routeTelegramDocumentSearchStrategy;
    DtoMergeStrategy<Collection<RouteTelegramDocumentDto>, RouteTelegramDocumentsData>
            routeTelegramDocumentMergeStrategy;
    EntitySaveStrategy<RouteTelegramDocumentsData> routeTelegramDocumentSaveStrategy;
    EntitySearchStrategy<Collection<RouteTelegramCorrectionDocumentDto>, RouteTelegramCorrectionDocumentsData>
            routeTelegramCorrectionDocumentSearchStrategy;
    DtoMergeStrategy<Collection<RouteTelegramCorrectionDocumentDto>, RouteTelegramCorrectionDocumentsData>
            routeTelegramCorrectionDocumentMergeStrategy;
    EntitySaveStrategy<RouteTelegramCorrectionDocumentsData> routeTelegramCorrectionDocumentSaveStrategy;
    EntitySearchStrategy<Collection<OrderRemovalDocumentDto>, PaymentAssignmentRemovalDocumentsData>
            paymentAssignmentRemovalDocumentSearchStrategy;
    DtoMergeStrategy<Collection<OrderRemovalDocumentDto>, PaymentAssignmentRemovalDocumentsData>
            paymentAssignmentRemovalDocumentMergeStrategy;
    EntitySaveStrategy<PaymentAssignmentRemovalDocumentsData> paymentAssignmentRemovalDocumentSaveStrategy;
    EntitySearchStrategy<Collection<OrderRemovalDocumentDto>, OrderRemovalDocumentsData>
            orderRemovalDocumentSearchStrategy;
    DtoMergeStrategy<Collection<OrderRemovalDocumentDto>, OrderRemovalDocumentsData> orderRemovalDocumentMergeStrategy;
    EntitySaveStrategy<OrderRemovalDocumentsData> orderRemovalDocumentSaveStrategy;
    DtoValidationStrategy<RouteTelegramReceiptDto> transshipmentActValidationStrategy;
    EntitySearchStrategy<RouteTelegramReceiptDto, TransshipmentAct> transshipmentActSearchStrategy;
    DtoMergeStrategy<RouteTelegramReceiptDto, TransshipmentAct> transshipmentActMergeStrategy;
    TransshipmentActService transshipmentActService;

    public Config<OrderDto, ShippingDocument> shippingDocumentImportConfiguration() {
        return new Config<>((dto, status) -> {},
                shippingDocumentSearchStrategy,
                () -> null,
                shippingDocumentMergeStrategy,
                (entity, status) -> shippingDocumentService.save(entity));
    }

    public Config<Collection<TariffSectionDto>, Route> routeSectionImportConfiguration() {
        return new Config<>((dto, status) -> {},
                routeSearchStrategy,
                () -> null,
                routeMergeStrategy,
                routeSaveStrategy);
    }

    public Config<Collection<ServiceDto>, OrderServicesData> orderServiceImportConfiguration() {
        return new Config<>((dto, status) -> {},
                orderServicesSearchStrategy,
                () -> null,
                orderServiceMergeStrategy,
                orderServiceSaveStrategy);
    }

    public Config<Collection<ServicePaymentDto>, ServicePaymentsData> servicePaymentImportConfiguration() {
        return new Config<>((dto, status) -> {},
                servicePaymentSearchStrategy,
                () -> null,
                servicePaymentMergeStrategy,
                servicePaymentSaveStrategy);
    }

    public Config<Collection<PaymentAssignmentDocumentDto>, PaymentDocumentsData> paymentDocumentImportConfiguration() {
        return new Config<>((dto, status) -> {},
                paymentDocumentSearchStrategy,
                () -> null,
                paymentDocumentMergeStrategy,
                paymentDocumentSaveStrategy);
    }

    public Config<Collection<RouteTelegramDocumentDto>, RouteTelegramDocumentsData>
            routeTelegramDocumentImportConfiguration() {
        return new Config<>((dto, status) -> {},
                routeTelegramDocumentSearchStrategy,
                () -> null,
                routeTelegramDocumentMergeStrategy,
                routeTelegramDocumentSaveStrategy);
    }

    public Config<Collection<RouteTelegramCorrectionDocumentDto>, RouteTelegramCorrectionDocumentsData>
            routeTelegramCoerrectionDocumentImportConfiguration() {
        return new Config<>((dto, status) -> {},
                routeTelegramCorrectionDocumentSearchStrategy,
                () -> null,
                routeTelegramCorrectionDocumentMergeStrategy,
                routeTelegramCorrectionDocumentSaveStrategy);
    }

    public Config<Collection<OrderRemovalDocumentDto>, PaymentAssignmentRemovalDocumentsData>
            paymentAssignmentRemovalDocumentImportConfiguration() {
        return new Config<>((dto, status) -> {},
                paymentAssignmentRemovalDocumentSearchStrategy,
                () -> null,
                paymentAssignmentRemovalDocumentMergeStrategy,
                paymentAssignmentRemovalDocumentSaveStrategy);
    }

    public Config<Collection<OrderRemovalDocumentDto>, OrderRemovalDocumentsData>
            orderRemovalDocumentImportConfiguration() {
        return new Config<>((dto, status) -> {},
                orderRemovalDocumentSearchStrategy,
                () -> null,
                orderRemovalDocumentMergeStrategy,
                orderRemovalDocumentSaveStrategy);
    }

    public Config<RouteTelegramReceiptDto, TransshipmentAct> tnTransshipmentActImportConfiguration() {
        return new Config<>(transshipmentActValidationStrategy,
                transshipmentActSearchStrategy,
                TransshipmentAct::new,
                transshipmentActMergeStrategy,
                (entity, status) -> transshipmentActService.save(entity));
    }
}
