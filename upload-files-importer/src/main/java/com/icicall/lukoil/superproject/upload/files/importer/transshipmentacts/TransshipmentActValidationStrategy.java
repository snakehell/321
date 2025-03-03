package com.icicall.lukoil.superproject.upload.files.importer.transshipmentacts;

import com.icicall.lukoil.superproject.common.mailings.routetelegramsummary.MessageType;
import com.icicall.lukoil.superproject.common.uploads.UploadResult;
import com.icicall.lukoil.superproject.common.uploads.filescontent.tn.RouteTelegramReceiptDto;
import com.icicall.lukoil.superproject.common.uploads.filescontent.tn.RouteTelegramReceiptDto.Fields;
import com.icicall.lukoil.superproject.upload.files.importer.impl.DtoValidationStrategy;
import com.icicall.lukoil.superproject.upload.files.importer.utils.ConversionUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.ResourceBundle;

import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.MISSING_REQUIRED_FIELD;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.UNPROCESSED_DTO;
import static java.text.MessageFormat.format;

@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TransshipmentActValidationStrategy implements DtoValidationStrategy<RouteTelegramReceiptDto> {
    ResourceBundle bundle;
    Map<MessageType, List<String>> messages;

    @Override
    public void validate(RouteTelegramReceiptDto dto, UploadResult.Builder status) {
        if (isTotalRow(dto)) {
            status.addInfo(bundle.getString(UNPROCESSED_DTO));
            status.skip();
            return;
        }

        if (!StringUtils.hasText(dto.getReceiptActNumber())) {
            val message = format(bundle.getString(MISSING_REQUIRED_FIELD), Fields.receiptActNumber)
                    + ", "
                    + format(bundle.getString("lineNumber"), String.valueOf(dto.getLineNumber()));

            messages.computeIfAbsent(MessageType.MISSING_REQUIRED_FIELDS, k -> new ArrayList<>())
                    .add(message);

            status.addError(UploadResult.Category.MISSING_REQUIRED_FIELDS, Fields.receiptActNumber, null, message);
        }

        if (!StringUtils.hasText(dto.getReceiptActDate())
                || ConversionUtils.convertUploadedToDate(dto.getReceiptActDate()) == null) {
            val message = format(bundle.getString(MISSING_REQUIRED_FIELD), Fields.receiptActDate)
                    + ", "
                    + format(bundle.getString("lineNumber"), String.valueOf(dto.getLineNumber()));

            messages.computeIfAbsent(MessageType.MISSING_REQUIRED_FIELDS, k -> new ArrayList<>())
                    .add(message);

            status.addError(UploadResult.Category.MISSING_REQUIRED_FIELDS,
                    Fields.receiptActDate,
                    dto.getReceiptActDate(),
                    message);
        }

        if (!StringUtils.hasText(dto.getRouteTelegram())) {
            val message = format(bundle.getString(MISSING_REQUIRED_FIELD), Fields.routeTelegram)
                    + ", "
                    + format(bundle.getString("lineNumber"), String.valueOf(dto.getLineNumber()));

            messages.computeIfAbsent(MessageType.MISSING_REQUIRED_FIELDS, k -> new ArrayList<>())
                    .add(message);

            status.addError(UploadResult.Category.MISSING_REQUIRED_FIELDS, Fields.routeTelegram, null, message);
        }

        if (!StringUtils.hasText(dto.getValue())) {
            val message = format(bundle.getString(MISSING_REQUIRED_FIELD), Fields.value)
                    + ", "
                    + format(bundle.getString("lineNumber"), String.valueOf(dto.getLineNumber()));

            messages.computeIfAbsent(MessageType.MISSING_REQUIRED_FIELDS, k -> new ArrayList<>())
                    .add(message);

            status.addError(UploadResult.Category.MISSING_REQUIRED_FIELDS, Fields.value, null, message);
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
