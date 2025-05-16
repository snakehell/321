package com.icicall.lukoil.superproject.mail.uploader.importer;

import com.icicall.lukoil.superproject.common.mailings.shippingdocuments.ShippingDocumentData;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import static com.icicall.lukoil.superproject.mail.uploader.config.RabbitConfig.SHIPPING_DOCUMENT_NOTIFICATION_EVENT_QUEUE;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ShippingDocumentNotificationEventListener {
    RabbitTemplate rabbitTemplate;

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void process(ShippingDocumentData shippingDocumentData) {
        rabbitTemplate.convertAndSend(SHIPPING_DOCUMENT_NOTIFICATION_EVENT_QUEUE, shippingDocumentData);
    }
}
