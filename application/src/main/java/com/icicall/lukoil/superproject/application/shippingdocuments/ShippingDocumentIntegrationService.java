package com.icicall.lukoil.superproject.application.shippingdocuments;

import com.icicall.lukoil.superproject.application.planbatches.PlanBatchWithSuccessfulFreightCostExportStatusQuery;
import com.icicall.lukoil.superproject.application.requests.IntegrationRequestHistoryQuery;
import com.icicall.lukoil.superproject.application.requests.IntegrationRequestService;
import com.icicall.lukoil.superproject.application.transshipmentacts.PlanBatchReceiptVolumeCalculationQuery;
import com.icicall.lukoil.superproject.common.integration.requests.DataFlow;
import com.icicall.lukoil.superproject.common.utils.RequestStatus;
import com.icicall.lukoil.superproject.common.web.ExportEntity;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchReportDto;
import com.icicall.lukoil.superproject.common.web.requests.RequestHistory;
import com.icicall.lukoil.superproject.common.web.shippingdocuments.ShippingDocumentDto;
import com.icicall.lukoil.superproject.common.web.shippingdocuments.ShippingDocumentIntegrationRequestSearchCriteria;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.ServicePayment;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.ShippingDocument;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.ShippingDocumentIntegrationRequestStatus;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.StringJoiner;
import java.util.UUID;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.common.integration.requests.DataFlow.FREIGHT_COSTS_EXTERNAL_LINKED_DOCUMENTS_REQUEST;
import static com.icicall.lukoil.superproject.common.web.requests.RequestStatus.POSTED;
import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractField;

