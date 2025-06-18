package com.icicall.lukoil.superproject.web.mailings.shippingdocuments;

import com.icicall.ideal.portal.spring.core.mailingnotifications.processors.MailingNotificationProcessor;
import com.icicall.lukoil.superproject.common.mailings.shippingdocuments.ShippingDocumentFileUploadFailedData;
import com.icicall.lukoil.superproject.common.mailings.shippingdocuments.ShippingDocumentFileUploadFailedData.Message;
import com.icicall.lukoil.superproject.web.config.RabbitConfig;
import com.icicall.lukoil.superproject.web.mailings.CustomSubjectMailingNotificationEvent;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.util.CollectionUtils;

import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.ResourceBundle;

import static java.text.MessageFormat.format;
import static java.util.Comparator.comparing;
import static java.util.Comparator.naturalOrder;
import static java.util.Comparator.nullsFirst;

@Component
@Transactional
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class ShippingDocumentFileUploadFailedNotificationEventListener {
    MailingNotificationProcessor customSubjectMailingNotificationProcessor;
    ResourceBundle bundle;

    public ShippingDocumentFileUploadFailedNotificationEventListener(
            MailingNotificationProcessor customSubjectMailingNotificationProcessor) {
        this.customSubjectMailingNotificationProcessor = customSubjectMailingNotificationProcessor;
        bundle = ResourceBundle.getBundle("com.icicall.lukoil.superproject.web.mailings.ShippingDocumentFileUpload");
    }

    @RabbitListener(queues = RabbitConfig.SHIPPING_DOCUMENT_FILE_UPLOAD_FAILED_NOTIFICATION_EVENT_QUEUE)
    public void processMessage(ShippingDocumentFileUploadFailedData shippingDocumentFileUploadFailedData) {
        try {
            if (shippingDocumentFileUploadFailedData != null) {
                customSubjectMailingNotificationProcessor.process(
                        buildMailingNotificationEvent(shippingDocumentFileUploadFailedData));
            }
        } catch (Exception e) {
            log.error("Exception while process shipping document file upload failed notification event", e);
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
                parameters.put("messages", buildMessages(shippingDocumentFileUploadFailedData.getMessages()));

                return parameters;
            }

            @Override
            public String customizeSubject(String subject) {
                return subject + " " + shippingDocumentFileUploadFailedData.getFileName();
            }
        };
    }

    private List<String> buildMessages(Collection<Message> messages) {
        if (CollectionUtils.isEmpty(messages)) {
            return Collections.emptyList();
        }

        return messages.stream()
                .distinct()
                .sorted(comparing(Message::getCategory)
                        .thenComparing(Message::getField, nullsFirst(naturalOrder()))
                        .thenComparing(Message::getObject, nullsFirst(naturalOrder())))
                .map(this::buildMessage)
                .toList();
    }

    private String buildMessage(Message source) {
        String property = bundle.getString(source.getCategory().name() + ".description");
        String param = getParam(source);

        if (param == null) {
            return property;
        } else {
            return format(property, param);
        }
    }

    private String getParam(Message source) {
        return switch (source.getCategory()) {
            case MISSING_REQUIRED_FIELDS -> source.getField();
            case MISSING_ENTITY, MISSING_MAPPING -> source.getObject();
            default -> null;
        };
    }
}
