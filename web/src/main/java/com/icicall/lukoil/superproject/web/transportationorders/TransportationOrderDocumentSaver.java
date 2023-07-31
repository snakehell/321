package com.icicall.lukoil.superproject.web.transportationorders;

import com.icicall.lukoil.superproject.application.transportationorders.TransportationOrderService;
import com.icicall.lukoil.superproject.application.uploads.SaveUploadedFileEvent;
import com.icicall.lukoil.superproject.common.uploads.UploadDocumentDto;
import com.icicall.lukoil.superproject.common.uploads.UploadDocumentHeaderDto;
import com.icicall.lukoil.superproject.common.uploads.UploadDocumentState;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TransportationOrderDocumentSaver {
    ApplicationEventPublisher publisher;
    TransportationOrderService transportationOrderService;

    public void importPlacedTransportationOrders(TransportationOrderDocumentSaverHolder documentHolder) {
        publisher.publishEvent(buildEvent(documentHolder));
        transportationOrderService.updateTransportationOrdersHeaderId(
                documentHolder.getPlacedOrders(), documentHolder.getDocumentHeaderId());
    }

    private SaveUploadedFileEvent buildEvent(TransportationOrderDocumentSaverHolder documentHolder) {
        UUID documentId = UUID.randomUUID();
        documentHolder.setDocumentHeaderId(documentId);

        UploadDocumentHeaderDto uploadDocumentHeaderDto = UploadDocumentHeaderDto.builder()
                .id(documentId)
                .fileName(documentHolder.getFileName())
                .contentType(documentHolder.getContentType())
                .state(UploadDocumentState.CREATED)
                .username(documentHolder.getUsername())
                .build();

        UploadDocumentDto uploadDocumentDto = UploadDocumentDto.builder()
                .header(uploadDocumentHeaderDto)
                .content(documentHolder.getExcelContent())
                .build();

        return new SaveUploadedFileEvent(uploadDocumentDto);
    }
}
