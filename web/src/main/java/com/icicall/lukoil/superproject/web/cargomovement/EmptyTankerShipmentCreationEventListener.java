package com.icicall.lukoil.superproject.web.cargomovement;

import com.icicall.ideal.portal.spring.core.mailingnotifications.events.MailingNotificationEvent;
import com.icicall.ideal.portal.spring.core.mailingnotifications.processors.MailingNotificationProcessor;
import com.icicall.lukoil.superproject.application.userrestrictions.UserRestrictionsDocumentParams;
import com.icicall.lukoil.superproject.common.shipments.EmptyTankerShipmentCreationEvent;
import com.icicall.lukoil.superproject.common.utils.DateUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import static com.icicall.lukoil.superproject.common.utils.DateUtils.DatePattern.DEFAULT;
import static com.icicall.lukoil.superproject.web.config.RabbitConfig.EMPTY_TANKER_SHIPMENT_CREATION_NOTIFICATION_EVENT_QUEUE;

@Component
@RequiredArgsConstructor
public class EmptyTankerShipmentCreationEventListener {
    private final MailingNotificationProcessor userRestrictionMailingNotificationProcessor;

    @RabbitListener(queues = EMPTY_TANKER_SHIPMENT_CREATION_NOTIFICATION_EVENT_QUEUE)
    public void process(EmptyTankerShipmentCreationEvent event) {
        userRestrictionMailingNotificationProcessor.process(buildEvent(event));
    }

    private MailingNotificationEvent buildEvent(EmptyTankerShipmentCreationEvent event) {
        return new MailingNotificationEvent() {
            @Override
            public String getNotifyType() {
                return event.getNotifyType();
            }

            @Override
            public Map<String, Object> getFtlParameters() {
                Map<String, Object> parameters = new HashMap<>();

                parameters.put("id", event.getId());
                parameters.put("date", DateUtils.getDateFormatter(DEFAULT).format(event.getDate()));
                parameters.put("producerName", event.getProducerName());
                parameters.put("producerId", event.getProducerId());
                parameters.put("productName", event.getProductName());
                parameters.put("destinationPointName", event.getDestinationPointName());
                parameters.put("number", event.getNumber());
                parameters.put("ccd", event.getCcd());
                parameters.put("vehicleNumber", event.getVehicleNumber());
                parameters.put("contract", event.getContract());
                parameters.put("documentParams", Set.of(buildDocumentParams(event)));

                return parameters;
            }

            private UserRestrictionsDocumentParams buildDocumentParams(EmptyTankerShipmentCreationEvent event) {
                return UserRestrictionsDocumentParams.builder()
                        .cargoType(event.getCargoType())
                        .departurePointId(event.getDeparturePointId())
                        .destinationPointId(event.getDestinationPointId())
                        .productId(event.getProductId())
                        .shipmentConditionId(event.getShipmentConditionId())
                        .producerId(event.getProducerId())
                        .build();
            }
        };
    }
}
