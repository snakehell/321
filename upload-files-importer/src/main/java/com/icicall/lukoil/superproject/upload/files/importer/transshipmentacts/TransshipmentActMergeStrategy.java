package com.icicall.lukoil.superproject.upload.files.importer.transshipmentacts;

import com.icicall.ideal.integrator.importer.api.DtoMergeStrategy;
import com.icicall.ideal.integrator.importer.api.Status.Builder;
import com.icicall.lukoil.superproject.application.materialtechnicalresources.MaterialTechnicalResourceService;
import com.icicall.lukoil.superproject.application.routenodes.RouteNodeService;
import com.icicall.lukoil.superproject.application.shipmentconditions.ShipmentConditionService;
import com.icicall.lukoil.superproject.application.transportationorders.TransportationOrderFieldMapper;
import com.icicall.lukoil.superproject.application.transportationorders.TransportationOrderService;
import com.icicall.lukoil.superproject.application.transshipmentacttypes.TransshipmentActTypes;
import com.icicall.lukoil.superproject.application.uoms.UomService;
import com.icicall.lukoil.superproject.common.uploads.filescontent.tn.RouteTelegramReceiptDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.ActionType;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActTypeSearchCriteria;
import com.icicall.lukoil.superproject.common.web.externalencodingdictionaries.ExternalEncodingDictionaryBelonging;
import com.icicall.lukoil.superproject.common.web.shipmentconditions.ShipmentConditionDto;
import com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderSearchCriteria;
import com.icicall.lukoil.superproject.domain.main.Amount;
import com.icicall.lukoil.superproject.domain.main.Approval;
import com.icicall.lukoil.superproject.domain.main.enums.CargoType;
import com.icicall.lukoil.superproject.domain.main.materialtechnicalresources.MaterialTechnicalResource;
import com.icicall.lukoil.superproject.domain.main.planbatches.PlanBatch;
import com.icicall.lukoil.superproject.domain.main.routenodes.RouteNode;
import com.icicall.lukoil.superproject.domain.main.shipmentconditions.ShipmentCondition;
import com.icicall.lukoil.superproject.domain.main.transportationorders.TransportationOrder;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.Operation;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentAct;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentActPosition;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentActType;
import com.icicall.lukoil.superproject.domain.main.uoms.Uom;
import com.icicall.lukoil.superproject.upload.files.importer.utils.ConversionUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.springframework.data.util.Optionals;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Year;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.ResourceBundle;

