package com.icicall.lukoil.superproject.upload.files.importer.tariffcatalogitems;

import com.icicall.ideal.integrator.importer.api.DtoValidationStrategy;
import com.icicall.ideal.integrator.importer.api.Status;
import com.icicall.lukoil.superproject.common.uploads.filescontent.tn.TariffCatalogItemDto;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.Collection;
import java.util.ResourceBundle;

import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.REQUIRED_FIELD;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TariffCatalogItemValidationStrategy
        implements DtoValidationStrategy<Collection<TariffCatalogItemDto>> {
    ResourceBundle filesImporterMessagesBundle;

    @Override
    public void validate(Collection<TariffCatalogItemDto> dtos, Status.Builder status) {
        dtos.forEach(item -> validateTariff(item, status));
    }

    private void validateTariff(TariffCatalogItemDto tariffCatalogItem, Status.Builder status) {
        if (!StringUtils.hasText(tariffCatalogItem.getTariffName())) {
            status.addValidationError(TariffCatalogItemDto.Fields.tariffName,
                    filesImporterMessagesBundle.getString(REQUIRED_FIELD));
            return;
        }

        if (!StringUtils.hasText(tariffCatalogItem.getTariffId())) {
            status.addValidationError(TariffCatalogItemDto.Fields.tariffId,
                    filesImporterMessagesBundle.getString(REQUIRED_FIELD));
            return;
        }

        if (!StringUtils.hasText(tariffCatalogItem.getStartDate())) {
            status.addValidationError(TariffCatalogItemDto.Fields.startDate,
                    filesImporterMessagesBundle.getString(REQUIRED_FIELD));
            return;
        }

        if (!StringUtils.hasText(tariffCatalogItem.getTariffValue())) {
            status.addValidationError(TariffCatalogItemDto.Fields.tariffValue,
                    filesImporterMessagesBundle.getString(REQUIRED_FIELD));
            return;
        }

        if (!StringUtils.hasText(tariffCatalogItem.getTypeCode())) {
            status.addValidationError(TariffCatalogItemDto.Fields.typeCode,
                    filesImporterMessagesBundle.getString(REQUIRED_FIELD));
            return;
        }

        if (!StringUtils.hasText(tariffCatalogItem.getUnitCode())) {
            status.addValidationError(TariffCatalogItemDto.Fields.unitCode,
                    filesImporterMessagesBundle.getString(REQUIRED_FIELD));
            return;
        }

        if (!StringUtils.hasText(tariffCatalogItem.getCurrency())) {
            status.addValidationError(TariffCatalogItemDto.Fields.currency,
                    filesImporterMessagesBundle.getString(REQUIRED_FIELD));
            return;
        }
    }
}
