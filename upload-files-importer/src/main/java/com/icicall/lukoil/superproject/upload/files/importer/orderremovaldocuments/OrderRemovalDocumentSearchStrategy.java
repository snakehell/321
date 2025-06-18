package com.icicall.lukoil.superproject.upload.files.importer.orderremovaldocuments;

import com.icicall.lukoil.superproject.application.shippingdocuments.ShippingDocumentService;
import com.icicall.lukoil.superproject.common.uploads.UploadResult.Builder;
import com.icicall.lukoil.superproject.common.uploads.UploadResult.Category;
import com.icicall.lukoil.superproject.common.uploads.filescontent.tn.OrderRemovalDocumentDto;
import com.icicall.lukoil.superproject.common.uploads.filescontent.tn.OrderRemovalDocumentDto.Fields;
import com.icicall.lukoil.superproject.common.web.shippingdocuments.ShippingDocumentSearchCriteria;
import com.icicall.lukoil.superproject.common.web.utils.StringUtils;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.ShippingDocument;
import com.icicall.lukoil.superproject.upload.files.importer.impl.EntitySearchStrategy;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.Optional;
import java.util.ResourceBundle;

import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.MISSING_REQUIRED_FIELD;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.SHIPPING_DOCUMENT_HAS_NOT_REMOVAL_SIGNS;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.UNKNOWN_OBJECT_CODE;
import static java.text.MessageFormat.format;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class OrderRemovalDocumentSearchStrategy implements
        EntitySearchStrategy<Collection<OrderRemovalDocumentDto>, OrderRemovalDocumentsData> {
    private static final String ORDER_REMOVAL_STATUS_CODE = "12";

    ResourceBundle filesImporterMessagesBundle;
    ShippingDocumentService shippingDocumentService;

    @Override
    public Optional<OrderRemovalDocumentsData> findCorrespondingEntity(Collection<OrderRemovalDocumentDto> dto,
                                                                       Builder<OrderRemovalDocumentsData> status) {
        Optional<String> orderNumber = dto.stream()
                .findFirst()
                .map(OrderRemovalDocumentDto::getNumber)
                .map(StringUtils::strip);

        Optional<ShippingDocument> found = orderNumber.flatMap(s -> {
            ShippingDocumentSearchCriteria searchCriteria = ShippingDocumentSearchCriteria.builder()
                    .transportationOrderNumber(s)
                    .onlyActive(true)
                    .build();
            return shippingDocumentService.find(searchCriteria);
        });

        if (found.isEmpty()) {
            if (orderNumber.isEmpty()) {
                status.addError(Category.MISSING_REQUIRED_FIELDS,
                        Fields.number,
                        null,
                        format(filesImporterMessagesBundle.getString(MISSING_REQUIRED_FIELD), Fields.number));
            } else {
                status.addError(Category.MISSING_ENTITY,
                        Fields.number,
                        orderNumber.get(),
                        format(filesImporterMessagesBundle.getString(UNKNOWN_OBJECT_CODE), orderNumber.get()));
            }
            return Optional.empty();
        }

        ShippingDocument shippingDocument = found.get();

        if (!StringUtils.isBlank(shippingDocument.getRouteTelegramNumber())
                || shippingDocument.getRouteTelegramDate() != null
                || !ORDER_REMOVAL_STATUS_CODE.equals(shippingDocument.getStatus().getCode())) {
            status.addError(Category.ENTITY_MISMATCH_STATE,
                    Fields.number,
                    shippingDocument.getOrderNumber(),
                    format(filesImporterMessagesBundle.getString(SHIPPING_DOCUMENT_HAS_NOT_REMOVAL_SIGNS),
                            shippingDocument.getOrderNumber()),
                    false);
            return Optional.empty();
        }

        return Optional.of(new OrderRemovalDocumentsData(shippingDocument));
    }
}
