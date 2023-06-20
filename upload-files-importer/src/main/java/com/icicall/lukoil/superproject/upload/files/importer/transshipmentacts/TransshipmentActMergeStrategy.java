package com.icicall.lukoil.superproject.upload.files.importer.transshipmentacts;

import com.icicall.ideal.integrator.importer.api.DtoMergeStrategy;
import com.icicall.ideal.integrator.importer.api.Status.Builder;
import com.icicall.lukoil.superproject.application.materialtechnicalresources.MaterialTechnicalResourceService;
import com.icicall.lukoil.superproject.application.routenodes.RouteNodeService;
import com.icicall.lukoil.superproject.application.shipmentconditions.ShipmentConditionService;
import com.icicall.lukoil.superproject.application.transportationorders.TransportationOrderService;
import com.icicall.lukoil.superproject.application.uoms.UomService;
import com.icicall.lukoil.superproject.common.KsssCodeConstants;
import com.icicall.lukoil.superproject.common.uploads.filescontent.RouteTelegramReceiptDto;
import com.icicall.lukoil.superproject.common.web.externalencodingdictionaries.ExternalEncodingDictionaryBelonging;
import com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderSearchCriteria;
import com.icicall.lukoil.superproject.domain.main.Amount;
import com.icicall.lukoil.superproject.domain.main.enums.CargoType;
import com.icicall.lukoil.superproject.domain.main.materialtechnicalresources.MaterialTechnicalResource;
import com.icicall.lukoil.superproject.domain.main.planbatches.PlanBatch;
import com.icicall.lukoil.superproject.domain.main.routenodes.RouteNode;
import com.icicall.lukoil.superproject.domain.main.shipmentconditions.ShipmentCondition;
import com.icicall.lukoil.superproject.domain.main.transportationorders.TransportationOrder;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.Operation;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentAct;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentActPosition;
import com.icicall.lukoil.superproject.domain.main.uoms.Uom;
import com.icicall.lukoil.superproject.upload.files.importer.utils.ConversionUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.util.Optionals;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Year;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.Set;

import static com.icicall.lukoil.superproject.common.KsssCodeConstants.ShipmentCondition.PIPE;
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

        ShipmentCondition shipmentCondition = shipmentConditionService.findByCode(PIPE).get();
        entity.setShipmentCondition(shipmentCondition);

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

        Optional<RouteNode> foundTransshipmentPoint =
                Optionals.firstNonEmpty(() -> Optional.ofNullable(planBatch.getDestinationPoint()),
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

        Uom uom = uomService.findByCode(KsssCodeConstants.Uom.TON).get();
        BigDecimal amount = ConversionUtils.convertToExistBigDecimal(dto.getValue())
                .divide(ConversionUtils.THOUSAND, 3, RoundingMode.HALF_UP);

        entity.setAmounts(Set.of(new Amount(amount, uom)));

        TransshipmentActPosition position = new TransshipmentActPosition();
        position.setTransshipmentAct(entity);
        position.setPlanBatch(planBatch);
        position.setAmounts(Set.of(new Amount(amount, uom)));

        entity.getPositions().add(position);
    }
}
