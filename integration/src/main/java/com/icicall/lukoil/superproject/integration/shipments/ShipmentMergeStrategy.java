package com.icicall.lukoil.superproject.integration.shipments;

import com.icicall.ideal.integrator.importer.api.DtoMergeStrategy;
import com.icicall.ideal.integrator.importer.api.Status;
import com.icicall.lukoil.superproject.application.counterparties.CounterpartyService;
import com.icicall.lukoil.superproject.application.materialtechnicalresources.MaterialTechnicalResourceService;
import com.icicall.lukoil.superproject.application.routenodes.RouteNodeService;
import com.icicall.lukoil.superproject.application.shipmentconditions.ShipmentConditionService;
import com.icicall.lukoil.superproject.application.tankers.TankerService;
import com.icicall.lukoil.superproject.application.utils.Constants;
import com.icicall.lukoil.superproject.common.KsssCodeConstants.ShipmentCondition;
import com.icicall.lukoil.superproject.common.tankers.TankerSearchCriteria;
import com.icicall.lukoil.superproject.common.web.utils.StringUtils;
import com.icicall.lukoil.superproject.domain.main.counterparties.Counterparty;
import com.icicall.lukoil.superproject.domain.main.enums.SalesMarket;
import com.icicall.lukoil.superproject.domain.main.materialtechnicalresources.MaterialTechnicalResource;
import com.icicall.lukoil.superproject.domain.main.shipments.Shipment;
import com.icicall.lukoil.superproject.domain.main.tankers.Tanker;
import com.icicall.lukoil.superproject.integration.utils.ExternalCodeUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import java.math.RoundingMode;
import java.util.Objects;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.function.Consumer;
import java.util.function.Function;

