package com.icicall.lukoil.superproject.upload.files.importer.events;

import com.icicall.lukoil.superproject.common.mailings.routetelegramreconciliation.MessageType;
import com.icicall.lukoil.superproject.common.mailings.routetelegramreconciliation.RouteTelegramReconciliationFileUploadFailedData;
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

import java.util.List;
import java.util.Map;

import static com.icicall.lukoil.superproject.common.NotifyTypeConstants.ROUTE_TELEGRAM_RECONCILIATION_FILE_UPLOAD_FAILED;

@Slf4j
@Component
@Transactional
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class RouteTelegramReconciliationImportCompleteEventListener {
    ApplicationEventPublisher eventPublisher;

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void process(UploadDocumentImportCompleteEvent<Map<MessageType, List<String>>> event) {
        log.debug("Process UploadDocumentImportComplete event on transaction commit");

        if (event.isSendNotification() && !CollectionUtils.isEmpty(event.getResults())) {
            RouteTelegramReconciliationFileUploadFailedData notificationEvent =
                    new RouteTelegramReconciliationFileUploadFailedData(
                            ROUTE_TELEGRAM_RECONCILIATION_FILE_UPLOAD_FAILED,
                            event.getFileName(),
                            event.getUploadTimestamp(),
                            event.getCargoType(),
                            event.getResults()
                    );

            eventPublisher.publishEvent(notificationEvent);
        } else {
            log.debug("No upload entities found");
        }
    }
}
