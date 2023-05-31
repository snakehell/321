package com.icicall.lukoil.superproject.application.uploads;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.util.List;

/**
 * Обработчик опубликованного события {@link SaveUploadedFileEvent}.
 */
@Component
@RequiredArgsConstructor
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class SaveUploadedFileEventListener {

    UploadDocumentService uploadDocumentService;

    /**
     * Запускает обработку события только в случае успешного завершения транзакции.
     */
    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void processEventOnSuccess(SaveUploadedFileEvent event) {
        log.debug("Process saveUploadedFileEvent event on transaction commit");
        uploadDocumentService.save(List.of(event.getUploadDocumentDto()));
    }
}
