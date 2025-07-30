package com.icicall.lukoil.superproject.web.utils;

import com.icicall.lukoil.superproject.application.inventories.InventoryService;
import com.icicall.lukoil.superproject.application.planbatches.PlanBatchService;
import com.icicall.lukoil.superproject.application.shipments.ShipmentService;
import com.icicall.lukoil.superproject.application.shippingdocuments.ShippingDocumentIntegrationService;
import com.icicall.lukoil.superproject.application.transshipmentacts.TransshipmentActService;
import com.icicall.lukoil.superproject.common.web.cargomovement.ReportDataType;
import com.icicall.lukoil.superproject.common.web.requests.RequestHistory;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.Collections;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class RequestHistoryProvider {
    TransshipmentActService transshipmentActService;
    PlanBatchService planBatchService;
    ShippingDocumentIntegrationService shippingDocumentIntegrationService;
    InventoryService inventoryService;
    ShipmentService shipmentService;

    public Collection<RequestHistory> getTransshipmentActRequestHistory(UUID transshipmentActId) {
        return getRequestHistory(transshipmentActId, transshipmentActService::getTransshipmentActRequestHistory);
    }

    public Collection<RequestHistory> getAdditionalDocumentsRequestHistory(UUID transshipmentActId) {
        return getRequestHistory(transshipmentActId, transshipmentActService::getAdditionalDocumentsRequestHistory);
    }

    public Collection<RequestHistory> getTransportEventDatesRequestHistory(UUID id, ReportDataType reportDataType) {
        if (reportDataType == ReportDataType.SHIPMENT) {
            return getRequestHistory(id, shipmentService::getTransportEventDatesRequestHistory);
        } else if (reportDataType == ReportDataType.TRANSSHIPMENT) {
            return getRequestHistory(id, transshipmentActService::getTransportEventDatesRequestHistory);
        }
        return Collections.emptyList();
    }

    public Collection<RequestHistory> getPlanBatchRequestHistory(Integer planBatchId) {
        return getRequestHistory(planBatchId, planBatchService::getPlanBatchRequestHistory);
    }

    public Collection<RequestHistory> getPaymentAssignmentRequestHistory(UUID transportationOrderId) {
        return getRequestHistory(transportationOrderId,
                shippingDocumentIntegrationService::getPaymentAssignmentRequestHistory);
    }

    public Collection<RequestHistory> getRouteTelegramRequestHistory(UUID transportationOrderId) {
        return getRequestHistory(transportationOrderId,
                shippingDocumentIntegrationService::getRouteTelegramRequestHistory);
    }

    public Collection<RequestHistory> getInventoryRequestHistory(UUID inventoryId) {
        return getRequestHistory(inventoryId, inventoryService::getInventoryRequestHistory);
    }

    public Collection<RequestHistory> getFreightCostsRequestHistory(UUID transportationOrderId) {
        return getRequestHistory(transportationOrderId,
                shippingDocumentIntegrationService::getFreightCostsRequestHistory);
    }

    private <I> Collection<RequestHistory> getRequestHistory(I id, Function<I, Collection<RequestHistory>> provider) {
        return Optional.ofNullable(id)
                .map(provider)
                .orElseGet(Collections::emptyList);
    }
}
