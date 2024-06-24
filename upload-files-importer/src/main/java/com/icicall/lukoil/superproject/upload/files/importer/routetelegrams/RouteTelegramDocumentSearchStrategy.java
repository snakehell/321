package com.icicall.lukoil.superproject.upload.files.importer.routetelegrams;

import com.icicall.ideal.integrator.importer.api.EntitySearchStrategy;
import com.icicall.ideal.integrator.importer.api.Status;
import com.icicall.lukoil.superproject.application.shippingdocuments.ShippingDocumentService;
import com.icicall.lukoil.superproject.common.uploads.filescontent.tn.RouteTelegramDocumentDto;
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
public class RouteTelegramDocumentSearchStrategy implements
        EntitySearchStrategy<Collection<RouteTelegramDocumentDto>, RouteTelegramDocumentsData> {
    ResourceBundle filesImporterMessagesBundle;
    ShippingDocumentService shippingDocumentService;

    @Override
    public RouteTelegramDocumentsData findCorrespondingEntity(Collection<RouteTelegramDocumentDto> dto,
                                                              Status.Builder<RouteTelegramDocumentsData> status) {
        Optional<String> orderId = dto.stream()
                .findFirst()
                .map(RouteTelegramDocumentDto::getOrderId)
                .map(ConversionUtils::convertToExistInteger)
                .map(String::valueOf);

        Optional<ShippingDocument> found = orderId.flatMap(shippingDocumentService::findByCode);

        if (found.isEmpty()) {
            status.addValidationError(RouteTelegramDocumentDto.Fields.orderId,
                    format(filesImporterMessagesBundle.getString(UNKNOWN_OBJECT_CODE), orderId.orElse(null)));
            return null;
        }

        ShippingDocument shippingDocument = found.get();

        if (CollectionUtils.isEmpty(shippingDocument.getServices())
                || StringUtils.isBlank(shippingDocument.getPaymentAssignmentNumber())
                || shippingDocument.getPaymentAssignmentDate() == null
                || StringUtils.isBlank(shippingDocument.getRouteTelegramNumber())
                || shippingDocument.getRouteTelegramDate() == null) {
            status.addValidationError(RouteTelegramDocumentDto.Fields.orderId,
                    format(filesImporterMessagesBundle.getString(SHIPPING_DOCUMENT__NOT_IN_VALID_STATUS),
                            orderId.orElse(null)));
            return null;
        }

        return new RouteTelegramDocumentsData(found.get());
    }
}
