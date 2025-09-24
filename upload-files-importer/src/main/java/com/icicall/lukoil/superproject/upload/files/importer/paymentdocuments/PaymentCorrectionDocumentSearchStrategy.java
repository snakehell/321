package com.icicall.lukoil.superproject.upload.files.importer.paymentdocuments;

import com.icicall.lukoil.superproject.application.shippingdocuments.ShippingDocumentService;
import com.icicall.lukoil.superproject.common.uploads.UploadResult;
import com.icicall.lukoil.superproject.common.uploads.UploadResult.Category;
import com.icicall.lukoil.superproject.common.uploads.filescontent.tn.PaymentAssignmentDocumentDto;
import com.icicall.lukoil.superproject.common.uploads.filescontent.tn.PaymentAssignmentDocumentDto.Fields;
import com.icicall.lukoil.superproject.common.web.utils.StringUtils;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.DocumentText;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.ShippingDocument;
import com.icicall.lukoil.superproject.upload.files.importer.impl.EntitySearchStrategy;
import com.icicall.lukoil.superproject.upload.files.importer.utils.ConversionUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.util.CollectionUtils;

import java.util.Collection;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.function.Function;

import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.MISSING_REQUIRED_FIELD;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.SHIPPING_DOCUMENT_NOT_IN_VALID_STATUS;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.UNKNOWN_OBJECT_CODE;
import static java.text.MessageFormat.format;

@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PaymentCorrectionDocumentSearchStrategy implements
        EntitySearchStrategy<Collection<PaymentAssignmentDocumentDto>, PaymentCorrectionDocumentsData> {
    ResourceBundle filesImporterMessagesBundle;
    ShippingDocumentService shippingDocumentService;
    boolean deletedEntity;

    @Override
    public Optional<PaymentCorrectionDocumentsData> findCorrespondingEntity(
            Collection<PaymentAssignmentDocumentDto> dto, UploadResult.Builder<PaymentCorrectionDocumentsData> status) {
        Optional<String> orderId = dto.stream()
                .findFirst()
                .map(PaymentAssignmentDocumentDto::getOrderId)
                .map(ConversionUtils::convertToExistInteger)
                .map(String::valueOf);

        Optional<ShippingDocument> found =
                orderId.flatMap(code -> shippingDocumentService.findByCode(code, deletedEntity));

        if (found.isEmpty()) {
            if (orderId.isEmpty()) {
                status.addError(Category.MISSING_REQUIRED_FIELDS,
                        Fields.orderId,
                        null,
                        format(filesImporterMessagesBundle.getString(MISSING_REQUIRED_FIELD), Fields.orderId));
            } else {
                status.addError(Category.MISSING_ENTITY,
                        Fields.orderId,
                        orderId.get(),
                        format(filesImporterMessagesBundle.getString(UNKNOWN_OBJECT_CODE), orderId.get()));
            }
            return Optional.empty();
        }

        ShippingDocument shippingDocument = found.get();

        Function<ShippingDocument, Boolean> servicePaymentsValidator = (d) -> d.getServices()
                .stream()
                .anyMatch(s -> !s.getPayments().isEmpty());

        Function<ShippingDocument, Boolean> paymentDocumentExistenceValidator = (d) -> d.getTexts()
                .stream()
                .anyMatch(s -> s.getType() == DocumentText.Type.PAYMENT_ASSIGNMENT);

        if (StringUtils.isBlank(shippingDocument.getPaymentAssignmentNumber())
                || shippingDocument.getPaymentAssignmentDate() == null
                || CollectionUtils.isEmpty(shippingDocument.getServices())
                || !servicePaymentsValidator.apply(shippingDocument)
                || !paymentDocumentExistenceValidator.apply(shippingDocument)) {
            status.addError(Category.ENTITY_MISMATCH_STATE,
                    Fields.orderId,
                    shippingDocument.getOrderNumber(),
                    format(filesImporterMessagesBundle.getString(SHIPPING_DOCUMENT_NOT_IN_VALID_STATUS),
                            shippingDocument.getOrderNumber()),
                    false);
            return Optional.empty();
        }

        return Optional.of(new PaymentCorrectionDocumentsData(found.get()));
    }
}
