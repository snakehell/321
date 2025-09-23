package com.icicall.lukoil.superproject.upload.files.importer.orderservices;

import com.icicall.lukoil.superproject.application.shippingdocuments.ShippingDocumentService;
import com.icicall.lukoil.superproject.common.uploads.UploadResult;
import com.icicall.lukoil.superproject.common.uploads.UploadResult.Category;
import com.icicall.lukoil.superproject.common.uploads.filescontent.tn.ServiceDto;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.ShippingDocument;
import com.icicall.lukoil.superproject.upload.files.importer.impl.EntitySearchStrategy;
import com.icicall.lukoil.superproject.upload.files.importer.utils.ConversionUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.util.Collection;
import java.util.Optional;
import java.util.ResourceBundle;

import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.MISSING_REQUIRED_FIELD;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.UNKNOWN_OBJECT_CODE;
import static java.text.MessageFormat.format;

@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class OrderServicesSearchStrategy implements EntitySearchStrategy<Collection<ServiceDto>, OrderServicesData> {
    ResourceBundle filesImporterMessagesBundle;
    ShippingDocumentService shippingDocumentService;
    boolean deletedEntity;

    @Override
    public Optional<OrderServicesData> findCorrespondingEntity(Collection<ServiceDto> dto,
                                                     UploadResult.Builder<OrderServicesData> status) {
        Optional<String> orderId = dto.stream()
                .findFirst()
                .map(ServiceDto::getOrderId)
                .map(ConversionUtils::convertToExistInteger)
                .map(String::valueOf);

        Optional<ShippingDocument> found =
                orderId.flatMap(code -> shippingDocumentService.findByCode(code, deletedEntity));

        if (found.isPresent()) {
            return Optional.of(new OrderServicesData(found.get()));
        }

        if (orderId.isPresent()) {
            status.addError(Category.MISSING_ENTITY,
                    ServiceDto.Fields.orderId,
                    orderId.get(),
                    format(filesImporterMessagesBundle.getString(UNKNOWN_OBJECT_CODE), orderId.get()),
                    false);
        } else {
            status.addError(Category.MISSING_REQUIRED_FIELDS,
                    ServiceDto.Fields.orderId,
                    null,
                    format(filesImporterMessagesBundle.getString(MISSING_REQUIRED_FIELD), ServiceDto.Fields.orderId));
        }

        return Optional.empty();
    }
}
