package com.icicall.lukoil.superproject.web.cargomovement;

import com.icicall.ideal.portal.spring.core.mailingnotifications.events.MailingNotificationEvent;
import com.icicall.ideal.portal.spring.core.mailingnotifications.processors.MailingNotificationProcessor;
import com.icicall.lukoil.superproject.application.userrestrictions.UserRestrictionsDocumentParams;
import com.icicall.lukoil.superproject.common.shipments.ShipmentDeletionEvent;
import com.icicall.lukoil.superproject.common.shipments.TransshipmentActData;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.web.config.RabbitConfig.SHIPMENT_DELETION_NOTIFICATION_EVENT_QUEUE;

@Component
@RequiredArgsConstructor
public class ShipmentDeletionNotificationEventListener {
    private final MailingNotificationProcessor userRestrictionMailingNotificationProcessor;

    @RabbitListener(queues = SHIPMENT_DELETION_NOTIFICATION_EVENT_QUEUE)
    public void process(ShipmentDeletionEvent event) {
        userRestrictionMailingNotificationProcessor.process(buildEvent(event));
    }

    private MailingNotificationEvent buildEvent(ShipmentDeletionEvent event) {
        return new MailingNotificationEvent() {
            @Override
            public String getNotifyType() {
                return event.getNotifyType();
            }

            @Override
            public Map<String, Object> getFtlParameters() {
                Map<String, Object> parameters = new HashMap<>();

                parameters.put("date", event.getDate());
                parameters.put("producerName", event.getProducerName());
                parameters.put("number", event.getNumber());
                parameters.put("ccd", event.getCcd());
                parameters.put("shipmentCondition", event.getShipmentCondition());
                parameters.put("vehicleNumber", event.getVehicleNumber());
                parameters.put("contract", event.getContract());
                parameters.put("relatedDocuments", event.getRelatedDocuments());
                parameters.put("documentParams", buildDocumentParams(event));

                return parameters;
            }

            private Set<UserRestrictionsDocumentParams> buildDocumentParams(
                    ShipmentDeletionEvent event) {

                return event.getRelatedDocuments()
                        .stream()
                        .map(this::build)
                        .collect(Collectors.toSet());
            }

            private UserRestrictionsDocumentParams build(TransshipmentActData act) {
                return UserRestrictionsDocumentParams.builder()
                        .cargoType(act.getCargoType())
                        .departurePointId(act.getDeparturePointId())
                        .destinationPointId(act.getDestinationPointId())
                        .productId(act.getProductId())
                        .producerId(act.getProducerId())
                        .shipmentConditionId(act.getShipmentConditionId())
                        .build();
            }
        };
    }
}
