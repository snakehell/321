package com.icicall.lukoil.superproject.upload.files.importer.tariffcatalogitems;

import com.icicall.lukoil.superproject.common.uploads.UploadResult;
import com.icicall.lukoil.superproject.common.uploads.filescontent.tn.TariffCatalogItemDto;
import com.icicall.lukoil.superproject.common.uploads.filescontent.tn.TariffCatalogItemDto.Fields;
import com.icicall.lukoil.superproject.upload.files.importer.impl.DtoValidationStrategy;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.Collection;
import java.util.ResourceBundle;

import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.MISSING_REQUIRED_FIELD;
import static java.text.MessageFormat.format;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TariffCatalogItemValidationStrategy implements DtoValidationStrategy<Collection<TariffCatalogItemDto>> {
    ResourceBundle filesImporterMessagesBundle;

    @Override
    public void validate(Collection<TariffCatalogItemDto> dtos, UploadResult.Builder status) {
        dtos.forEach(item -> validateTariff(item, status));
    }

    private void validateTariff(TariffCatalogItemDto tariffCatalogItem, UploadResult.Builder status) {
        if (!StringUtils.hasText(tariffCatalogItem.getTariffName())) {
            status.addError(UploadResult.Category.MISSING_REQUIRED_FIELDS,
                    Fields.tariffName,
                    null,
                    format(filesImporterMessagesBundle.getString(MISSING_REQUIRED_FIELD), Fields.tariffName));
            return;
        }

        if (!StringUtils.hasText(tariffCatalogItem.getTariffId())) {
            status.addError(UploadResult.Category.MISSING_REQUIRED_FIELDS,
                    Fields.tariffId,
                    null,
                    format(filesImporterMessagesBundle.getString(MISSING_REQUIRED_FIELD), Fields.tariffId));
            return;
        }

        if (!StringUtils.hasText(tariffCatalogItem.getStartDate())) {
            status.addError(UploadResult.Category.MISSING_REQUIRED_FIELDS,
                    Fields.startDate,
                    null,
                    format(filesImporterMessagesBundle.getString(MISSING_REQUIRED_FIELD), Fields.startDate));
            return;
        }

        if (!StringUtils.hasText(tariffCatalogItem.getTariffValue())) {
            status.addError(UploadResult.Category.MISSING_REQUIRED_FIELDS,
                    Fields.tariffValue,
                    null,
                    format(filesImporterMessagesBundle.getString(MISSING_REQUIRED_FIELD), Fields.tariffValue));
            return;
        }

        if (!StringUtils.hasText(tariffCatalogItem.getTypeCode())) {
            status.addError(UploadResult.Category.MISSING_REQUIRED_FIELDS,
                    Fields.typeCode,
                    null,
                    format(filesImporterMessagesBundle.getString(MISSING_REQUIRED_FIELD), Fields.typeCode));
            return;
        }

        if (!StringUtils.hasText(tariffCatalogItem.getUnitCode())) {
            status.addError(UploadResult.Category.MISSING_REQUIRED_FIELDS,
                    Fields.unitCode,
                    null,
                    format(filesImporterMessagesBundle.getString(MISSING_REQUIRED_FIELD), Fields.unitCode));
            return;
        }

        if (!StringUtils.hasText(tariffCatalogItem.getCurrency())) {
            status.addError(UploadResult.Category.MISSING_REQUIRED_FIELDS,
                    Fields.currency,
                    null,
                    format(filesImporterMessagesBundle.getString(MISSING_REQUIRED_FIELD), Fields.currency));
        }
    }
}
