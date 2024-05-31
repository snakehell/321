
package com.icicall.lukoil.superproject.integration.reconciliations;

import com.icicall.lukoil.superproject.application.reconciliations.ReconciliationService;
import com.icicall.lukoil.superproject.domain.main.reconciliations.Reconciliation;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Slf4j
@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ReconciliationExportService {
    ReconciliationService reconciliationService;

    @Transactional
    @Async("reconciliationExportExecutor")
    public void processExport(LocalDate sinceDateLimit, LocalDate reconciliationDate) {
        if (sinceDateLimit != null && reconciliationDate.isBefore(sinceDateLimit)) {
            log.info("Reconciliation disabled till {}", sinceDateLimit);
            return;
        }

        log.info("Try to export Reconciliation on date {}", reconciliationDate);

        boolean alreadyExists = reconciliationService.isExistsOnDate(reconciliationDate);

        if (alreadyExists) {
            log.info("Reconciliation for date {} already exists", reconciliationDate);
            return;
        }

        Reconciliation reconciliation = new Reconciliation();
        reconciliation.setDate(reconciliationDate);

        reconciliation = reconciliationService.save(reconciliation);
        reconciliationService.exportReconciliation(reconciliation.getId());
    }
}
