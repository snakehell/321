package com.icicall.lukoil.superproject.integration.shippingdocuments.freightcosts;

import com.icicall.lukoil.superproject.application.shippingdocuments.ShippingDocumentFieldHandler;
import com.icicall.lukoil.superproject.application.shippingdocuments.ShippingDocumentIntegrationService;
import com.icicall.lukoil.superproject.application.shippingdocuments.ShippingDocuments;
import com.icicall.lukoil.superproject.application.shippingdocuments.freightcosts.ShippingDocumentsToExportFreightCostsQuery;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.ShippingDocument;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Slf4j
@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class FreightExportService {
    ShippingDocumentsToExportFreightCostsQuery shippingDocumentsToExportFreightCostsQuery;
    ShippingDocumentIntegrationService integrationService;
    ShippingDocumentFieldHandler shippingDocumentFieldHandler;
    ShippingDocuments shippingDocuments;

    @Transactional
    @Async("freightExportExecutor")
    public void processExport(LocalDate sinceDateLimit, LocalDate tillDateLimit) {
        List<ShippingDocument> shippingDocumentsToExportFreightCosts =
                shippingDocumentsToExportFreightCostsQuery.perform(sinceDateLimit, tillDateLimit);

        log.info("Found {} shipping document(s) to export freight costs", shippingDocumentsToExportFreightCosts.size());

        shippingDocumentsToExportFreightCosts.forEach(this::exportFreightCosts);
    }

    private void exportFreightCosts(ShippingDocument shippingDocument) {
        Optional<BigDecimal> quantityOut = shippingDocumentFieldHandler.defineQuantityOut(shippingDocument);

        if (quantityOut.isEmpty()) {
            log.error("Shipping document {} (plan batch {}) have no service quantities",
                    shippingDocument.getId(),
                    shippingDocument.getPlanBatch().getId());
        } else {
            shippingDocument.setClosureQuantity(quantityOut.get());

            shippingDocuments.add(shippingDocument);
            integrationService.exportFreightCosts(shippingDocument.getId());
        }
    }
}
