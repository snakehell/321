package com.icicall.lukoil.superproject.upload.files.importer.routetelegrams;

import com.icicall.lukoil.superproject.application.shippingdocuments.ShippingDocumentService;
import com.icicall.lukoil.superproject.common.uploads.UploadResult;
import com.icicall.lukoil.superproject.common.uploads.UploadResult.Category;
import com.icicall.lukoil.superproject.common.uploads.filescontent.tn.RouteTelegramCorrectionDocumentDto;
import com.icicall.lukoil.superproject.common.uploads.filescontent.tn.RouteTelegramCorrectionDocumentDto.Fields;
import com.icicall.lukoil.superproject.common.web.shippingdocuments.ShippingDocumentSearchCriteria;
import com.icicall.lukoil.superproject.common.web.utils.StringUtils;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.ShippingDocument;
import com.icicall.lukoil.superproject.upload.files.importer.impl.EntitySearchStrategy;
import com.icicall.lukoil.superproject.upload.files.importer.utils.ConversionUtils;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.time.LocalDate;
import java.time.Year;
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
public class RouteTelegramCorrectionDocumentSearchStrategy implements
        EntitySearchStrategy<Collection<RouteTelegramCorrectionDocumentDto>, RouteTelegramCorrectionDocumentsData> {
    ResourceBundle filesImporterMessagesBundle;
    ShippingDocumentService shippingDocumentService;

    @Override
    public Optional<RouteTelegramCorrectionDocumentsData> findCorrespondingEntity(
            Collection<RouteTelegramCorrectionDocumentDto> dto,
            UploadResult.Builder<RouteTelegramCorrectionDocumentsData> status) {
        Optional<RouteTelegramData> routeTelegramNumber = dto.stream()
                .map(RouteTelegramData::new)
                .filter(RouteTelegramData::isValid)
                .findFirst();

        Optional<ShippingDocument> found = routeTelegramNumber.flatMap(d -> {
            ShippingDocumentSearchCriteria searchCriteria = ShippingDocumentSearchCriteria.builder()
                    .routeTelegramNumber(d.getNumber())
                    .routeTelegramPeriod(Year.from(d.getDate()))
                    .onlyActive(true)
                    .build();
            return shippingDocumentService.find(searchCriteria);
        });

        if (found.isEmpty()) {
            val number = routeTelegramNumber.map(RouteTelegramData::getNumber);
            if (number.isEmpty()) {
                status.addError(Category.MISSING_REQUIRED_FIELDS,
                        Fields.number,
                        null,
                        format(filesImporterMessagesBundle.getString(MISSING_REQUIRED_FIELD), Fields.number));
            } else {
                status.addError(Category.MISSING_ENTITY,
                        Fields.number,
                        number.get(),
                        format(filesImporterMessagesBundle.getString(UNKNOWN_OBJECT_CODE), number.get()));
            }
            return Optional.empty();
        }

        ShippingDocument shippingDocument = found.get();

        if (CollectionUtils.isEmpty(shippingDocument.getServices())
                || StringUtils.isBlank(shippingDocument.getPaymentAssignmentNumber())
                || shippingDocument.getPaymentAssignmentDate() == null
                || StringUtils.isBlank(shippingDocument.getRouteTelegramNumber())
                || shippingDocument.getRouteTelegramDate() == null) {
            status.addError(Category.ENTITY_MISMATCH_STATE,
                    Fields.number,
                    shippingDocument.getOrderNumber(),
                    format(filesImporterMessagesBundle.getString(SHIPPING_DOCUMENT_NOT_IN_VALID_STATUS),
                            shippingDocument.getOrderNumber()),
                    false);
            return Optional.empty();
        }

        return Optional.of(new RouteTelegramCorrectionDocumentsData(found.get()));
    }

    @Getter(AccessLevel.PRIVATE)
    private static class RouteTelegramData {
        String number;
        LocalDate date;

        RouteTelegramData(RouteTelegramCorrectionDocumentDto dto) {
            this.number = dto.getNumber().split("-")[0];
            this.date = ConversionUtils.convertUploadedToDate(dto.getCreateDate());
        }

        boolean isValid() {
            return !StringUtils.isBlank(number) && date != null;
        }
    }
}
