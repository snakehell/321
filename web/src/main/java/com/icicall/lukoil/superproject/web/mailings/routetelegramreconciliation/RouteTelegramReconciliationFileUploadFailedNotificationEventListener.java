package com.icicall.lukoil.superproject.web.mailings.routetelegramreconciliation;

import com.icicall.ideal.portal.spring.core.mailingnotifications.processors.MailingNotificationProcessor;
import com.icicall.lukoil.superproject.common.mailings.routetelegramsummary.MessageType;
import com.icicall.lukoil.superproject.common.mailings.routetelegramsummary.RouteTelegramReconciliationFileUploadFailedData;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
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

import static com.icicall.lukoil.superproject.web.utils.Constants.LINE_BREAK;
import static java.text.MessageFormat.format;

@Component
@Transactional
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class RouteTelegramReconciliationFileUploadFailedNotificationEventListener {
    MailingNotificationProcessor customSubjectMailingNotificationProcessor;
    ResourceBundle bundle;

    public RouteTelegramReconciliationFileUploadFailedNotificationEventListener(
            MailingNotificationProcessor customSubjectMailingNotificationProcessor) {
        this.customSubjectMailingNotificationProcessor = customSubjectMailingNotificationProcessor;
        bundle = ResourceBundle.getBundle("com.icicall.lukoil.superproject.web.mailings.RouteTelegramReconciliation");
    }

    @RabbitListener(queues = RabbitConfig.ROUTE_TELEGRAM_RECONCILIATION_FILE_UPLOAD_FAILED_NOTIFICATION_EVENT_QUEUE)
    public void processMessage(RouteTelegramReconciliationFileUploadFailedData uploadFailedData) {
        try {
            process(uploadFailedData);
        } catch (Exception e) {
            log.error("Exception while process route telegram reconciliation file upload failed notification event", e);
        }
    }

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void processEvent(RouteTelegramReconciliationFileUploadFailedData uploadFailedData) {
        process(uploadFailedData);
    }

    private void process(RouteTelegramReconciliationFileUploadFailedData uploadFailedData) {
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
                                    uploadFailedData.getCargoType(),
                                    entry.getKey(),
                                    entry.getValue())));
        }
    }

    private CustomSubjectMailingNotificationEvent buildMailingNotificationEvent(@NonNull String notifyType,
                                                                                @NonNull String fileName,
                                                                                @NonNull LocalDateTime uploadDateTime,
                                                                                CargoType cargoType,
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

                parameters.put(
                        "description", buildDescription(messageType, cargoType, fileName, uploadDateTime, messages));
                parameters.put("details", buildDetails(messageType, messages));

                return parameters;
            }

            @Override
            public String customizeSubject(String subject) {
                return format(subject, bundle.getString(messageType.name() + ".subject"));
            }
        };
    }

    private String buildDescription(MessageType messageType,
                                    CargoType cargoType,
                                    String fileName,
                                    LocalDateTime uploadDateTime,
                                    List<String> messages) {
        val pattern = bundle.getString(messageType.name() + ".description");
        val uploadDateTimeDetail = uploadDateTime == null
                ? ""
                : DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss").format(uploadDateTime);

        if (messageType == MessageType.DUPLICATE_ROWS) {
            return format(pattern,
                    fileName,
                    uploadDateTimeDetail,
                    StringUtils.join(", ", messages));
        }

        val cargoTypeDetail = cargoType == null
                ? ""
                : bundle.getString(cargoType.name());
        return format(pattern, fileName, cargoTypeDetail, uploadDateTimeDetail);
    }

    private String buildDetails(MessageType messageType, List<String> messages) {
        if (messageType == MessageType.DUPLICATE_ROWS) {
            return null;
        }

        return StringUtils.join(LINE_BREAK, messages);
    }
}
