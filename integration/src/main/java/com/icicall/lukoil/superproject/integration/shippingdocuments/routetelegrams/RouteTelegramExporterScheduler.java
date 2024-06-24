package com.icicall.lukoil.superproject.integration.shippingdocuments.routetelegrams;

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
public class RouteTelegramExporterScheduler {
    RouteTelegramExportService routeTelegramExportService;
    LocalDate sinceDateLimit;
    LocalDate tillDateLimit;

    public RouteTelegramExporterScheduler(RouteTelegramExportService routeTelegramExportService,
                      @Value("${icicall.super.integration.schedulers.route-telegram.exporter.since-date-limit:#{null}}")
                      String sinceDateLimit,
                      @Value("${icicall.super.integration.schedulers.route-telegram.exporter.till-date-limit:#{null}}")
                      String tillDateLimit) {
        this.routeTelegramExportService = routeTelegramExportService;
        this.sinceDateLimit = parseLocalDate(sinceDateLimit);
        this.tillDateLimit = parseLocalDate(tillDateLimit);
    }

    private static LocalDate parseLocalDate(String str) {
        return StringUtils.hasText(str)
                ? LocalDate.parse(str.strip())
                : null;
    }

    @Scheduled(cron = "${icicall.super.integration.schedulers.route-telegram.exporter.cron}")
    public void doExport() {
        log.debug("Try to export route telegrams with search params: sinceDateLimit - {}, tillDateLimit - {}",
                sinceDateLimit,
                tillDateLimit);
        routeTelegramExportService.processExport(sinceDateLimit, tillDateLimit);
    }
}
