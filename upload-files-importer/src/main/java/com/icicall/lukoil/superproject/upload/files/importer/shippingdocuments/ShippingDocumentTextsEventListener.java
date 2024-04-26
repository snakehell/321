package com.icicall.lukoil.superproject.upload.files.importer.shippingdocuments;

import com.icicall.lukoil.superproject.application.uploads.UploadDocumentService;
import com.icicall.lukoil.superproject.common.mailings.shippingdocuments.ShippingDocumentData;
import com.icicall.lukoil.superproject.common.uploads.UploadDocumentDto;
import com.icicall.lukoil.superproject.common.uploads.UploadDocumentEventStatus;
import com.icicall.lukoil.superproject.common.utils.DateUtils;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.ShippingDocument;
import lombok.AccessLevel;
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
public class ShippingDocumentTextsEventListener {
    ApplicationEventPublisher eventPublisher;
    UploadDocumentService uploadDocumentService;

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void process(ShippingDocumentTextsEvent event) {
        log.debug("Process ShippingDocumentTexts event on transaction commit");

        uploadDocumentService.save(event.getUploadDocuments());
        ShippingDocument shippingDocument = event.getShippingDocument();

        if (event.getUploadDocumentEventStatus() == UploadDocumentEventStatus.SUCCESS) {
            val texts = event.getUploadDocuments()
                    .stream()
                    .map(UploadDocumentDto::getHeader)
                    .map(header -> new ShippingDocumentData.DocumentText(header.getId(), header.getFileName()))
                    .collect(Collectors.toList());

            ShippingDocumentData shippingDocumentData = new ShippingDocumentData(
                    shippingDocument.getPlanBatch().getProducer().getCode(),
                    event.getNotifyType(),
                    shippingDocument.getPaymentAssignmentNumber(),
                    DateUtils.getDateFormatter().format(shippingDocument.getPaymentAssignmentDate()),
                    texts);

            eventPublisher.publishEvent(shippingDocumentData);
        }
    }
}