import static com.icicall.lukoil.superproject.integration.utils.MessageKeys.UNKNOWN_OBJECT_CODE;
import static java.text.MessageFormat.format;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ShipmentMergeStrategy implements DtoMergeStrategy<ShipmentDto, Shipment> {
    ResourceBundle messagesBundle;
    MaterialTechnicalResourceService mtrService;
    RouteNodeService routeNodeService;
    CounterpartyService counterpartyService;
    ShipmentConditionService shipmentConditionService;
    TankerService tankerService;

    @Override
    public void merge(ShipmentDto dto, Shipment entity, Status.Builder<Shipment> status) {
        entity.setCode(dto.getCode());
        entity.setShipmentOrder(dto.getOrderNumber());
        entity.setShipmentRequest(dto.getTransportationOrder());
        entity.setShipmentRequestPosition(dto.getTransportationOrderPosition());
        entity.setShipmentOrderPosition(dto.getOrderCode());
        entity.setShipmentDate(dto.getDate());
        entity.setCcd(dto.getCcd());

        Optional<MaterialTechnicalResource> materialTechnicalResource = mtrService.findByCode(dto.getProductCode());
        if (materialTechnicalResource.isPresent()) {
            entity.setMaterialTechnicalResource(materialTechnicalResource.get());
        } else {
            status.addValidationError("materialCode",
                    format(messagesBundle.getString(UNKNOWN_OBJECT_CODE), dto.getProductCode()));
        }

        entity.setSalesMarket(StringUtils.isBlank(dto.getSalesMarket())
                    ? null
                    : SalesMarket.valueOf(dto.getSalesMarket()));

        entity.setWeight(dto.getNetWeight() != null
                    ? dto.getNetWeight().setScale(3, RoundingMode.HALF_UP)
                    : dto.getWeight());

        entity.setNetWeight(dto.getNetWeight());
        entity.setWeightWithImpurities(dto.getWeight());
        entity.setWeightUomCode(StringUtils.strip(dto.getWeightUom()));
        entity.setNetWeightUomCode(StringUtils.strip(dto.getNetWeightUomCode()));
        entity.setQuantity(dto.getQuantity());
        entity.setWaybillNumber(dto.getWaybillNumber());
        entity.setVehicleNumber(dto.getVehicleNumber());
        entity.setMoveCategory(dto.getFlowCategory());

        validateAndSetValue(dto.getShipmentConditionTypeCode(),
                shipmentConditionService::findByCode,
                entity::setShipmentCondition,
                "shipmentConditionCode",
                status);

        validateAndSetValue(dto.getDepartureStationCode(),
                routeNodeService::findByCode,
                entity::setDepartureStation,
                "departureStationCode",
                status);

        validateAndSetValue(dto.getDestinationStationCode(),
                routeNodeService::findByCode,
                entity::setDestinationStation,
                "destinationStationCode",
                status);

        Optional<Counterparty> refinery = counterpartyService.findByCode(dto.getRefineryCode());
        if (refinery.isPresent()) {
            entity.setRefinery(refinery.get());
        } else {
            status.addValidationError("refineryCode",
                    format(messagesBundle.getString(UNKNOWN_OBJECT_CODE), dto.getRefineryCode()));
        }

        validateAndSetValue(dto.getShipperCode(),
                counterpartyService::findByCode,
                entity::setShipper,
                "shipperCode",
                status);

        validateAndSetValue(dto.getConsigneeCode(),
                counterpartyService::findByCode,
                entity::setConsignee,
                "consigneeCode",
                status);

        validateAndSetValue(ExternalCodeUtils.normaliseCode(dto.getForwarderCode()),
                counterpartyService::findByCode,
                entity::setForwarder,
                "forwarderCode",
                status);

        validateAndSetValue(dto.getOwnerCode(),
                counterpartyService::findByCode,
                entity::setResourceOwner,
                "resourceOwnerCode",
                status);

        entity.setConfirmed(dto.isConfirmed());

        validateAndSetValue(dto.getPayerCode(),
                counterpartyService::findByCode,
                entity::setPayer,
                "payerCode",
                status);

        entity.setCertificateOfQuality(dto.getCertificateOfQuality());
        entity.setTicketCode(dto.getTicketCode());
        entity.setRouteTelegramNumber(dto.getRouteTelegramNumber());
        entity.setOrderNumberLukoil(dto.getOrderNumberLukoil());
        entity.setOrderPositionLukoil(dto.getOrderPositionLukoil());

        validateAndSetValue(dto.getBorderCrossingStationCode(),
                routeNodeService::findByCode,
                entity::setBorderCrossingStation,
                "borderCrossingStationCode",
                status);

        entity.setShippingDate(dto.getShipmentDate());
        entity.setSystemSender(dto.getSystemSender());
        entity.setContractNumber(dto.getContractNumber());

        Tanker tanker;
        if (entity.getShipmentCondition() != null
                && Objects.equals(ShipmentCondition.RIVER, entity.getShipmentCondition().getCode())) {
            //Если танкер не найден по параметрам, то останется то, что было указано ранее
            tanker = Optional.ofNullable(entity.getVehicleNumber())
                    .filter(s -> !StringUtils.isBlank(s))
                    .map(vehicleNumber -> TankerSearchCriteria.builder()
                            .name(vehicleNumber.trim())
                            .subSubType(Constants.TANKER_COASTAL_SUB_SUB_TYPE)
                            .tankerNameSearchDate(entity.getShipmentDate())
                            .searchByActiveName(false)
                            .build())
                    .flatMap(tankerService::find)
                    .orElseGet(entity::getTanker);
        } else {
            tanker = null;
        }

        entity.setTanker(tanker);
    }

    private <T> void validateAndSetValue(String field,
                                         Function<String, Optional<T>> findValue,
                                         Consumer<T> setValue,
                                         String fieldName,
                                         Status.Builder<Shipment> status) {

        if (StringUtils.isBlank(field)) {
            setValue.accept(null);
            return;
        }

        Optional<T> value = findValue.apply(field);
        if (value.isPresent()) {
            setValue.accept(value.get());
        } else {
            status.addValidationError(fieldName, format(messagesBundle.getString(UNKNOWN_OBJECT_CODE), field));
        }
    }
}
