package com.icicall.lukoil.superproject.mail.importer;

import com.icicall.lukoil.superproject.common.mailings.shippingdocuments.ShippingDocumentFileUploadFailedData;
import com.icicall.lukoil.superproject.mail.config.RabbitConfig;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ShippingDocumentFileUploadFailedNotificationEventListener {
    RabbitTemplate rabbitTemplate;

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void process(ShippingDocumentFileUploadFailedData shippingDocumentFileUploadFailedData) {
        boolean eventPublished = Boolean.TRUE.equals(
                rabbitTemplate.convertSendAndReceiveAsType(
                        RabbitConfig.SHIPPING_DOCUMENT_FILE_UPLOAD_FAILED_NOTIFICATION_EVENT_QUEUE,
                        shippingDocumentFileUploadFailedData,
                        new ParameterizedTypeReference<Boolean>() {}));
    }
}
