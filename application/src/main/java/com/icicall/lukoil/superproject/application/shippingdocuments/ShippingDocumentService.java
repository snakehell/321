package com.icicall.lukoil.superproject.application.shippingdocuments;

import com.icicall.lukoil.superproject.application.planbatches.PlanBatches;
import com.icicall.lukoil.superproject.application.requests.IntegrationResponseProcessableCheckQuery;
import com.icicall.lukoil.superproject.application.requests.RequestedEntitiesFindQuery;
import com.icicall.lukoil.superproject.common.web.shippingdocuments.ShippingDocumentSearchCriteria;
import com.icicall.lukoil.superproject.domain.main.planbatches.PlanBatch;
import com.icicall.lukoil.superproject.domain.main.requests.IntegrationRequest;
import com.icicall.lukoil.superproject.domain.main.requests.IntegrationRequestResponse;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.ShippingDocument;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ShippingDocumentService {
    RequestedEntitiesFindQuery<ShippingDocument> requestedEntitiesFindQuery;
    IntegrationResponseProcessableCheckQuery<ShippingDocument> integrationResponseProcessableCheckQuery;
    ShippingDocuments shippingDocuments;
    PlanBatches planBatches;

    public Collection<ShippingDocument> getRequestedEntities(@NonNull UUID integrationRequestId) {
        return requestedEntitiesFindQuery.perform(integrationRequestId);
    }

    public Optional<ShippingDocument> findByCode(String code, boolean deleted) {
        ShippingDocumentSearchCriteria searchCriteria = ShippingDocumentSearchCriteria.builder()
                .code(code)
                .deleted(deleted)
                .build();
        return shippingDocuments.find(searchCriteria);
    }

    public Optional<ShippingDocument> find(ShippingDocumentSearchCriteria searchCriteria) {
        return shippingDocuments.find(searchCriteria);
    }

    @Transactional
    public ShippingDocument save(ShippingDocument shippingDocument) {
        ShippingDocument saved = shippingDocuments.add(shippingDocument);

        //TODO: get rid
        if (saved.getPlanBatch() != null && saved.getPlanBatch().getShippingDocument() == null) {
            PlanBatch planBatch = planBatches.get(saved.getPlanBatch().getId());
            planBatch.setShippingDocument(saved);
        }

        return saved;
    }

    @Transactional
    public void updateExternalCode(UUID id, String externalCode) {
        //TODO: check message order
        ShippingDocument shippingDocument = shippingDocuments.get(id);
        if (shippingDocument != null) {
            shippingDocument.setRouteTelegramExternalCode(externalCode);
            shippingDocuments.add(shippingDocument);
        }
    }

    public boolean isIntegrationRequestResponseProcessable(IntegrationRequest integrationRequest,
                                                           IntegrationRequestResponse response) {
        return integrationResponseProcessableCheckQuery.perform(
                integrationRequest, response.getEntityId(), response.getMessageTimestamp());
    }

    public ShippingDocument getShippingDocumentFor(@NonNull String servicePaymentId) {
        return shippingDocuments.findShippingDocumentBy(servicePaymentId)
                .orElseThrow(() -> new NoSuchElementException("Unknown service payment id " + servicePaymentId));
    }
}
