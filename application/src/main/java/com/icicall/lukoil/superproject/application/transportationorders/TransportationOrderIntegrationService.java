package com.icicall.lukoil.superproject.application.transportationorders;

import com.icicall.lukoil.superproject.application.requests.IntegrationRequestHistoryQuery;
import com.icicall.lukoil.superproject.application.requests.IntegrationRequestService;
import com.icicall.lukoil.superproject.common.integration.requests.DataFlow;
import com.icicall.lukoil.superproject.common.web.ExportEntity;
import com.icicall.lukoil.superproject.common.web.requests.RequestHistory;
import com.icicall.lukoil.superproject.common.web.requests.RequestStatus;
import com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderIntegrationRequestSearchCriteria;
import com.icicall.lukoil.superproject.domain.main.transportationorders.ServicePayment;
import com.icicall.lukoil.superproject.domain.main.transportationorders.TransportationOrder;
import com.icicall.lukoil.superproject.domain.main.transportationorders.TransportationOrderIntegrationRequestStatus;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.validation.constraints.NotNull;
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
public class TransportationOrderIntegrationService {

    TransportationOrders transportationOrders;
    IntegrationRequestService integrationRequestService;
    TransportationOrderHasRequestStatusesQuery transportationOrderHasRequestStatusesQuery;
    IntegrationRequestHistoryQuery<TransportationOrder> integrationRequestHistoryQuery;

    @Transactional
    public void exportPaymentAssignment(@NotNull UUID transportationOrderId) {
        integrationRequestService.post(DataFlow.PAYMENT_ASSIGNMENTS,
                new ExportEntity() {
                    @Override
                    public String getEntityId() {
                        return transportationOrderId.toString();
                    }

                    @Override
                    public Instant getEntityIntegrationVersion() {
                        return null;
                    }
                },
                TransportationOrderIntegrationRequestStatus::new);
    }

    @Transactional
    public void exportRouteTelegram(@NotNull UUID transportationOrderId) {
        integrationRequestService.post(DataFlow.ROUTE_TELEGRAMS,
                new ExportEntity() {
                    @Override
                    public String getEntityId() {
                        return transportationOrderId.toString();
                    }

                    @Override
                    public Instant getEntityIntegrationVersion() {
                        return null;
                    }
                },
                TransportationOrderIntegrationRequestStatus::new);
    }

    public Collection<RequestHistory> getPaymentAssignmentRequestHistory(UUID transportationOrderId) {
        Collection<String> positionIds = transportationOrders.get(transportationOrderId)
                .getServices()
                .stream()
                .flatMap(s -> s.getPayments().stream())
                .map(ServicePayment::getId)
                .filter(Objects::nonNull)
                .map(UUID::toString)
                .collect(Collectors.toList());
        return integrationRequestHistoryQuery.perform(
                String.valueOf(transportationOrderId), positionIds, DataFlow.PAYMENT_ASSIGNMENTS);
    }

    public Collection<RequestHistory> getRouteTelegramRequestHistory(UUID transportationOrderId) {
        return integrationRequestHistoryQuery.perform(String.valueOf(transportationOrderId), DataFlow.ROUTE_TELEGRAMS);
    }

    public boolean hasSentRequestStatuses(UUID transportationOrderId, DataFlow dataFlow) {
        TransportationOrderIntegrationRequestSearchCriteria searchCriteria =
                TransportationOrderIntegrationRequestSearchCriteria.builder()
                        .transportationOrderId(transportationOrderId)
                        .dataFlow(dataFlow)
                        .requestStatuses(List.of(RequestStatus.SENT, RequestStatus.ERROR, RequestStatus.SUCCESS))
                        .build();
        return transportationOrderHasRequestStatusesQuery.perform(searchCriteria);
    }
}
