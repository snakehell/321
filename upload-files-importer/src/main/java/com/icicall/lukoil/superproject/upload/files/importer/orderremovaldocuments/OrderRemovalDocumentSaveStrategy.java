package com.icicall.lukoil.superproject.upload.files.importer.orderremovaldocuments;

import com.icicall.lukoil.superproject.application.shippingdocuments.orderremovaldocuments.OrderRemovalDocumentService;
import com.icicall.lukoil.superproject.common.uploads.UploadResult;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.DocumentText;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.OrderRemovalDocument;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.ShippingDocument;
import com.icicall.lukoil.superproject.upload.files.importer.impl.EntitySaveStrategy;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class OrderRemovalDocumentSaveStrategy implements EntitySaveStrategy<OrderRemovalDocumentsData> {
    OrderRemovalDocumentService orderRemovalDocumentService;

    @Override
    public OrderRemovalDocumentsData save(OrderRemovalDocumentsData entity,
                                          UploadResult.Builder<OrderRemovalDocumentsData> status) {
        buildToDelete(entity).forEach(orderRemovalDocumentService::remove);

        List<OrderRemovalDocument> updated = entity.getUpdated()
                .stream()
                .map(orderRemovalDocumentService::save)
                .collect(Collectors.toList());

        ShippingDocument shippingDocument = entity.getShippingDocument();
        shippingDocument.getTexts().removeIf(d -> d.getType() == DocumentText.Type.ORDER_REMOVAL);
        shippingDocument.getTexts().addAll(updated);

        return new OrderRemovalDocumentsData(shippingDocument, updated, entity.getUploadDocuments(), entity.getTexts());
    }

    private Collection<OrderRemovalDocument> buildToDelete(OrderRemovalDocumentsData entity) {
        Collection<OrderRemovalDocument> toDelete = new ArrayList<>(entity.getDocuments());
        toDelete.removeIf(p -> entity.getUpdated().contains(p));
        return toDelete;
    }
}
