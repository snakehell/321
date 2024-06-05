package com.icicall.lukoil.superproject.upload.files.importer;

import com.icicall.ideal.integrator.importer.api.Config;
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
import com.icicall.lukoil.superproject.upload.files.importer.orderremovaldocuments.OrderRemovalDocumentMergeStrategy;
import com.icicall.lukoil.superproject.upload.files.importer.orderremovaldocuments.OrderRemovalDocumentSaveStrategy;
import com.icicall.lukoil.superproject.upload.files.importer.orderremovaldocuments.OrderRemovalDocumentSearchStrategy;
import com.icicall.lukoil.superproject.upload.files.importer.orderremovaldocuments.OrderRemovalDocumentsData;
import com.icicall.lukoil.superproject.upload.files.importer.orderservices.OrderServiceMergeStrategy;
import com.icicall.lukoil.superproject.upload.files.importer.orderservices.OrderServiceSaveStrategy;
import com.icicall.lukoil.superproject.upload.files.importer.orderservices.OrderServicesData;
import com.icicall.lukoil.superproject.upload.files.importer.orderservices.OrderServicesSearchStrategy;
import com.icicall.lukoil.superproject.upload.files.importer.paymentdocuments.PaymentDocumentMergeStrategy;
import com.icicall.lukoil.superproject.upload.files.importer.paymentdocuments.PaymentDocumentSaveStrategy;
import com.icicall.lukoil.superproject.upload.files.importer.paymentdocuments.PaymentDocumentSearchStrategy;
import com.icicall.lukoil.superproject.upload.files.importer.paymentdocuments.PaymentDocumentsData;
import com.icicall.lukoil.superproject.upload.files.importer.routes.RouteMergeStrategy;
import com.icicall.lukoil.superproject.upload.files.importer.routes.RouteSaveStrategy;
import com.icicall.lukoil.superproject.upload.files.importer.routes.RouteSearchStrategy;
import com.icicall.lukoil.superproject.upload.files.importer.routetelegrams.RouteTelegramCorrectionDocumentMergeStrategy;
import com.icicall.lukoil.superproject.upload.files.importer.routetelegrams.RouteTelegramCorrectionDocumentSaveStrategy;
import com.icicall.lukoil.superproject.upload.files.importer.routetelegrams.RouteTelegramCorrectionDocumentSearchStrategy;
import com.icicall.lukoil.superproject.upload.files.importer.routetelegrams.RouteTelegramCorrectionDocumentsData;
import com.icicall.lukoil.superproject.upload.files.importer.routetelegrams.RouteTelegramDocumentMergeStrategy;
import com.icicall.lukoil.superproject.upload.files.importer.routetelegrams.RouteTelegramDocumentSaveStrategy;
import com.icicall.lukoil.superproject.upload.files.importer.routetelegrams.RouteTelegramDocumentSearchStrategy;
import com.icicall.lukoil.superproject.upload.files.importer.routetelegrams.RouteTelegramDocumentsData;
import com.icicall.lukoil.superproject.upload.files.importer.servicepayments.ServicePaymentMergeStrategy;
import com.icicall.lukoil.superproject.upload.files.importer.servicepayments.ServicePaymentSaveStrategy;
import com.icicall.lukoil.superproject.upload.files.importer.servicepayments.ServicePaymentSearchStrategy;
import com.icicall.lukoil.superproject.upload.files.importer.servicepayments.ServicePaymentsData;
import com.icicall.lukoil.superproject.upload.files.importer.shippingdocuments.ShippingDocumentMergeStrategy;
import com.icicall.lukoil.superproject.upload.files.importer.shippingdocuments.ShippingDocumentSearchStrategy;
import com.icicall.lukoil.superproject.upload.files.importer.transshipmentacts.TransshipmentActMergeStrategy;
import com.icicall.lukoil.superproject.upload.files.importer.transshipmentacts.TransshipmentActValidationStrategy;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.Optional;

@Component
@Transactional
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class UploadDocumentsImportConfig {
    ShippingDocumentSearchStrategy shippingDocumentSearchStrategy;
    ShippingDocumentMergeStrategy shippingDocumentMergeStrategy;
    ShippingDocumentService shippingDocumentService;
    RouteSearchStrategy routeSearchStrategy;
    RouteMergeStrategy routeMergeStrategy;
    RouteSaveStrategy routeSaveStrategy;
    OrderServicesSearchStrategy orderServicesSearchStrategy;
    OrderServiceMergeStrategy orderServiceMergeStrategy;
    OrderServiceSaveStrategy orderServiceSaveStrategy;
    ServicePaymentSearchStrategy servicePaymentSearchStrategy;
    ServicePaymentMergeStrategy servicePaymentMergeStrategy;
    ServicePaymentSaveStrategy servicePaymentSaveStrategy;
    PaymentDocumentSearchStrategy paymentDocumentSearchStrategy;
    PaymentDocumentMergeStrategy paymentDocumentMergeStrategy;
    PaymentDocumentSaveStrategy paymentDocumentSaveStrategy;
    RouteTelegramDocumentSearchStrategy routeTelegramDocumentSearchStrategy;
    RouteTelegramDocumentMergeStrategy routeTelegramDocumentMergeStrategy;
    RouteTelegramDocumentSaveStrategy routeTelegramDocumentSaveStrategy;
    RouteTelegramCorrectionDocumentSearchStrategy routeTelegramCorrectionDocumentSearchStrategy;
    RouteTelegramCorrectionDocumentMergeStrategy routeTelegramCorrectionDocumentMergeStrategy;
    RouteTelegramCorrectionDocumentSaveStrategy routeTelegramCorrectionDocumentSaveStrategy;
    OrderRemovalDocumentSearchStrategy orderRemovalDocumentSearchStrategy;
    OrderRemovalDocumentMergeStrategy orderRemovalDocumentMergeStrategy;
    OrderRemovalDocumentSaveStrategy orderRemovalDocumentSaveStrategy;
    TransshipmentActValidationStrategy transshipmentActValidationStrategy;
    TransshipmentActMergeStrategy transshipmentActMergeStrategy;
    TransshipmentActService transshipmentActService;

    public Config<OrderDto, ShippingDocument> shippingDocumentImportConfiguration() {
        return new Config<>((dto, status) -> {},
                shippingDocumentSearchStrategy,
                () -> null,
                shippingDocumentMergeStrategy,
                (entity, status) -> Optional.of(shippingDocumentService.save(entity)));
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
                (dto, status) -> null,
                TransshipmentAct::new,
                transshipmentActMergeStrategy,
                (entity, status) -> Optional.of(transshipmentActService.save(entity)));
    }
}
