package com.icicall.lukoil.superproject.integration.shippingdocuments.paymentassignments;

import com.icicall.lukoil.superproject.application.shippingdocuments.ShippingDocumentIntegrationService;
import com.icicall.lukoil.superproject.application.shippingdocuments.ShippingDocumentsToExportPaymentAssignmentsQuery;
import com.icicall.lukoil.superproject.application.shippingdocuments.shippingdocumentevents.ShippingDocumentEventService;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.ShippingDocument;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.ShippingDocumentEvent;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

import static com.icicall.lukoil.superproject.common.uploads.DataType.TN_PAYMENT_DOCUMENT;
import static com.icicall.lukoil.superproject.common.uploads.ShippingDocumentEventType.INTEGRATION_REQUEST;

@Slf4j
@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PaymentAssignmentExportService {
    ShippingDocumentsToExportPaymentAssignmentsQuery shippingDocumentsToExportPaymentAssignmentsQuery;
    ShippingDocumentIntegrationService integrationService;
    ShippingDocumentEventService shippingDocumentEventService;

    @Transactional
    @Async("paymentAssignmentExportExecutor")
    public void processExport(LocalDate sinceDateLimit, LocalDate tillDateLimit) {
        List<ShippingDocument> shippingDocumentsToExportPaymentAssignments =
                shippingDocumentsToExportPaymentAssignmentsQuery.perform(sinceDateLimit, tillDateLimit);

        log.info("Found {} shipping document(s) to export payment assignments",
                shippingDocumentsToExportPaymentAssignments.size());

        shippingDocumentsToExportPaymentAssignments.forEach(this::exportPaymentAssignment);
    }

    private void exportPaymentAssignment(ShippingDocument shippingDocument) {
        ShippingDocumentEvent event = shippingDocumentEventService.find(
                        shippingDocument.getExternalCode(), TN_PAYMENT_DOCUMENT, INTEGRATION_REQUEST)
                .orElseGet(() -> buildEvent(shippingDocument));

        if (event.getStatus() == ShippingDocumentEvent.EventStatus.ACTIVE) {
            log.error("Shipping document {} (plan batch {}) is already sent as Payment assignment",
                    shippingDocument.getId(),
                    shippingDocument.getPlanBatch().getId());
        } else {
            integrationService.exportPaymentAssignment(shippingDocument.getId());

            event.setStatus(ShippingDocumentEvent.EventStatus.ACTIVE);
            shippingDocumentEventService.save(event);
        }
    }

    private ShippingDocumentEvent buildEvent(ShippingDocument shippingDocument) {
        ShippingDocumentEvent newEvent = new ShippingDocumentEvent();
        newEvent.setExternalCode(shippingDocument.getExternalCode());
        newEvent.setOrderNumber(shippingDocument.getOrderNumber());
        newEvent.setDataType(com.icicall.lukoil.superproject.domain.main.uploads.DataType.TN_PAYMENT_DOCUMENT);
        newEvent.setType(ShippingDocumentEvent.EventType.INTEGRATION_REQUEST);

        return newEvent;
    }
}
