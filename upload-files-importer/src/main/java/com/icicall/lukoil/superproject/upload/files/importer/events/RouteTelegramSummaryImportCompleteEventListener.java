package com.icicall.lukoil.superproject.upload.files.importer.events;

import com.icicall.lukoil.superproject.application.uploads.UploadDocumentNotificationService;
import com.icicall.lukoil.superproject.common.mailings.routetelegramsummary.MessageType;
import com.icicall.lukoil.superproject.common.mailings.routetelegramsummary.RouteTelegramReceiptsFileUploadFailedData;
import com.icicall.lukoil.superproject.common.mailings.routetelegramsummary.RouteTelegramReconciliationFileUploadFailedData;
import com.icicall.lukoil.superproject.common.uploads.DataType;
import com.icicall.lukoil.superproject.common.uploads.UploadDocumentNotificationDto;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static com.icicall.lukoil.superproject.common.NotifyTypeConstants.ROUTE_TELEGRAM_RECEIPTS_FILE_UPLOAD_FAILED;
import static com.icicall.lukoil.superproject.common.NotifyTypeConstants.ROUTE_TELEGRAM_RECONCILIATION_FILE_UPLOAD_FAILED;

@Slf4j
@Component
@Transactional
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class RouteTelegramSummaryImportCompleteEventListener {
    ApplicationEventPublisher eventPublisher;
    UploadDocumentNotificationService uploadDocumentNotificationService;

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void process(UploadDocumentImportCompleteEvent<Map<MessageType, List<String>>> event) {
        log.debug("Process UploadDocumentImportCompleteEvent event on transaction commit");

        if (event.isSendNotification() && !CollectionUtils.isEmpty(event.getResults())) {
            String notifyType = null;

            if (event.getDataType() == DataType.TN_ROUTE_TELEGRAM_RECONCILIATION) {
                notifyType = ROUTE_TELEGRAM_RECONCILIATION_FILE_UPLOAD_FAILED;

                eventPublisher.publishEvent(new RouteTelegramReconciliationFileUploadFailedData(
                        notifyType,
                        event.getFileName(),
                        event.getUploadTimestamp(),
                        event.getCargoType(),
                        event.getResults()
                ));
            }

            if (event.getDataType() == DataType.TN_ROUTE_TELEGRAM_RECEIPTS) {
                notifyType = ROUTE_TELEGRAM_RECEIPTS_FILE_UPLOAD_FAILED;

                eventPublisher.publishEvent(new RouteTelegramReceiptsFileUploadFailedData(
                        notifyType,
                        event.getFileName(),
                        event.getUploadTimestamp(),
                        event.getResults()
                ));
            }

            if (StringUtils.hasText(notifyType)) {
                uploadDocumentNotificationService.save(UploadDocumentNotificationDto.builder()
                        .uploadDocumentEventId(event.getUploadDocumentEventId())
                        .timestamp(LocalDateTime.now())
                        .notifyType(notifyType)
                        .details(event.getResults())
                        .build());
            }
        } else {
            log.debug("No route telegram summary upload results found");
        }
    }
}
