package com.icicall.lukoil.superproject.upload.files.importer.events;

import com.icicall.lukoil.superproject.application.planbatches.PlanBatches;
import com.icicall.lukoil.superproject.application.shippingdocuments.shippingdocumentevents.ShippingDocumentEventService;
import com.icicall.lukoil.superproject.common.uploads.DataType;
import com.icicall.lukoil.superproject.common.uploads.UploadStatus;
import com.icicall.lukoil.superproject.domain.main.planbatches.PlanBatch;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.DocumentText;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.ShippingDocument;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.ShippingDocumentEvent;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.util.List;
import java.util.Optional;

import static com.icicall.lukoil.superproject.common.uploads.DataType.TN_DOP_MP;
import static com.icicall.lukoil.superproject.common.uploads.DataType.TN_DP_PAY;
import static com.icicall.lukoil.superproject.common.uploads.DataType.TN_MPDOC;
import static com.icicall.lukoil.superproject.common.uploads.DataType.TN_PAYMENT_DOCUMENT;
import static com.icicall.lukoil.superproject.common.uploads.ShippingDocumentEventType.INTEGRATION_REQUEST;

@Slf4j
@Component
@Transactional
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UploadDocumentSendIntegrationRequestEventListener {
    PlanBatches planBatches;
    ShippingDocumentEventService shippingDocumentEventService;

    //TODO: refactor
    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void process(UploadDocumentSendIntegrationRequestEvent event) {
        log.debug("Process UploadDocumentSendIntegrationRequest event on transaction commit");

        if (event.getUploadStatus() == UploadStatus.SUCCESS
                && processedDataTypes().contains(event.getDataType())
                && event.getShippingDocument() != null
                && !event.getShippingDocument().isDeleted()) {
            ShippingDocument shippingDocument = event.getShippingDocument();

            PlanBatch planBatch = planBatches.get(shippingDocument.getPlanBatch().getId());

            if (!planBatch.isDeleted()
                    && isMultipleEventAllowed(event.getDataType(), event.getFileName(), shippingDocument)) {
                DataType savedDataType = convertToSaved(event.getDataType());

                Optional<ShippingDocumentEvent> found = shippingDocumentEventService.find(
                        shippingDocument.getExternalCode(), savedDataType, INTEGRATION_REQUEST);
                if (found.isPresent()) {
                    ShippingDocumentEvent existedEvent = found.get();
                    existedEvent.setStatus(ShippingDocumentEvent.EventStatus.DISABLED);
                    shippingDocumentEventService.save(existedEvent);
                }
            }
        } else {
            log.debug("No upload entities found");
        }
    }

    //TODO: get rid
    private DataType convertToSaved(DataType dataType) {
        if (dataType == TN_DOP_MP) {
            return TN_MPDOC;
        }
        if (dataType == TN_DP_PAY) {
            return TN_PAYMENT_DOCUMENT;
        }
        return dataType;
    }

    private List<DataType> processedDataTypes() {
        return List.of(TN_PAYMENT_DOCUMENT, TN_DP_PAY, TN_MPDOC, TN_DOP_MP);
    }

    private boolean isMultipleEventAllowed(@NonNull DataType dataType,
                                           @NonNull String fileName,
                                           ShippingDocument shippingDocument) {
        return TN_DOP_MP == dataType
                || (TN_DP_PAY == dataType && fileName.toLowerCase().contains("fpt"))
                || (TN_PAYMENT_DOCUMENT == dataType
                        && fileName.toLowerCase().contains("fpt")
                        && shippingDocument.getTexts()
                                .stream()
                                .anyMatch(s -> s.getType() == DocumentText.Type.ROUTE_TELEGRAM_CORRECTION));
    }
}
