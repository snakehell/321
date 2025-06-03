package com.icicall.lukoil.superproject.web.mailings.routetelegramreceipts;

import com.icicall.ideal.portal.spring.core.mailingnotifications.processors.MailingNotificationProcessor;
import com.icicall.lukoil.superproject.common.mailings.routetelegramsummary.MessageType;
import com.icicall.lukoil.superproject.common.mailings.routetelegramsummary.RouteTelegramReceiptsFileUploadFailedData;
import com.icicall.lukoil.superproject.common.web.utils.StringUtils;
import com.icicall.lukoil.superproject.web.config.RabbitConfig;
import com.icicall.lukoil.superproject.web.mailings.CustomSubjectMailingNotificationEvent;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.util.CollectionUtils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.ResourceBundle;

import static com.icicall.lukoil.superproject.common.mailings.routetelegramsummary.MessageType.ALREADY_EDITED_CONVERTER_ACTS;
import static com.icicall.lukoil.superproject.common.mailings.routetelegramsummary.MessageType.ALREADY_PROCESSED_ACTS;
import static com.icicall.lukoil.superproject.web.utils.Constants.LINE_BREAK;
import static java.text.MessageFormat.format;

@Component
@Transactional
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class RouteTelegramReceiptsFileUploadFailedNotificationEventListener {
    MailingNotificationProcessor customSubjectMailingNotificationProcessor;
    ResourceBundle bundle;

    public RouteTelegramReceiptsFileUploadFailedNotificationEventListener(
            MailingNotificationProcessor customSubjectMailingNotificationProcessor) {
        this.customSubjectMailingNotificationProcessor = customSubjectMailingNotificationProcessor;
        bundle = ResourceBundle.getBundle("com.icicall.lukoil.superproject.web.mailings.RouteTelegramReceipts");
    }

    @RabbitListener(queues = RabbitConfig.ROUTE_TELEGRAM_RECEIPTS_FILE_UPLOAD_FAILED_NOTIFICATION_EVENT_QUEUE)
    public void processMessage(RouteTelegramReceiptsFileUploadFailedData uploadFailedData) {
        try {
            process(uploadFailedData);
        } catch (Exception e) {
            log.error("Exception while process route telegram receipts file upload failed notification event", e);
        }
    }

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void processEvent(RouteTelegramReceiptsFileUploadFailedData uploadFailedData) {
        process(uploadFailedData);
    }

    private void process(RouteTelegramReceiptsFileUploadFailedData uploadFailedData) {
        if (uploadFailedData != null) {
            uploadFailedData.getMessages()
                    .entrySet()
                    .stream()
                    .filter(entry -> !CollectionUtils.isEmpty(entry.getValue()))
                    .forEach(entry ->
                            customSubjectMailingNotificationProcessor.process(buildMailingNotificationEvent(
                                    uploadFailedData.getNotifyType(),
                                    uploadFailedData.getFileName(),
                                    uploadFailedData.getUploadDateTime(),
                                    entry.getKey(),
                                    entry.getValue())));
        }
    }

    private CustomSubjectMailingNotificationEvent buildMailingNotificationEvent(@NonNull String notifyType,
                                                                                @NonNull String fileName,
                                                                                @NonNull LocalDateTime uploadDateTime,
                                                                                @NonNull MessageType messageType,
                                                                                List<String> messages) {
        return new CustomSubjectMailingNotificationEvent() {
            @Override
            public String getNotifyType() {
                return notifyType;
            }

            @Override
            public Map<String, Object> getFtlParameters() {
                Map<String, Object> parameters = new HashMap<>();

                parameters.put("description", buildDescription(messageType, fileName, uploadDateTime, messages));
                parameters.put("details", buildDetails(messageType, messages));

                return parameters;
            }

            @Override
            public String customizeSubject(String subject) {
                val customSubject = bundle.getString(messageType.name() + ".subject");

                if (messageType == ALREADY_PROCESSED_ACTS || messageType == ALREADY_EDITED_CONVERTER_ACTS) {
                    return customSubject;
                }
                return format(subject, customSubject);
            }
        };
    }

    private String buildDescription(MessageType messageType,
                                    String fileName,
                                    LocalDateTime uploadDateTime,
                                    List<String> messages) {
        val pattern = bundle.getString(messageType.name() + ".description");
        val uploadDateTimeDetail = uploadDateTime == null
                ? ""
                : DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss").format(uploadDateTime);

        if (messageType == ALREADY_PROCESSED_ACTS || messageType == ALREADY_EDITED_CONVERTER_ACTS) {
            return format(pattern,
                    fileName,
                    uploadDateTimeDetail,
                    StringUtils.join(LINE_BREAK, messages));
        }

        return format(pattern, fileName, uploadDateTimeDetail);
    }

    private String buildDetails(MessageType messageType, List<String> messages) {
        if (messageType == ALREADY_PROCESSED_ACTS || messageType == ALREADY_EDITED_CONVERTER_ACTS) {
            return null;
        }

        return StringUtils.join(LINE_BREAK, messages);
    }
}
