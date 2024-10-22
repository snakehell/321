package com.icicall.lukoil.superproject.upload.files.importer.transshipmentacts;

import com.icicall.lukoil.superproject.common.uploads.UploadResult;
import com.icicall.lukoil.superproject.common.uploads.filescontent.tn.RouteTelegramReceiptDto;
import com.icicall.lukoil.superproject.common.uploads.filescontent.tn.RouteTelegramReceiptDto.Fields;
import com.icicall.lukoil.superproject.upload.files.importer.impl.DtoValidationStrategy;
import com.icicall.lukoil.superproject.upload.files.importer.utils.ConversionUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.ResourceBundle;

import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.MISSING_REQUIRED_FIELD;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.UNPROCESSED_DTO;
import static java.text.MessageFormat.format;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TransshipmentActValidationStrategy implements DtoValidationStrategy<RouteTelegramReceiptDto> {
    ResourceBundle filesImporterMessagesBundle;

    @Override
    public void validate(RouteTelegramReceiptDto dto, UploadResult.Builder status) {
        if (isTotalRow(dto)) {
            status.addInfo(filesImporterMessagesBundle.getString(UNPROCESSED_DTO));
            status.skip();
            return;
        }

        if (!StringUtils.hasText(dto.getReceiptActNumber())) {
            status.addError(UploadResult.Category.MISSING_REQUIRED_FIELDS,
                    Fields.receiptActNumber,
                    null,
                    format(filesImporterMessagesBundle.getString(MISSING_REQUIRED_FIELD), Fields.receiptActNumber));
        }

        if (!StringUtils.hasText(dto.getReceiptActDate())
                || ConversionUtils.convertUploadedToDate(dto.getReceiptActDate()) == null) {
            status.addError(UploadResult.Category.MISSING_REQUIRED_FIELDS,
                    Fields.receiptActDate,
                    dto.getReceiptActDate(),
                    format(filesImporterMessagesBundle.getString(MISSING_REQUIRED_FIELD), Fields.receiptActDate));
        }

        if (!StringUtils.hasText(dto.getRouteTelegram())) {
            status.addError(UploadResult.Category.MISSING_REQUIRED_FIELDS,
                    Fields.routeTelegram,
                    null,
                    format(filesImporterMessagesBundle.getString(MISSING_REQUIRED_FIELD), Fields.routeTelegram));
        }
    }

    private boolean isTotalRow(RouteTelegramReceiptDto dto) {
        //TODO: move to properties
        val total = "итого";
        return (dto.getProducer() != null && dto.getProducer().toLowerCase().contains(total))
                || (dto.getDeparturePoint() != null && dto.getDeparturePoint().toLowerCase().contains(total))
                || (dto.getDestinationPoint() != null && dto.getDestinationPoint().toLowerCase().contains(total))
                || (dto.getRouteTelegram() != null && dto.getRouteTelegram().toLowerCase().contains(total))
                || (dto.getReceiptActNumber() != null && dto.getReceiptActNumber().toLowerCase().contains(total))
                || (dto.getReceiptActDate() != null && dto.getReceiptActDate().toLowerCase().contains(total))
                || (dto.getMaterialTechnicalResource() != null
                    && dto.getMaterialTechnicalResource().toLowerCase().contains(total))
                || (dto.getValue() != null && dto.getValue().toLowerCase().contains(total))
                || (dto.getConsignor() != null && dto.getConsignor().toLowerCase().contains(total));
    }
}
