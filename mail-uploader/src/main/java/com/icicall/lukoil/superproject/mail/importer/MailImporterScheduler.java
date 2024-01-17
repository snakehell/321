package com.icicall.lukoil.superproject.mail.importer;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@ConditionalOnProperty(prefix = "icicall.super.mail.integration.schedulers.importer",
        name = "enabled",
        havingValue = "true")
public class MailImporterScheduler {
    MailImportService mailImportService;

    @Scheduled(fixedRateString = "${icicall.super.mail.integration.schedulers.importer.rate.period}")
    public void doImport() {
        mailImportService.processImport();
    }
}