import static com.icicall.lukoil.superproject.common.KsssCodeConstants.ShipmentCondition.PIPE;
import static com.icicall.lukoil.superproject.common.KsssCodeConstants.Uom.TON;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.UNKNOWN_OBJECT_CODE;
import static java.text.MessageFormat.format;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TransshipmentActMergeStrategy implements DtoMergeStrategy<RouteTelegramReceiptDto, TransshipmentAct> {
    ResourceBundle filesImporterMessagesBundle;
    ShipmentConditionService shipmentConditionService;
    TransportationOrderService transportationOrderService;
    MaterialTechnicalResourceService mtrService;
    RouteNodeService routeNodeService;
    UomService uomService;
    TransshipmentActTypes transshipmentActTypes;
    TransportationOrderFieldMapper transportationOrderFieldMapper;

    @Override
    public void merge(RouteTelegramReceiptDto dto, TransshipmentAct entity, Builder<TransshipmentAct> status) {
        if (StringUtils.hasText(dto.getReceiptActNumber())) {
            entity.setNumber(dto.getReceiptActNumber().trim());
        }

        if (StringUtils.hasText(dto.getReceiptActDate())) {
            entity.setDate(LocalDate.from(LocalDateTime.parse(dto.getReceiptActDate())));
        }

        entity.setOperation(Operation.RECEIPT);
        entity.setCargoType(CargoType.OIL_PRODUCT);
        entity.setApproval(new Approval());

        ShipmentCondition shipmentCondition = shipmentConditionService.findByCode(PIPE)
                .orElseThrow(() -> new NoSuchElementException("No shipment condition found with code " + PIPE));
        entity.setShipmentCondition(shipmentCondition);

        entity.setActType(resolveTransshipmentActType(shipmentCondition));

        Optional<TransportationOrder> foundTransportationOrder =
                transportationOrderService.find(TransportationOrderSearchCriteria.builder()
                        .routeTelegramNumber(dto.getRouteTelegram().trim())
                        .routeTelegramPeriod(Year.from(entity.getDate()))
                        .build());
        if (foundTransportationOrder.isEmpty()) {
            status.addValidationError(RouteTelegramReceiptDto.Fields.routeTelegram,
                    format(filesImporterMessagesBundle.getString(UNKNOWN_OBJECT_CODE), dto.getRouteTelegram()));
            return;
        }

        TransportationOrder transportationOrder = foundTransportationOrder.get();
        PlanBatch planBatch = transportationOrder.getPlanBatch();

        Optional<MaterialTechnicalResource> foundMaterial =
                Optionals.firstNonEmpty(() -> Optional.ofNullable(planBatch.getMaterial()),
                        () -> Optional.ofNullable(dto.getMaterialTechnicalResource())
                                .map(String::trim)
                                .flatMap(s -> mtrService.findByCode(s, ExternalEncodingDictionaryBelonging.TN)));
        if (foundMaterial.isPresent()) {
            entity.setMaterial(foundMaterial.get());
        } else {
            status.addValidationError(RouteTelegramReceiptDto.Fields.materialTechnicalResource,
                    format(filesImporterMessagesBundle.getString(UNKNOWN_OBJECT_CODE),
                            dto.getMaterialTechnicalResource()));
        }

        Optional<RouteNode> foundTransshipmentPoint = Optionals.firstNonEmpty(
                () -> transportationOrderFieldMapper.defineDestinationPoint(foundTransportationOrder.get()),
                () -> Optional.ofNullable(dto.getDestinationPoint())
                        .map(String::trim)
                        .flatMap(s -> routeNodeService.findByCode(s, ExternalEncodingDictionaryBelonging.TN)));
        if (foundTransshipmentPoint.isPresent()) {
            entity.setTransshipmentPoint(foundTransshipmentPoint.get());
            entity.setDestinationPoint(entity.getTransshipmentPoint());
        } else {
            status.addValidationError(RouteTelegramReceiptDto.Fields.destinationPoint,
                    format(filesImporterMessagesBundle.getString(UNKNOWN_OBJECT_CODE), dto.getDestinationPoint()));
        }

        Uom uom = uomService.findByCode(TON)
                .orElseThrow(() -> new NoSuchElementException("No uom found with code " + TON));
        BigDecimal amount = ConversionUtils.convertToExistBigDecimal(dto.getValue())
                .divide(ConversionUtils.THOUSAND, 3, RoundingMode.HALF_UP);

        entity.setAmount(new Amount(amount, uom));
        entity.setDocumentValue(amount);

        TransshipmentActPosition position = new TransshipmentActPosition();
        position.setTransshipmentAct(entity);
        position.setPlanBatch(planBatch);
        position.setAmount(new Amount(amount, uom));

        entity.getPositions().add(position);
    }

    private TransshipmentActType resolveTransshipmentActType(ShipmentCondition shipmentCondition) {
        val shipmentConditionFilter = ShipmentConditionDto.builder()
                .id(shipmentCondition.getId())
                .code(shipmentCondition.getCode())
                .build();

        val searchCriteria = TransshipmentActTypeSearchCriteria.builder()
                .actionType(ActionType.RECEIPT)
                .shipmentCondition(shipmentConditionFilter)
                .outside(false)
                .build();

        return transshipmentActTypes.find(searchCriteria)
                .orElseThrow(() -> new NoSuchElementException(
                        String.format("No act type found with action type %s and shipment condition %s",
                                ActionType.RECEIPT,
                                shipmentCondition.getCode())));
    }
}
