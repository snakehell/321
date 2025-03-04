package com.icicall.lukoil.superproject.integration.shipments;

import com.icicall.lukoil.superproject.common.shipments.ShipmentDeletionEvent;
import com.icicall.lukoil.superproject.integration.config.RabbitConfig;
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
public class ShipmentDeletionNotificationEventListener {
    RabbitTemplate rabbitTemplate;

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void process(ShipmentDeletionEvent shipmentDeletionEvent) {
        boolean eventPublished = Boolean.TRUE.equals(
                rabbitTemplate.convertSendAndReceiveAsType(RabbitConfig.SHIPMENT_DELETION_NOTIFICATION_EVENT_QUEUE,
                        shipmentDeletionEvent,
                        new ParameterizedTypeReference<Boolean>() {}));
    }
}
