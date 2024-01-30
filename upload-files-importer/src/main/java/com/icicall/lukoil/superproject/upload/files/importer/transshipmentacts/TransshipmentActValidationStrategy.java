package com.icicall.lukoil.superproject.upload.files.importer.transshipmentacts;

import com.icicall.ideal.integrator.importer.api.DtoValidationStrategy;
import com.icicall.ideal.integrator.importer.api.Status;
import com.icicall.lukoil.superproject.application.routenodes.RouteNodeService;
import com.icicall.lukoil.superproject.application.shipmentconditions.ShipmentConditionService;
import com.icicall.lukoil.superproject.application.transportationorders.TransportationOrderFieldMapper;
import com.icicall.lukoil.superproject.application.transportationorders.TransportationOrderService;
import com.icicall.lukoil.superproject.application.transshipmentacts.TransshipmentActService;
import com.icicall.lukoil.superproject.common.KsssCodeConstants.ShipmentCondition;
import com.icicall.lukoil.superproject.common.uploads.filescontent.tn.RouteTelegramReceiptDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.ActionType;
import com.icicall.lukoil.superproject.common.web.cargomovement.Operation;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActSearchCriteria;
import com.icicall.lukoil.superproject.common.web.externalencodingdictionaries.ExternalEncodingDictionaryBelonging;
import com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderSearchCriteria;
import com.icicall.lukoil.superproject.domain.main.routenodes.RouteNode;
import com.icicall.lukoil.superproject.domain.main.transportationorders.TransportationOrder;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.springframework.data.util.Optionals;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Year;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.UUID;

import static com.icicall.lukoil.superproject.common.web.cargomovement.CargoType.OIL_PRODUCT;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.ALREADY_EXISTS;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.REQUIRED_FIELD;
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
    TransportationOrderService transportationOrderService;
    TransportationOrderFieldMapper transportationOrderFieldMapper;

    @Override
    public void validate(RouteTelegramReceiptDto dto, Status.Builder status) {
        if (isTotalRow(dto)) {
            status.addSystemError(filesImporterMessagesBundle.getString(UNPROCESSED_DTO));
            return;
        }

        if (!StringUtils.hasText(dto.getReceiptActNumber())) {
            status.addValidationError(RouteTelegramReceiptDto.Fields.receiptActNumber,
                    filesImporterMessagesBundle.getString(REQUIRED_FIELD));
        }

        if (!StringUtils.hasText(dto.getReceiptActDate())) {
            status.addValidationError(RouteTelegramReceiptDto.Fields.receiptActDate,
                    filesImporterMessagesBundle.getString(REQUIRED_FIELD));
        }

        if (!StringUtils.hasText(dto.getRouteTelegram())) {
            status.addValidationError(RouteTelegramReceiptDto.Fields.routeTelegram,
                    filesImporterMessagesBundle.getString(REQUIRED_FIELD));
            return;
        }

        val actDate = LocalDate.from(LocalDateTime.parse(dto.getReceiptActDate()));

        Optional<TransportationOrder> foundTransportationOrder =
                transportationOrderService.find(TransportationOrderSearchCriteria.builder()
                        .routeTelegramNumber(dto.getRouteTelegram().trim())
                        .routeTelegramPeriod(Year.from(actDate))
                        .build());
        if (foundTransportationOrder.isEmpty()) {
            status.addValidationError(RouteTelegramReceiptDto.Fields.routeTelegram,
                    format(filesImporterMessagesBundle.getString(UNKNOWN_OBJECT_CODE), dto.getRouteTelegram()));
            return;
        }

        Optional<RouteNode> transshipmentPoint = Optionals.firstNonEmpty(
                () -> transportationOrderFieldMapper.defineDestinationPoint(foundTransportationOrder.get()),
                () -> Optional.ofNullable(dto.getDestinationPoint())
                        .map(String::trim)
                        .flatMap(s -> routeNodeService.findByCode(s, ExternalEncodingDictionaryBelonging.TN))
        );

        if (transshipmentPoint.isEmpty()) {
            status.addValidationError(RouteTelegramReceiptDto.Fields.destinationPoint,
                    format(filesImporterMessagesBundle.getString(UNKNOWN_OBJECT_CODE), dto.getDestinationPoint()));
            return;
        }

        UUID pipeShipmentConditionFilter = shipmentConditionService.getByCode(ShipmentCondition.PIPE).getId();

        boolean actExists = transshipmentActService.isExists(
                TransshipmentActSearchCriteria.builder()
                        .number(dto.getReceiptActNumber().trim())
                        .operation(Operation.RECEIPT)
                        .actionType(ActionType.RECEIPT)
                        .cargoType(OIL_PRODUCT)
                        .actDate(actDate)
                        .transshipmentPointId(transshipmentPoint.get().getId())
                        .shipmentConditionId(pipeShipmentConditionFilter)
                        .build());

        if (actExists) {
            status.addSystemError(filesImporterMessagesBundle.getString(ALREADY_EXISTS));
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
