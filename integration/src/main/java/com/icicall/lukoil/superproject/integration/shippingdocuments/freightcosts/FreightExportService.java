package com.icicall.lukoil.superproject.integration.shippingdocuments.freightcosts;

import com.icicall.lukoil.superproject.application.shippingdocuments.freightcosts.FreightCostService;
import com.icicall.lukoil.superproject.application.shippingdocuments.freightcosts.ShippingDocumentsToExportFreightCostsQuery;
import com.icicall.lukoil.superproject.application.shippingdocuments.shippingdocumentevents.ShippingDocumentEventService;
import com.icicall.lukoil.superproject.common.integration.requests.DataFlow;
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

@Slf4j
@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class FreightExportService {
    ShippingDocumentsToExportFreightCostsQuery shippingDocumentsToExportFreightCostsQuery;
    FreightCostService freightCostService;
    ShippingDocumentEventService shippingDocumentEventService;

    @Transactional
    @Async("freightExportExecutor")
    public void processExport(LocalDate sinceDateLimit, LocalDate tillDateLimit) {
        List<ShippingDocument> shippingDocumentsToExportFreightCosts =
                shippingDocumentsToExportFreightCostsQuery.perform(sinceDateLimit, tillDateLimit);

        log.info("Found {} shipping document(s) to export freight costs", shippingDocumentsToExportFreightCosts.size());

        shippingDocumentsToExportFreightCosts.forEach(this::exportFreightCosts);
    }

    private void exportFreightCosts(ShippingDocument shippingDocument) {
        ShippingDocumentEvent event = shippingDocumentEventService.find(shippingDocument.getExternalCode(),
                        DataFlow.FREIGHT_COSTS)
                .orElseGet(() -> buildEvent(shippingDocument));

        if (event.getStatus() == ShippingDocumentEvent.EventStatus.ACTIVE) {
            log.error("Shipping document {} (plan batch {}) is already sent as Freight costs",
                    shippingDocument.getId(),
                    shippingDocument.getPlanBatch().getId());
        } else {
            freightCostService.calculateFreightCosts(shippingDocument);

            event.setStatus(ShippingDocumentEvent.EventStatus.ACTIVE);
            shippingDocumentEventService.save(event);
        }
    }

    private ShippingDocumentEvent buildEvent(ShippingDocument shippingDocument) {
        ShippingDocumentEvent newEvent = new ShippingDocumentEvent();
        newEvent.setExternalCode(shippingDocument.getExternalCode());
        newEvent.setOrderNumber(shippingDocument.getOrderNumber());
        newEvent.setDataType(com.icicall.lukoil.superproject.domain.main.uploads.DataType.TN_PAYMENT_DOCUMENT);
        newEvent.setDataFlow(com.icicall.lukoil.superproject.domain.main.requests.DataFlow.FREIGHT_COSTS);
        newEvent.setType(ShippingDocumentEvent.EventType.INTEGRATION_REQUEST);

        return newEvent;
    }
}
