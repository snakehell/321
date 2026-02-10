package com.icicall.lukoil.superproject.upload.files.importer.events;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.icicall.lukoil.superproject.application.shippingdocuments.shippingdocumentevents.ShippingDocumentEventService;
import com.icicall.lukoil.superproject.application.uploads.UploadDocumentNotificationService;
import com.icicall.lukoil.superproject.common.NotifyTypeConstants;
import com.icicall.lukoil.superproject.common.mailings.shippingdocuments.ShippingDocumentData;
import com.icicall.lukoil.superproject.common.mailings.shippingdocuments.ShippingDocumentFileUploadFailedData;
import com.icicall.lukoil.superproject.common.uploads.DataType;
import com.icicall.lukoil.superproject.common.uploads.ShippingDocumentEventType;
import com.icicall.lukoil.superproject.common.uploads.UploadDocumentHeaderDto;
import com.icicall.lukoil.superproject.common.uploads.UploadDocumentNotificationDto;
import com.icicall.lukoil.superproject.common.uploads.UploadResult;
import com.icicall.lukoil.superproject.common.uploads.UploadStatus;
import com.icicall.lukoil.superproject.common.utils.DateUtils;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.domain.main.counterparties.Counterparty;
import com.icicall.lukoil.superproject.domain.main.salesplaces.SalesPlace;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.ShippingDocument;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.ShippingDocumentEvent;
import com.icicall.lukoil.superproject.parser.FileType;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.util.CollectionUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractField;
import static org.springframework.util.StringUtils.getFilenameExtension;

