package com.icicall.lukoil.superproject.integration.shippingdocuments.freightcosts;

import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.time.LocalDate;

@Slf4j
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@ConditionalOnProperty(prefix = "icicall.super.integration.schedulers.freight.exporter",
        name = "enabled",
        havingValue = "true")
public class FreightExporterScheduler {
    FreightExportService freightExportService;
    LocalDate sinceDateLimit;
    LocalDate tillDateLimit;

    public FreightExporterScheduler(FreightExportService freightExportService,
                            @Value("${icicall.super.integration.schedulers.freight.exporter.since-date-limit:#{null}}")
                            String sinceDateLimit,
                            @Value("${icicall.super.integration.schedulers.freight.exporter.till-date-limit:#{null}}")
                            String tillDateLimit) {
        this.freightExportService = freightExportService;

        this.sinceDateLimit = parseLocalDate(sinceDateLimit);
        this.tillDateLimit = parseLocalDate(tillDateLimit);
    }

    private static LocalDate parseLocalDate(String str) {
        return StringUtils.hasText(str)
                ? LocalDate.parse(str.strip())
                : null;
    }

    @Scheduled(fixedRateString = "${icicall.super.integration.schedulers.freight.exporter.rate.period}")
    public void doImport() {
        log.info("Try to export freight costs with search params: sinceDateLimit - {}, tillDateLimit - {}",
                sinceDateLimit,
                tillDateLimit);
        freightExportService.processExport(sinceDateLimit, tillDateLimit);
    }
}
