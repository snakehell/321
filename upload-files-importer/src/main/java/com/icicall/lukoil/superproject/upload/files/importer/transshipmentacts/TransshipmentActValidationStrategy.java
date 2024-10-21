package com.icicall.lukoil.superproject.upload.files.importer.transshipmentacts;

import com.icicall.lukoil.superproject.application.routenodes.RouteNodeService;
import com.icicall.lukoil.superproject.application.shipmentconditions.ShipmentConditionService;
import com.icicall.lukoil.superproject.application.shippingdocuments.ShippingDocumentFieldHandler;
import com.icicall.lukoil.superproject.application.shippingdocuments.ShippingDocumentService;
import com.icicall.lukoil.superproject.application.transshipmentacts.TransshipmentActService;
import com.icicall.lukoil.superproject.common.KsssCodeConstants.ShipmentCondition;
import com.icicall.lukoil.superproject.common.uploads.UploadResult;
import com.icicall.lukoil.superproject.common.uploads.filescontent.tn.RouteTelegramReceiptDto;
import com.icicall.lukoil.superproject.common.uploads.filescontent.tn.RouteTelegramReceiptDto.Fields;
import com.icicall.lukoil.superproject.common.web.cargomovement.ActionType;
import com.icicall.lukoil.superproject.common.web.cargomovement.Operation;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActSearchCriteria;
import com.icicall.lukoil.superproject.common.web.externalencodingdictionaries.ExternalEncodingDictionaryBelonging;
import com.icicall.lukoil.superproject.common.web.shippingdocuments.ShippingDocumentSearchCriteria;
import com.icicall.lukoil.superproject.domain.main.routenodes.RouteNode;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.ShippingDocument;
import com.icicall.lukoil.superproject.upload.files.importer.impl.DtoValidationStrategy;
import com.icicall.lukoil.superproject.upload.files.importer.utils.ConversionUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.springframework.data.util.Optionals;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.time.Year;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.UUID;

import static com.icicall.lukoil.superproject.common.web.cargomovement.CargoType.OIL_PRODUCT;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.ALREADY_EXISTS;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.MISSING_EXTERNAL_CODE_MAPPING;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.MISSING_REQUIRED_FIELD;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.UNKNOWN_OBJECT_CODE;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.UNPROCESSED_DTO;
import static java.text.MessageFormat.format;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TransshipmentActValidationStrategy implements DtoValidationStrategy<RouteTelegramReceiptDto> {
    ResourceBundle filesImporterMessagesBundle;
    TransshipmentActService transshipmentActService;
    ShipmentConditionService shipmentConditionService;
    RouteNodeService routeNodeService;
    ShippingDocumentService shippingDocumentService;
    ShippingDocumentFieldHandler shippingDocumentFieldHandler;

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

        if (!StringUtils.hasText(dto.getReceiptActDate())) {
            status.addError(UploadResult.Category.MISSING_REQUIRED_FIELDS,
                    Fields.receiptActDate,
                    null,
                    format(filesImporterMessagesBundle.getString(MISSING_REQUIRED_FIELD), Fields.receiptActDate));
        }

        if (!StringUtils.hasText(dto.getRouteTelegram())) {
            status.addError(UploadResult.Category.MISSING_REQUIRED_FIELDS,
                    Fields.routeTelegram,
                    null,
                    format(filesImporterMessagesBundle.getString(MISSING_REQUIRED_FIELD), Fields.routeTelegram));
        }

        if (status.hasErrors()) {
            return;
        }

        val actDate = ConversionUtils.convertUploadedToDate(dto.getReceiptActDate());

        Optional<ShippingDocument> foundShippingDocument = shippingDocumentService.find(
                ShippingDocumentSearchCriteria.builder()
                        .routeTelegramNumber(dto.getRouteTelegram().strip())
                        .routeTelegramPeriod(Year.from(actDate))
                        .build());

        if (foundShippingDocument.isEmpty()) {
            status.addError(UploadResult.Category.MISSING_ENTITY,
                    Fields.routeTelegram,
                    dto.getRouteTelegram(),
                    format(filesImporterMessagesBundle.getString(UNKNOWN_OBJECT_CODE), dto.getRouteTelegram()));
            return;
        }

        Optional<RouteNode> transshipmentPoint = Optionals.firstNonEmpty(
                () -> shippingDocumentFieldHandler.defineDestinationPoint(foundShippingDocument.get()),
                () -> Optional.ofNullable(dto.getDestinationPoint())
                        .map(String::trim)
                        .flatMap(s -> routeNodeService.findByCode(s, ExternalEncodingDictionaryBelonging.TN)));

        if (transshipmentPoint.isEmpty()) {
            status.addError(UploadResult.Category.MISSING_MAPPING,
                    Fields.destinationPoint,
                    dto.getDestinationPoint(),
                    format(filesImporterMessagesBundle.getString(MISSING_EXTERNAL_CODE_MAPPING),
                            dto.getDestinationPoint()));
            return;
        }

        UUID pipeShipmentConditionFilter = shipmentConditionService.getByCode(ShipmentCondition.PIPE).getId();

        boolean actExists = transshipmentActService.isExists(
                TransshipmentActSearchCriteria.builder()
                        .number(dto.getReceiptActNumber().strip())
                        .operation(Operation.RECEIPT)
                        .actionType(ActionType.RECEIPT)
                        .cargoType(OIL_PRODUCT)
                        .actDate(actDate)
                        .transshipmentPointId(transshipmentPoint.get().getId())
                        .shipmentConditionId(pipeShipmentConditionFilter)
                        .build());

        if (actExists) {
            status.addInfo(filesImporterMessagesBundle.getString(ALREADY_EXISTS));
            status.skip();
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
