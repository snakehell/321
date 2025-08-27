package com.icicall.lukoil.superproject.mail.uploader.importer;

import com.icicall.lukoil.superproject.application.uploads.UploadDocumentEventsToImportQuery;
import com.icicall.lukoil.superproject.common.uploads.DataType;
import com.icicall.lukoil.superproject.common.uploads.UploadDocumentEventDto;
import com.icicall.lukoil.superproject.upload.files.importer.config.UploadDocumentImportProcessingConfig;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.List;

import static com.icicall.lukoil.superproject.common.uploads.DataType.TN_DOP_MP;
import static com.icicall.lukoil.superproject.common.uploads.DataType.TN_DP_PAY;
import static com.icicall.lukoil.superproject.common.uploads.DataType.TN_MPDOC;
import static com.icicall.lukoil.superproject.common.uploads.DataType.TN_ORDERS;
import static com.icicall.lukoil.superproject.common.uploads.DataType.TN_PAYMENT_DOCUMENT;
import static com.icicall.lukoil.superproject.common.uploads.DataType.TN_REMOV;
import static com.icicall.lukoil.superproject.common.uploads.DataType.TN_REMOV_ZP;
import static com.icicall.lukoil.superproject.common.uploads.DataType.TN_ROUTE_TELEGRAM_RECEIPTS;
import static com.icicall.lukoil.superproject.common.uploads.DataType.TN_ROUTE_TELEGRAM_RECONCILIATION;
import static com.icicall.lukoil.superproject.common.uploads.DataType.TN_SERVICE;
import static com.icicall.lukoil.superproject.common.uploads.DataType.TN_SERVICE_PAYMENTS;
import static com.icicall.lukoil.superproject.common.uploads.DataType.TN_TARIFF_CATALOG;
import static com.icicall.lukoil.superproject.common.uploads.DataType.TN_TARIFF_SECTIONS;

@Slf4j
@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@ConditionalOnProperty(prefix = "icicall.super.mail.integration.schedulers.importer",
        name = "enabled",
        havingValue = "true")
public class MailImporter {
    UploadDocumentEventsToImportQuery uploadDocumentEventsToImportQuery;
    MailImportService mailImportService;

    @Scheduled(fixedDelayString = "${icicall.super.mail.integration.schedulers.importer.rate.period}")
    public void doImport() {
        List<UploadDocumentEventDto> uploadDocumentEvents = uploadDocumentEventsToImportQuery.perform(geDataTypes());

        log.trace("Found {} event(s) to import", uploadDocumentEvents.size());

        UploadDocumentImportProcessingConfig importProcessingConfig =
                UploadDocumentImportProcessingConfig.importReport(true);

        uploadDocumentEvents.forEach(e -> mailImportService.processImport(e, importProcessingConfig));
    }

    private Collection<DataType> geDataTypes() {
        return List.of(TN_ORDERS,
                TN_TARIFF_SECTIONS,
                TN_SERVICE,
                TN_SERVICE_PAYMENTS,
                TN_DOP_MP,
                TN_PAYMENT_DOCUMENT,
                TN_DP_PAY,
                TN_MPDOC,
                TN_REMOV_ZP,
                TN_REMOV,
                TN_TARIFF_CATALOG,
                TN_ROUTE_TELEGRAM_RECEIPTS,
                TN_ROUTE_TELEGRAM_RECONCILIATION);
    }
}