@Slf4j
@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ShippingDocumentIntegrationService {

    ShippingDocuments shippingDocuments;
    IntegrationRequestService integrationRequestService;
    ShippingDocumentHasRequestStatusesQuery shippingDocumentHasRequestStatusesQuery;
    IntegrationRequestHistoryQuery<ShippingDocument> integrationRequestHistoryQuery;
    PlanBatchReceiptVolumeCalculationQuery planBatchReceiptVolumeCalculationQuery;
    ShippingDocumentFieldHandler shippingDocumentFieldHandler;
    PlanBatchWithSuccessfulFreightCostExportStatusQuery planBatchWithSuccessfulFreightCostExportStatusQuery;

    @Transactional
    public void exportPaymentAssignment(@NotNull UUID shippingDocumentId, Duration delay) {
        integrationRequestService.post(DataFlow.PAYMENT_ASSIGNMENTS,
                new ExportEntity() {
                    @Override
                    public String getEntityId() {
                        return shippingDocumentId.toString();
                    }

                    @Override
                    public Instant getEntityIntegrationVersion() {
                        return null;
                    }
                },
                ShippingDocumentIntegrationRequestStatus::new,
                delay);
    }

    @Transactional
    public void exportPaymentAssignment(@NotNull UUID shippingDocumentId) {
        exportPaymentAssignment(shippingDocumentId, null);
    }

    @Transactional
    public void exportRouteTelegram(@NotNull UUID shippingDocumentId, Duration delay) {
        integrationRequestService.post(DataFlow.ROUTE_TELEGRAMS,
                new ExportEntity() {
                    @Override
                    public String getEntityId() {
                        return shippingDocumentId.toString();
                    }

                    @Override
                    public Instant getEntityIntegrationVersion() {
                        return null;
                    }
                },
                ShippingDocumentIntegrationRequestStatus::new,
                delay);
    }

    @Transactional
    public void exportRouteTelegram(@NotNull UUID shippingDocumentId) {
        exportRouteTelegram(shippingDocumentId, null);
    }

    @Transactional
    public void exportFreightCosts(ShippingDocument shippingDocument, boolean receiptVolumeCalculationEnabled) {
        Optional<BigDecimal> quantityOut;

        if (receiptVolumeCalculationEnabled) {
            quantityOut = planBatchReceiptVolumeCalculationQuery.perform(
                    shippingDocument.getPlanBatch().getId());
        } else {
            quantityOut = shippingDocumentFieldHandler.defineQuantityOut(shippingDocument);
        }

        if (quantityOut.isEmpty()) {
            log.error("Shipping document {} (plan batch {}) have no service quantities",
                    shippingDocument.getId(),
                    shippingDocument.getPlanBatch().getId());
        } else {
            shippingDocument.setClosureQuantity(quantityOut.get());

            shippingDocuments.add(shippingDocument);
            exportFreightCosts(shippingDocument.getId());
        }
    }

    @Transactional
    public void exportFreightCosts(@NotNull UUID shippingDocumentId) {
        integrationRequestService.post(DataFlow.FREIGHT_COSTS,
                new ExportEntity() {
                    @Override
                    public String getEntityId() {
                        return shippingDocumentId.toString();
                    }

                    @Override
                    public Instant getEntityIntegrationVersion() {
                        return null;
                    }
                },
                ShippingDocumentIntegrationRequestStatus::new);
    }

    public Collection<RequestHistory> getPaymentAssignmentRequestHistory(UUID shippingDocumentId) {
        Collection<String> positionIds = shippingDocuments.get(shippingDocumentId)
                .getServices()
                .stream()
                .flatMap(s -> s.getPayments().stream())
                .map(ServicePayment::getId)
                .filter(Objects::nonNull)
                .map(UUID::toString)
                .collect(Collectors.toList());
        return integrationRequestHistoryQuery.perform(
                String.valueOf(shippingDocumentId), positionIds, DataFlow.PAYMENT_ASSIGNMENTS);
    }

    public Collection<RequestHistory> getRouteTelegramRequestHistory(UUID shippingDocumentId) {
        return integrationRequestHistoryQuery.perform(String.valueOf(shippingDocumentId), DataFlow.ROUTE_TELEGRAMS);
    }

    public Collection<RequestHistory> getFreightCostsRequestHistory(UUID shippingDocumentId) {
        Collection<String> positionIds = shippingDocuments.get(shippingDocumentId)
                .getServices()
                .stream()
                .flatMap(s -> s.getPayments().stream())
                .map(ServicePayment::getId)
                .filter(Objects::nonNull)
                .map(UUID::toString)
                .collect(Collectors.toList());
        return integrationRequestHistoryQuery.perform(
                String.valueOf(shippingDocumentId), positionIds, DataFlow.FREIGHT_COSTS);
    }

    public boolean hasPostedRequestStatus(UUID shippingDocumentId, DataFlow dataFlow) {
        ShippingDocumentIntegrationRequestSearchCriteria searchCriteria =
                ShippingDocumentIntegrationRequestSearchCriteria.builder()
                        .shippingDocumentId(shippingDocumentId)
                        .dataFlow(dataFlow)
                        .requestStatuses(List.of(POSTED))
                        .build();
        return shippingDocumentHasRequestStatusesQuery.perform(searchCriteria);
    }

    @Transactional
    public RequestStatus requestFreightCostsLinkedDocuments(@NotNull Collection<PlanBatchReportDto> planBatches) {
        List<Integer> planBatchesIds = planBatches.stream()
                .map(PlanBatchReportDto::getId)
                .collect(Collectors.toList());

        val planBatchIdsForExport = planBatchWithSuccessfulFreightCostExportStatusQuery.perform(planBatchesIds);
        List<UUID> shippingDocumentsIds = new ArrayList<>();
        StringJoiner unsuitablePlanBatchIds = new StringJoiner(", ");

        planBatches.forEach(p -> {
            if (planBatchIdsForExport.contains(p.getId())) {
                val shippingDocumentId = extractField(p.getShippingDocument(), ShippingDocumentDto::getId);
                shippingDocumentsIds.add(shippingDocumentId);
            } else {
                unsuitablePlanBatchIds.add(p.getId().toString());
            }
        });

        val requestStatusBuilder = RequestStatus.builder();

        if (unsuitablePlanBatchIds.length() != 0) {
            requestStatusBuilder.withMessage(
                    "freightCostsExternalLinkedDocumentsRequestWasNotSent", List.of(unsuitablePlanBatchIds.toString()));
        }

        if (!shippingDocumentsIds.isEmpty()) {
            requestLinkedDocuments(shippingDocumentsIds);
        }

        return requestStatusBuilder.success().build();
    }

    @Transactional
    public void requestLinkedDocuments(@NotNull Collection<UUID> shippingDocumentsIds) {
        try {
            val entities = shippingDocumentsIds.stream()
                    .map(entityId ->
                            new ExportEntity() {
                                @Override
                                public String getEntityId() {
                                    return String.valueOf(entityId);
                                }

                                @Override
                                public Instant getEntityIntegrationVersion() {
                                    return null;
                                }
                            }
                    ).collect(Collectors.toList());
            integrationRequestService.post(FREIGHT_COSTS_EXTERNAL_LINKED_DOCUMENTS_REQUEST,
                    entities,
                    ShippingDocumentIntegrationRequestStatus::new);
        } catch (Exception e) {
            log.error("Failed to post integration request of shipping documents with ids = " + shippingDocumentsIds, e);
        }
    }
}
