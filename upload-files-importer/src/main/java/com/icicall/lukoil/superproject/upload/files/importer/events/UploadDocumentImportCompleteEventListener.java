package com.icicall.lukoil.superproject.upload.files.importer.events;

import com.icicall.lukoil.superproject.application.uploads.UploadDocumentService;
import com.icicall.lukoil.superproject.common.uploads.UploadDocumentDto;
import com.icicall.lukoil.superproject.common.uploads.UploadDocumentHeaderDto;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.util.CollectionUtils;

import java.util.Collection;
import java.util.Collections;
import java.util.Objects;
import java.util.stream.Collectors;

@Slf4j
@Component
@Transactional
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UploadDocumentImportCompleteEventListener {
    ApplicationEventPublisher eventPublisher;
    UploadDocumentService uploadDocumentService;

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void process(UploadDocumentImportCompleteEvent event) {
        log.debug("Process UploadDocumentImportComplete event on transaction commit");

        if (!CollectionUtils.isEmpty(event.getUploadEntities())) {
            for (UploadEntity uploadEntity : event.getUploadEntities()) {
                if (!CollectionUtils.isEmpty(uploadEntity.getUploadDocuments())) {
                    uploadDocumentService.save(uploadEntity.getUploadDocuments());
                }

                if (event.isSendNotification()) {
                    Collection<UploadDocumentHeaderDto> uploadDocumentHeaders = Objects.requireNonNullElse(
                                    uploadEntity.getUploadDocuments(), Collections.<UploadDocumentDto>emptyList())
                            .stream()
                            .map(UploadDocumentDto::getHeader)
                            .collect(Collectors.toList());

                    UploadDocumentSendNotificationEvent notificationEvent =
                            UploadDocumentSendNotificationEvent.builder()
                                    .dataType(event.getDataType())
                                    .fileName(event.getFileName())
                                    .uploadDocumentEventStatus(uploadEntity.getUploadDocumentEventStatus())
                                    .uploadDocumentHeaders(uploadDocumentHeaders)
                                    .shippingDocument(uploadEntity.getShippingDocument())
                                    .build();

                    eventPublisher.publishEvent(notificationEvent);
                }

                if (event.isSendIntegrationRequest()) {
                    UploadDocumentSendIntegrationRequestEvent integrationRequestEvent =
                            new UploadDocumentSendIntegrationRequestEvent(event.getDataType(),
                                    event.getFileName(),
                                    uploadEntity.getUploadDocumentEventStatus(),
                                    uploadEntity.getShippingDocument());

                    eventPublisher.publishEvent(integrationRequestEvent);
                }
            }
        } else {
            log.debug("No upload entities found");
        }
    }
}
