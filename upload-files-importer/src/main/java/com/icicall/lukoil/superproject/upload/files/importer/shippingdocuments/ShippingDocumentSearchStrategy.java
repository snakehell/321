package com.icicall.lukoil.superproject.upload.files.importer.shippingdocuments;

import com.icicall.lukoil.superproject.application.shippingdocuments.ShippingDocumentService;
import com.icicall.lukoil.superproject.application.transportationorders.TransportationOrderService;
import com.icicall.lukoil.superproject.common.uploads.UploadResult;
import com.icicall.lukoil.superproject.common.uploads.UploadResult.Category;
import com.icicall.lukoil.superproject.common.uploads.filescontent.tn.OrderDto;
import com.icicall.lukoil.superproject.domain.main.planbatches.PlanBatch;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.ShippingDocument;
import com.icicall.lukoil.superproject.domain.main.transportationorders.TransportationOrder;
import com.icicall.lukoil.superproject.upload.files.importer.impl.EntitySearchStrategy;
import com.icicall.lukoil.superproject.upload.files.importer.utils.ConversionUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.util.StringUtils;

import java.util.Optional;
import java.util.ResourceBundle;

import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.UNKNOWN_OBJECT_CODE;
import static java.text.MessageFormat.format;

@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ShippingDocumentSearchStrategy implements EntitySearchStrategy<OrderDto, ShippingDocument> {
    ResourceBundle filesImporterMessagesBundle;
    ShippingDocumentService shippingDocumentService;
    TransportationOrderService transportationOrderService;
    boolean deletedEntity;

    @Override
    public Optional<ShippingDocument> findCorrespondingEntity(OrderDto dto,
                                                              UploadResult.Builder<ShippingDocument> status) {
        Optional<ShippingDocument> found = Optional.of(dto.getOrderId())
                .map(ConversionUtils::convertToExistInteger)
                .map(String::valueOf)
                .flatMap(code -> shippingDocumentService.findByCode(code, deletedEntity));

        if (found.isPresent()) {
            return found;
        }

        Optional<TransportationOrder> foundTransportationOrder = findTransportationOrder(dto.getOrderNumber());

        if (foundTransportationOrder.isEmpty()) {
            status.addError(Category.MISSING_ENTITY,
                    OrderDto.Fields.orderNumber,
                    dto.getOrderNumber(),
                    format(filesImporterMessagesBundle.getString(UNKNOWN_OBJECT_CODE), dto.getOrderNumber()));
            return Optional.empty();
        }

        TransportationOrder transportationOrder = foundTransportationOrder.get();

        if (transportationOrder.getPlanBatch().isDeleted() != deletedEntity) {
            Category category;
            String message;

            if (transportationOrder.getPlanBatch().isDeleted()) {
                category = Category.ENTITY_MISMATCH_STATE;
                message = format(filesImporterMessagesBundle.getString("planBatchMarkAsDeleted"), dto.getOrderNumber());
            } else {
                category = Category.MISSING_ENTITY;
                message = format(filesImporterMessagesBundle.getString(UNKNOWN_OBJECT_CODE), dto.getOrderNumber());
            }
            status.addError(category,
                    OrderDto.Fields.orderNumber,
                    dto.getOrderNumber(),
                    message,
                    false);
            return Optional.empty();
        }

        ShippingDocument shippingDocument = getShippingDocument(transportationOrder);
        shippingDocument.setDeleted(deletedEntity);

        return Optional.of(shippingDocument);
    }

    private Optional<TransportationOrder> findTransportationOrder(String transportationOrderNumber) {
        if (!StringUtils.hasText(transportationOrderNumber)) {
            return Optional.empty();
        }
        return transportationOrderService.findByNumber(transportationOrderNumber);
    }

    private ShippingDocument getShippingDocument(TransportationOrder transportationOrder) {
        return Optional.of(transportationOrder)
                .map(TransportationOrder::getPlanBatch)
                .map(PlanBatch::getShippingDocument)
                .orElseGet(() -> buildShippingDocument(transportationOrder));
    }

    private ShippingDocument buildShippingDocument(TransportationOrder transportationOrder) {
        ShippingDocument shippingDocument = new ShippingDocument(transportationOrder.getPlanBatch());
        shippingDocument.setOrderNumber(transportationOrder.getNumber());

        return shippingDocument;
    }
}
