package com.icicall.lukoil.superproject.integration.reconciliations;

import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.time.LocalDate;

@Slf4j
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ReconciliationExporterScheduler {
    ReconciliationExportService reconciliationExportService;
    LocalDate sinceDateLimit;

    public ReconciliationExporterScheduler(ReconciliationExportService reconciliationExportService,
                   @Value("${icicall.super.integration.schedulers.reconciliation.exporter.since-date-limit:#{null}}")
                   String sinceDateLimit) {
        this.reconciliationExportService = reconciliationExportService;
        this.sinceDateLimit = parseLocalDate(sinceDateLimit);
    }

    private static LocalDate parseLocalDate(String str) {
        return StringUtils.hasText(str)
                ? LocalDate.parse(str.strip())
                : null;
    }

    @Scheduled(cron = "${icicall.super.integration.schedulers.reconciliation.exporter.cron}")
    public void doExport() {
        reconciliationExportService.processExport(sinceDateLimit, LocalDate.now());
    }
}
