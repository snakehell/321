package com.icicall.lukoil.superproject.upload.files.importer.paymentassignmentremovaldocuments;

import com.icicall.lukoil.superproject.application.shippingdocuments.ShippingDocumentService;
import com.icicall.lukoil.superproject.common.uploads.UploadResult.Builder;
import com.icicall.lukoil.superproject.common.uploads.UploadResult.Category;
import com.icicall.lukoil.superproject.common.uploads.filescontent.tn.OrderRemovalDocumentDto;
import com.icicall.lukoil.superproject.common.uploads.filescontent.tn.OrderRemovalDocumentDto.Fields;
import com.icicall.lukoil.superproject.common.web.shippingdocuments.ShippingDocumentSearchCriteria;
import com.icicall.lukoil.superproject.common.web.utils.StringUtils;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.DocumentText;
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
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.SHIPPING_DOCUMENT_NOT_IN_VALID_STATUS;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.UNKNOWN_OBJECT_CODE;
import static java.text.MessageFormat.format;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PaymentAssignmentRemovalDocumentSearchStrategy implements
        EntitySearchStrategy<Collection<OrderRemovalDocumentDto>, PaymentAssignmentRemovalDocumentsData> {
    ResourceBundle filesImporterMessagesBundle;
    ShippingDocumentService shippingDocumentService;

    @Override
    public Optional<PaymentAssignmentRemovalDocumentsData> findCorrespondingEntity(
            Collection<OrderRemovalDocumentDto> dto, Builder<PaymentAssignmentRemovalDocumentsData> status) {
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

        if (StringUtils.isBlank(shippingDocument.getPaymentAssignmentNumber())
                || shippingDocument.getPaymentAssignmentDate() == null
                || !hasPaymentAssignmentInfo(shippingDocument)
                || !hasPaymentAssignmentDocumentTexts(shippingDocument)) {
            status.addError(Category.ENTITY_MISMATCH_STATE,
                    Fields.number,
                    shippingDocument.getOrderNumber(),
                    format(filesImporterMessagesBundle.getString(SHIPPING_DOCUMENT_NOT_IN_VALID_STATUS),
                            shippingDocument.getOrderNumber()),
                    false);
            return Optional.empty();
        }

        return Optional.of(new PaymentAssignmentRemovalDocumentsData(shippingDocument));
    }

    private boolean hasPaymentAssignmentInfo(ShippingDocument shippingDocument) {
        return shippingDocument.getServices()
                .stream()
                .mapToLong(s -> s.getPayments().size())
                .sum() > 0;
    }

    private boolean hasPaymentAssignmentDocumentTexts(ShippingDocument shippingDocument) {
        return shippingDocument.getTexts()
                .stream()
                .anyMatch(t -> t.getType() == DocumentText.Type.PAYMENT_ASSIGNMENT);
    }
}
