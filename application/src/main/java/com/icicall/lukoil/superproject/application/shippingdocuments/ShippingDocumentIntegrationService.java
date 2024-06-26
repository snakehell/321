package com.icicall.lukoil.superproject.application.shippingdocuments;

import com.icicall.lukoil.superproject.application.requests.IntegrationRequestHistoryQuery;
import com.icicall.lukoil.superproject.application.requests.IntegrationRequestService;
import com.icicall.lukoil.superproject.common.integration.requests.DataFlow;
import com.icicall.lukoil.superproject.common.web.ExportEntity;
import com.icicall.lukoil.superproject.common.web.requests.RequestHistory;
import com.icicall.lukoil.superproject.common.web.requests.RequestStatus;
import com.icicall.lukoil.superproject.common.web.shippingdocuments.ShippingDocumentIntegrationRequestSearchCriteria;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.ServicePayment;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.ShippingDocument;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.ShippingDocumentIntegrationRequestStatus;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.validation.constraints.NotNull;
import java.time.Duration;
import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ShippingDocumentIntegrationService {

    ShippingDocuments shippingDocuments;
    IntegrationRequestService integrationRequestService;
    ShippingDocumentHasRequestStatusesQuery shippingDocumentHasRequestStatusesQuery;
    IntegrationRequestHistoryQuery<ShippingDocument> integrationRequestHistoryQuery;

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

    public boolean hasPostedRequestStatus(UUID shippingDocumentId, DataFlow dataFlow) {
        ShippingDocumentIntegrationRequestSearchCriteria searchCriteria =
                ShippingDocumentIntegrationRequestSearchCriteria.builder()
                        .shippingDocumentId(shippingDocumentId)
                        .dataFlow(dataFlow)
                        .requestStatuses(List.of(RequestStatus.POSTED))
                        .build();
        return shippingDocumentHasRequestStatusesQuery.perform(searchCriteria);
    }
}
