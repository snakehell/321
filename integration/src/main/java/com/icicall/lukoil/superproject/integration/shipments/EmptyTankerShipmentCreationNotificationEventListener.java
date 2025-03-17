package com.icicall.lukoil.superproject.integration.shipments;

import com.icicall.lukoil.superproject.common.shipments.EmptyTankerShipmentCreationEvent;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import static com.icicall.lukoil.superproject.integration.config.RabbitConfig.EMPTY_TANKER_SHIPMENT_CREATION_NOTIFICATION_EVENT_QUEUE;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class EmptyTankerShipmentCreationNotificationEventListener {
    RabbitTemplate rabbitTemplate;

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void process(EmptyTankerShipmentCreationEvent event) {
        boolean eventPublished = Boolean.TRUE.equals(
                rabbitTemplate.convertSendAndReceiveAsType(EMPTY_TANKER_SHIPMENT_CREATION_NOTIFICATION_EVENT_QUEUE,
                        event,
                        new ParameterizedTypeReference<Boolean>() {}));
    }
}
