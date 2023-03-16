package com.icicall.lukoil.superproject.integration.notifications;

import com.icicall.lukoil.superproject.integration.utils.RpcSender;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * Обработчик опубликованного события {@link DocumentStatusTransferQueueEvent}.
 */
@Component
@RequiredArgsConstructor
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class StatusTransferQueueEventListener {

    RpcSender sender;

    /**
     * Запускает обработку события только в случае успешного завершения транзакции.
     *
     * @param event  событие e-mail рассылки.
     */
    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void processEventOnSuccess(DocumentStatusTransferQueueEvent event) {
        log.debug("Process statusTransferQueue event on transaction commit");
        sender.send(event.getQueueName(), event.getTransferDto());
    }
}
