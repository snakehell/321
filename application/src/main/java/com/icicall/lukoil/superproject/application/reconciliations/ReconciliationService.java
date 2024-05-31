package com.icicall.lukoil.superproject.application.reconciliations;

import com.icicall.lukoil.superproject.application.requests.IntegrationRequestService;
import com.icicall.lukoil.superproject.application.requests.RequestedEntitiesFindQuery;
import com.icicall.lukoil.superproject.common.integration.reconciliations.ReconciliationActDto;
import com.icicall.lukoil.superproject.common.integration.requests.DataFlow;
import com.icicall.lukoil.superproject.common.web.ExportEntity;
import com.icicall.lukoil.superproject.domain.main.reconciliations.Reconciliation;
import com.icicall.lukoil.superproject.domain.main.reconciliations.ReconciliationIntegrationRequestStatus;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.validation.constraints.NotNull;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ReconciliationService {
    IntegrationRequestService integrationRequestService;
    Reconciliations reconciliations;
    RequestedEntitiesFindQuery<Reconciliation> requestedEntitiesFindQuery;
    ReconciliationPositionsSearchQuery reconciliationPositionsSearchQuery;

    public boolean isExistsOnDate(@NonNull LocalDate date) {
        return reconciliations.isExistsOnDate(date);
    }

    @Transactional
    public Reconciliation save(Reconciliation reconciliation) {
        return reconciliations.add(reconciliation);
    }

    @Transactional
    public void exportReconciliation(@NotNull UUID reconciliationId) {
        integrationRequestService.post(DataFlow.RECONCILIATIONS,
                new ExportEntity() {
                    @Override
                    public String getEntityId() {
                        return reconciliationId.toString();
                    }

                    @Override
                    public Instant getEntityIntegrationVersion() {
                        return null;
                    }
                },
                ReconciliationIntegrationRequestStatus::new);
    }

    public Optional<Reconciliation> getRequestedEntity(@NonNull UUID integrationRequestId) {
        return requestedEntitiesFindQuery.perform(integrationRequestId)
                .stream()
                .findFirst();
    }

    public List<ReconciliationActDto> findReconciliationActsOnDate(@NonNull LocalDate reconciliationDate,
                                                                   @NonNull DataFlow dataFlow) {
        LocalDateTime since = reconciliationDate.minusDays(1)
                .atStartOfDay();
        LocalDateTime till = reconciliationDate.atStartOfDay();

        return reconciliationPositionsSearchQuery.perform(since, till, dataFlow);
    }
}
