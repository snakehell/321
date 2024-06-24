package com.icicall.lukoil.superproject.upload.files.importer.events;

import com.icicall.lukoil.superproject.application.shippingdocuments.shippingdocumentevents.ShippingDocumentEventService;
import com.icicall.lukoil.superproject.common.NotifyTypeConstants;
import com.icicall.lukoil.superproject.common.mailings.shippingdocuments.ShippingDocumentData;
import com.icicall.lukoil.superproject.common.uploads.DataType;
import com.icicall.lukoil.superproject.common.uploads.ShippingDocumentEventType;
import com.icicall.lukoil.superproject.common.uploads.UploadDocumentEventStatus;
import com.icicall.lukoil.superproject.common.utils.DateUtils;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.ShippingDocument;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.ShippingDocumentEvent;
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

import java.util.stream.Collectors;

@Slf4j
@Component
@Transactional
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UploadDocumentSendNotificationEventListener {
    ApplicationEventPublisher eventPublisher;
    ShippingDocumentEventService shippingDocumentEventService;

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void process(UploadDocumentSendNotificationEvent event) {
        log.debug("Process UploadDocumentSendNotification event on transaction commit");

        if (event.getShippingDocument() != null) {
            String notifyType = resolveNotifyType(
                    event.getDataType(), event.getFileName(), event.getUploadDocumentEventStatus());
            if (notifyType == null) {
                log.error("Unknown notify type for data {}", event.getDataType());
                return;
            }

            ShippingDocument shippingDocument = event.getShippingDocument();

            boolean shippingDocumentEventExists = shippingDocumentEventService.isExists(
                    shippingDocument.getExternalCode(), event.getDataType(), ShippingDocumentEventType.NOTIFICATION);

            if (!shippingDocumentEventExists || isMultipleEventAllowed(notifyType)) {

                val texts = event.getUploadDocumentHeaders()
                        .stream()
                        .map(header -> new ShippingDocumentData.DocumentText(header.getId(), header.getFileName()))
                        .collect(Collectors.toList());

                ShippingDocumentData shippingDocumentData = new ShippingDocumentData(
                        shippingDocument.getPlanBatch().getProducer().getCode(),
                        notifyType,
                        shippingDocument.getPaymentAssignmentNumber(),
                        DateUtils.getDateFormatter().format(shippingDocument.getPaymentAssignmentDate()),
                        texts);

                eventPublisher.publishEvent(shippingDocumentData);

                //TODO: move to notification sender?
                ShippingDocumentEvent shippingDocumentEvent = buildEvent(shippingDocument, event.getDataType());
                shippingDocumentEventService.save(shippingDocumentEvent);
            }
        }
    }

    private String resolveNotifyType(@NonNull DataType dataType,
                                     @NonNull String fileName,
                                     @NonNull UploadDocumentEventStatus status) {
        if (status != UploadDocumentEventStatus.SUCCESS) {
            return null;
        }

        if (dataType == DataType.TN_MPDOC) {
            return NotifyTypeConstants.ROUTE_TELEGRAM_RECEIVED;
        }

        if (dataType == DataType.TN_DOP_MP) {
            return NotifyTypeConstants.ROUTE_TELEGRAM_CORRECTION_RECEIVED;
        }

        if (dataType == DataType.TN_PAYMENT_DOCUMENT) {
            if (fileName.toLowerCase().contains("dp_pay")) {
                return NotifyTypeConstants.PAYMENT_ASSIGNMENT_TARIFF_CHANGED;
            }

            return NotifyTypeConstants.PAYMENT_ASSIGNMENT_RECEIVED;
        }

        return null;
    }

    private boolean isMultipleEventAllowed(@NonNull String notifyType) {
        return NotifyTypeConstants.PAYMENT_ASSIGNMENT_TARIFF_CHANGED.equals(notifyType)
                || NotifyTypeConstants.ROUTE_TELEGRAM_CORRECTION_RECEIVED.equals(notifyType);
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
}
