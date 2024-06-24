package com.icicall.lukoil.superproject.upload.files.importer.paymentdocuments;

import com.icicall.ideal.integrator.importer.api.EntitySearchStrategy;
import com.icicall.ideal.integrator.importer.api.Status;
import com.icicall.lukoil.superproject.application.shippingdocuments.ShippingDocumentService;
import com.icicall.lukoil.superproject.common.uploads.filescontent.tn.PaymentAssignmentDocumentDto;
import com.icicall.lukoil.superproject.common.web.utils.StringUtils;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.ShippingDocument;
import com.icicall.lukoil.superproject.upload.files.importer.utils.ConversionUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.Collection;
import java.util.Optional;
import java.util.ResourceBundle;

import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.SHIPPING_DOCUMENT__NOT_IN_VALID_STATUS;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.UNKNOWN_OBJECT_CODE;
import static java.text.MessageFormat.format;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PaymentDocumentSearchStrategy implements
        EntitySearchStrategy<Collection<PaymentAssignmentDocumentDto>, PaymentDocumentsData> {
    ResourceBundle filesImporterMessagesBundle;
    ShippingDocumentService shippingDocumentService;

    @Override
    public PaymentDocumentsData findCorrespondingEntity(Collection<PaymentAssignmentDocumentDto> dto,
                                                        Status.Builder<PaymentDocumentsData> status) {
        Optional<String> orderId = dto.stream()
                .findFirst()
                .map(PaymentAssignmentDocumentDto::getOrderId)
                .map(ConversionUtils::convertToExistInteger)
                .map(String::valueOf);

        Optional<ShippingDocument> found = orderId.flatMap(shippingDocumentService::findByCode);

        if (found.isEmpty()) {
            status.addValidationError(PaymentAssignmentDocumentDto.Fields.orderId,
                    format(filesImporterMessagesBundle.getString(UNKNOWN_OBJECT_CODE), orderId.orElse(null)));
            return null;
        }

        ShippingDocument shippingDocument = found.get();

        if (CollectionUtils.isEmpty(shippingDocument.getServices())
                || StringUtils.isBlank(shippingDocument.getPaymentAssignmentNumber())
                || shippingDocument.getPaymentAssignmentDate() == null) {
            status.addValidationError(PaymentAssignmentDocumentDto.Fields.orderId,
                    format(filesImporterMessagesBundle.getString(SHIPPING_DOCUMENT__NOT_IN_VALID_STATUS),
                            orderId.orElse(null)));
            return null;
        }

        return new PaymentDocumentsData(found.get());
    }
}
