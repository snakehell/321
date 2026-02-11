package com.icicall.lukoil.superproject.web.mailings.shippingdocuments;

import com.icicall.ideal.portal.spring.core.mailingnotifications.events.MailingNotificationEvent;
import com.icicall.ideal.portal.spring.core.mailingnotifications.processors.MailingNotificationProcessor;
import com.icicall.lukoil.superproject.application.uploads.UploadDocumentService;
import com.icicall.lukoil.superproject.application.userrestrictions.UserRestrictionsDocumentParams;
import com.icicall.lukoil.superproject.common.mailings.shippingdocuments.ShippingDocumentData;
import com.icicall.lukoil.superproject.web.config.RabbitConfig;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.util.CollectionUtils;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Component
@Transactional
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class ShippingDocumentNotificationEventListener {
    MailingNotificationProcessor producerMailingNotificationProcessor;
    UploadDocumentService uploadDocumentService;

    @RabbitListener(queues = RabbitConfig.SHIPPING_DOCUMENT_NOTIFICATION_EVENT_QUEUE)
    public void processMessage(ShippingDocumentData dto) {
        try {
            if (dto != null) {
                producerMailingNotificationProcessor.process(buildMailingNotificationEvent(dto));
            }
        } catch (Exception e) {
            log.error("Exception while process shipping document notification event", e);
        }
    }

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void processEvent(ShippingDocumentData shippingDocumentData) {
        producerMailingNotificationProcessor.process(buildMailingNotificationEvent(shippingDocumentData));
    }

    private MailingNotificationEvent buildMailingNotificationEvent(ShippingDocumentData shippingDocumentData) {
        return new MailingNotificationEvent() {
            @Override
            public String getNotifyType() {
                return shippingDocumentData.getNotifyType();
            }

            @Override
            public Map<String, Object> getFtlParameters() {
                Map<String, Object> parameters = new HashMap<>();

                parameters.put("producerCode", shippingDocumentData.getPlanBatchProducer());
                parameters.put("documentParams", Set.of(buildDocumentParams(shippingDocumentData)));
                parameters.put("shippingDocumentNumber", shippingDocumentData.getNumber());
                parameters.put("shippingDocumentDate", shippingDocumentData.getDate());
                parameters.put("description", shippingDocumentData.getDescription());

                return parameters;
            }

            private UserRestrictionsDocumentParams buildDocumentParams(ShippingDocumentData shippingDocumentData) {
                return UserRestrictionsDocumentParams.builder()
                        .cargoType(shippingDocumentData.getCargoType())
                        .producerId(shippingDocumentData.getProducerId())
                        .salesPlaceId(shippingDocumentData.getSalesPlaceId())
                        .build();
            }

            @Override
            public Map<String, byte[]> getAttachments() {
                if (CollectionUtils.isEmpty(shippingDocumentData.getFiles())) {
                    return null;
                } else {
                    return shippingDocumentData.getFiles()
                            .stream()
                            .collect(Collectors.toMap(ShippingDocumentData.DocumentText::getName,
                                    d -> uploadDocumentService.getDocumentDtoByHeaderId(d.getDocumentHeaderId())
                                            .getContent()));
                }
            }
        };
    }
}
