package com.icicall.lukoil.superproject.mail.importer;

import com.icicall.lukoil.superproject.application.uploads.UploadDocumentEventsToImportQuery;
import com.icicall.lukoil.superproject.common.uploads.DataType;
import com.icicall.lukoil.superproject.common.uploads.UploadDocumentEventDto;
import com.icicall.lukoil.superproject.upload.files.importer.UploadDocumentImporter;
import com.icicall.lukoil.superproject.upload.files.importer.config.UploadDocumentImportProcessingConfig;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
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
public class MailImportService {
    UploadDocumentEventsToImportQuery uploadDocumentEventsToImportQuery;
    UploadDocumentImporter importer;

    @Async("mailImporterExecutor")
    public void processImport() {
        List<UploadDocumentEventDto> uploadDocumentEvents = uploadDocumentEventsToImportQuery.perform(geDataTypes());

        log.trace("Found {} event(s) to import", uploadDocumentEvents.size());
        UploadDocumentImportProcessingConfig importProcessingConfig =
                UploadDocumentImportProcessingConfig.importReport();

        uploadDocumentEvents.forEach(e -> importer.reimportData(e, importProcessingConfig));
    }

    private Collection<DataType> geDataTypes() {
        return List.of(TN_ORDERS,
                TN_TARIFF_SECTIONS,
                TN_SERVICE,
                TN_SERVICE_PAYMENTS,
                TN_PAYMENT_DOCUMENT,
                TN_DP_PAY,
                TN_MPDOC,
                TN_DOP_MP,
                TN_REMOV_ZP,
                TN_REMOV,
                TN_TARIFF_CATALOG,
                TN_ROUTE_TELEGRAM_RECEIPTS,
                TN_ROUTE_TELEGRAM_RECONCILIATION);
    }
}