@Slf4j
@Component
@Transactional
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UploadDocumentSendNotificationEventListener {
    ApplicationEventPublisher eventPublisher;
    ShippingDocumentEventService shippingDocumentEventService;
    UploadDocumentNotificationService uploadDocumentNotificationService;

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void process(UploadDocumentSendNotificationEvent event) {
        log.debug("Process UploadDocumentSendNotification event on transaction commit");

        tryToSendShippingDocumentDataNotification(event);
        tryToSendUploadFailedNotification(event);
    }

    private void tryToSendShippingDocumentDataNotification(UploadDocumentSendNotificationEvent event) {
        if (event.getUploadStatus() == UploadStatus.SUCCESS && event.getShippingDocument() != null) {
            String notifyType = resolveNotifyType(
                    event.getDataType(), event.getFileName());
            if (notifyType == null) {
                log.debug("Unknown notify type for data {}", event.getDataType());
                return;
            }

            ShippingDocument shippingDocument = event.getShippingDocument();

            if (!event.isCheckSentNotification()
                    || isMultipleEventAllowed(notifyType)
                    || !isShippingDocumentEventExists(shippingDocument, event.getDataType())) {
                ShippingDocumentData shippingDocumentData = buildEvent(shippingDocument,
                        notifyType,
                        event.getDescription(),
                        event.getUploadDocumentHeaders());

                eventPublisher.publishEvent(shippingDocumentData);

                //TODO: move to notification sender?
                ShippingDocumentEvent shippingDocumentEvent = buildEvent(shippingDocument, event.getDataType());
                shippingDocumentEventService.save(shippingDocumentEvent);

                uploadDocumentNotificationService.save(UploadDocumentNotificationDto.builder()
                        .uploadDocumentEventId(event.getUploadDocumentEventId())
                        .timestamp(LocalDateTime.now())
                        .notifyType(notifyType)
                        .details(shippingDocumentData)
                        .build());
            }
        }
    }

    private void tryToSendUploadFailedNotification(UploadDocumentSendNotificationEvent event) {
        if (isUploadFailed(event.getUploadStatus()) && !CollectionUtils.isEmpty(event.getMessages())) {
            val notifyType = NotifyTypeConstants.SHIPPING_DOCUMENT_FILE_UPLOAD_FAILED;
            final List<UploadResult.Message> previousMessages = new ArrayList<>();

            try {
                previousMessages.addAll(
                        uploadDocumentNotificationService.findLastNotificationDetails(event.getUploadDocumentEventId(),
                                        notifyType,
                                        new TypeReference<List<UploadResult.Message>>(){})
                                .orElseGet(Collections::emptyList));
            } catch (JsonProcessingException e) {
                log.error("Failed to previous messages search for upload document event id {}",
                        event.getUploadDocumentEventId());
                log.error("Json processing exception:", e);
            }

            boolean messagesChanged = previousMessages.size() != event.getMessages().size();
            final Set<ShippingDocumentFileUploadFailedData.Message> messages = new HashSet<>();

            for (UploadResult.Message message : event.getMessages()) {
                if (!event.isCheckSentNotification()) {
                    messagesChanged = true;
                    addMessage(messages, message);
                } else {
                    if (!contains(previousMessages, message)) {
                        messagesChanged = true;
                        if (message.isTracked()) {
                            addMessage(messages, message);
                        }
                    }
                }
            }

            if (!messages.isEmpty()) {
                ShippingDocumentFileUploadFailedData uploadFailedData = ShippingDocumentFileUploadFailedData.builder()
                        .notifyType(notifyType)
                        .fileName(event.getFileName())
                        .uploadDateTime(event.getUploadTimestamp())
                        .messages(messages)
                        .build();

                eventPublisher.publishEvent(uploadFailedData);
            }

            if (messagesChanged) {
                uploadDocumentNotificationService.save(UploadDocumentNotificationDto.builder()
                        .uploadDocumentEventId(event.getUploadDocumentEventId())
                        .timestamp(LocalDateTime.now())
                        .notifyType(notifyType)
                        .details(event.getMessages())
                        .skipped(messages.isEmpty())
                        .build());
            }
        }
    }

    private boolean contains(Collection<UploadResult.Message> previousMessages, UploadResult.Message message) {
        return previousMessages.stream()
                .anyMatch(prev -> prev.getCategory() == message.getCategory()
                        && prev.getType() == message.getType()
                        && Objects.equals(prev.getField(), message.getField())
                        && Objects.equals(prev.getObject(), message.getObject()));
    }

    private void addMessage(Set<ShippingDocumentFileUploadFailedData.Message> messages, UploadResult.Message message) {
        ShippingDocumentFileUploadFailedData.Message newMessage = new ShippingDocumentFileUploadFailedData.Message(
                message.getCategory(),
                message.getField(),
                message.getObject());
        messages.add(newMessage);
    }

    private boolean isUploadFailed(UploadStatus uploadStatus) {
        return uploadStatus == UploadStatus.PARSING_ERROR
                || uploadStatus == UploadStatus.PROCESSING_ERROR
                || uploadStatus == UploadStatus.ERROR_ON_SAVE
                || uploadStatus == UploadStatus.SYS_ERROR;
    }

    private String resolveNotifyType(@NonNull DataType dataType,
                                     @NonNull String fileName) {
        //TODO: get rid
        FileType fileType = Optional.ofNullable(getFilenameExtension(fileName))
                .flatMap(FileType::get)
                .orElse(null);

        if (dataType == DataType.TN_MPDOC && fileType == FileType.FPT) {
            return NotifyTypeConstants.ROUTE_TELEGRAM_RECEIVED;
        }

        if (dataType == DataType.TN_DOP_MP) {
            return NotifyTypeConstants.ROUTE_TELEGRAM_CORRECTION_RECEIVED;
        }

        if (dataType == DataType.TN_PAYMENT_DOCUMENT && fileType == FileType.FPT) {
            return NotifyTypeConstants.PAYMENT_ASSIGNMENT_RECEIVED;
        }

        if (dataType == DataType.TN_DP_PAY && fileType == FileType.FPT) {
            return NotifyTypeConstants.PAYMENT_ASSIGNMENT_TARIFF_CHANGED;
        }

        if (dataType == DataType.TN_REMOV_ZP || dataType == DataType.TN_REMOV) {
            return NotifyTypeConstants.SHIPPING_DOCUMENT_DATA_REMOVAL;
        }

        return null;
    }

    private boolean isShippingDocumentEventExists(ShippingDocument shippingDocument, DataType dataType) {
        return shippingDocumentEventService.isExists(
                shippingDocument.getExternalCode(), dataType, ShippingDocumentEventType.NOTIFICATION);
    }

    private boolean isMultipleEventAllowed(@NonNull String notifyType) {
        return NotifyTypeConstants.PAYMENT_ASSIGNMENT_TARIFF_CHANGED.equals(notifyType)
                || NotifyTypeConstants.ROUTE_TELEGRAM_CORRECTION_RECEIVED.equals(notifyType)
                || NotifyTypeConstants.SHIPPING_DOCUMENT_DATA_REMOVAL.equals(notifyType);
    }

    private ShippingDocumentEvent buildEvent(ShippingDocument shippingDocument,
                                             DataType dataType) {
        ShippingDocumentEvent event = new ShippingDocumentEvent();
        event.setExternalCode(shippingDocument.getExternalCode());
        event.setOrderNumber(shippingDocument.getOrderNumber());
        event.setDataType(com.icicall.lukoil.superproject.domain.main.uploads.DataType.valueOf(dataType.name()));
        event.setType(ShippingDocumentEvent.EventType.NOTIFICATION);
        event.setStatus(ShippingDocumentEvent.EventStatus.ACTIVE);

        return event;
    }

    private ShippingDocumentData buildEvent(ShippingDocument shippingDocument,
                                            String notifyType,
                                            String description,
                                            Collection<UploadDocumentHeaderDto> uploadDocumentHeaders) {
        val files = Objects.requireNonNullElse(uploadDocumentHeaders, List.<UploadDocumentHeaderDto>of())
                .stream()
                .map(header -> new ShippingDocumentData.DocumentText(header.getId(), header.getFileName()))
                .collect(Collectors.toList());

        val planBatch = shippingDocument.getPlanBatch();

        return ShippingDocumentData.builder()
                .planBatchProducer(extractField(planBatch.getProducer(), Counterparty::getCode))
                .producerId(extractField(planBatch.getProducer(), Counterparty::getId))
                .salesPlaceId(extractField(planBatch.getSalesPlace(), SalesPlace::getId))
                .cargoType(CargoType.valueOf(planBatch.getCargoType().name()))
                .notifyType(notifyType)
                .number(shippingDocument.getPaymentAssignmentNumber())
                .date(DateUtils.getDateFormatter().format(shippingDocument.getPaymentAssignmentDate()))
                .description(description)
                .files(files)
                .build();
    }
}
