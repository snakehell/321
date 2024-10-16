package com.icicall.lukoil.superproject.web.mailings.shippingdocuments;

import com.icicall.ideal.portal.spring.core.mailingnotifications.processors.MailingNotificationProcessor;
import com.icicall.lukoil.superproject.common.mailings.shippingdocuments.ShippingDocumentFileUploadFailedData;
import com.icicall.lukoil.superproject.web.config.RabbitConfig;
import com.icicall.lukoil.superproject.web.mailings.CustomSubjectMailingNotificationEvent;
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

import java.util.HashMap;
import java.util.Map;

@Component
@Transactional
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class ShippingDocumentFileUploadFailedNotificationEventListener {
    MailingNotificationProcessor customSubjectMailingNotificationProcessor;

    @RabbitListener(queues = RabbitConfig.SHIPPING_DOCUMENT_FILE_UPLOAD_FAILED_NOTIFICATION_EVENT_QUEUE)
    public boolean processMessage(ShippingDocumentFileUploadFailedData shippingDocumentFileUploadFailedData) {
        try {
            if (shippingDocumentFileUploadFailedData != null) {
                customSubjectMailingNotificationProcessor.process(
                        buildMailingNotificationEvent(shippingDocumentFileUploadFailedData));
            }
            return true;
        } catch (Exception e) {
            log.error("Exception while process shipping document file upload failed notification event", e);
            return false;
        }
    }

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void processEvent(ShippingDocumentFileUploadFailedData shippingDocumentFileUploadFailedData) {
        customSubjectMailingNotificationProcessor.process(
                buildMailingNotificationEvent(shippingDocumentFileUploadFailedData));
    }

    private CustomSubjectMailingNotificationEvent buildMailingNotificationEvent(
            ShippingDocumentFileUploadFailedData shippingDocumentFileUploadFailedData) {
        return new CustomSubjectMailingNotificationEvent() {
            @Override
            public String getNotifyType() {
                return shippingDocumentFileUploadFailedData.getNotifyType();
            }

            @Override
            public Map<String, Object> getFtlParameters() {
                Map<String, Object> parameters = new HashMap<>();

                parameters.put("fileName", shippingDocumentFileUploadFailedData.getFileName());
                parameters.put("uploadDateTime", shippingDocumentFileUploadFailedData.getUploadDateTime());
                parameters.put("messages", shippingDocumentFileUploadFailedData.getMessages());

                return parameters;
            }

            @Override
            public String customizeSubject(String subject) {
                return subject + " " + shippingDocumentFileUploadFailedData.getFileName();
            }
        };
    }
}
