package com.icicall.lukoil.superproject.web.transshipmentacts.processing.uploads;

import com.icicall.lukoil.superproject.application.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeService;
import com.icicall.lukoil.superproject.application.routenodes.RouteNodeService;
import com.icicall.lukoil.superproject.application.shipmentconditions.ShipmentConditionService;
import com.icicall.lukoil.superproject.application.shipments.ShipmentService;
import com.icicall.lukoil.superproject.application.transporthubs.TransportHubService;
import com.icicall.lukoil.superproject.application.uoms.UomService;
import com.icicall.lukoil.superproject.common.KsssCodeConstants;
import com.icicall.lukoil.superproject.common.uploads.filescontent.transshipment.TransshipmentActUploadDto;
import com.icicall.lukoil.superproject.common.utils.Cache;
import com.icicall.lukoil.superproject.common.web.enums.TransportationType;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeDto;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeSearchCriteria;
import com.icicall.lukoil.superproject.common.web.shipmentconditions.ShipmentConditionDto;
import com.icicall.lukoil.superproject.common.web.shipments.ShipmentDto;
import com.icicall.lukoil.superproject.common.web.shipments.ShipmentSearchCriteria;
import com.icicall.lukoil.superproject.common.web.uoms.UomDto;
import com.icicall.lukoil.superproject.common.web.utils.StringUtils;
import com.icicall.lukoil.superproject.upload.files.importer.utils.ConversionUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.util.Optionals;
import org.springframework.data.util.Pair;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.common.web.cargomovement.CargoType.OIL_PRODUCT;
import static com.icicall.lukoil.superproject.common.web.utils.StringUtils.strip;
import static java.util.Comparator.naturalOrder;
import static java.util.Comparator.nullsLast;
import static java.util.Comparator.reverseOrder;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class TransshipmentActUploadDtoConverter {
    ShipmentConditionService shipmentConditionService;
    MaterialTechnicalResourceNodeService mtrService;
    UomService uomService;
    ShipmentService shipmentService;
    TransportHubService transportHubService;
    RouteNodeService routeNodeService;

    public Collection<ConvertedData> convert(Collection<TransshipmentActUploadDto> transshipmentActUploadDtos) {
        Cache<String, UomDto> uoms = new Cache<>(uomService::getByCode);
        Cache<String, ShipmentConditionDto> shipmentConditions =
                new Cache<>(shipmentConditionService::getByCode);
        Cache<Pair<RouteNodeDto, String>, RouteNodeDto> transportHubUnits =
                new Cache<>(pair ->
                        transportHubService.findTransshipmentUnitFor(pair.getFirst(), pair.getSecond(), OIL_PRODUCT)
                                .orElse(pair.getFirst()));
        Cache<String, RouteNodeDto> ports = new Cache<>(name -> routeNodeService.find(RouteNodeSearchCriteria.builder()
                        .transportationType(TransportationType.WATER)
                        .name(name)
                        .onlyActive(true)
                        .build())
                .orElse(null));
        Cache<String, RouteNodeDto> routeNodes = new Cache<>(code -> routeNodeService.findDtoByCode(code).orElse(null));
        Cache<String, MaterialTechnicalResourceNodeDto> materials =
                new Cache<>(code -> mtrService.findByCode(code).orElse(null));

        return Optional.ofNullable(transshipmentActUploadDtos)
                .orElseGet(Collections::emptyList)
                .stream()
                .map(dto -> convertDto(dto, uoms, shipmentConditions, transportHubUnits, ports, routeNodes, materials))
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    private ConvertedData convertDto(TransshipmentActUploadDto dto,
                                     Cache<String, UomDto> uoms,
                                     Cache<String, ShipmentConditionDto> shipmentConditions,
                                     Cache<Pair<RouteNodeDto, String>, RouteNodeDto> transportHubUnits,
                                     Cache<String, RouteNodeDto> ports,
                                     Cache<String, RouteNodeDto> routeNodes,
                                     Cache<String, MaterialTechnicalResourceNodeDto> materials) {
        boolean enabledFifo = extractBoolean(dto.getEnabledFifo(), false);

        boolean strictSelectionFailed = !enabledFifo
                && StringUtils.isBlank(dto.getVehicleNumber())
                && StringUtils.isBlank(dto.getWaybillNumber())
                && StringUtils.isBlank(dto.getDrainActDate());

        boolean fifoSelectionFailed = enabledFifo
                && StringUtils.isBlank(dto.getCustomsCargoDeclaration())
                && StringUtils.isBlank(dto.getLoadingActDate());

        if (strictSelectionFailed || fifoSelectionFailed) {
            log.debug("Empty string #{}", dto.getLineNumber());
            return null;
        }

        Optional<UomDto> tonUom = uoms.find(KsssCodeConstants.Uom.TON);
        Optional<UomDto> uom = Optional.ofNullable(dto.getUomCode())
                .map(String::strip)
                .flatMap(uoms::find)
                .or(() -> tonUom);
        Optional<ShipmentConditionDto> shipmentCondition = Optional.ofNullable(dto.getShipmentConditionCode())
                .map(String::strip)
                .flatMap(shipmentConditions::find);

        LocalDate drainActDate = ConversionUtils.convertUploadedToDate(dto.getDrainActDate());
        String drainActNumber = strip(dto.getDrainActNumber());
        Optional<BigDecimal> drainActAmount = ConversionUtils.convertToBigDecimal(dto.getDrainAmount());
        LocalDate drainTillDate = ConversionUtils.convertUploadedToDate(dto.getDrainTillDate());
        Optional<ShipmentConditionDto> drainShipmentCondition = Optional.ofNullable(dto.getDrainShipmentConditionCode())
                .map(String::strip)
                .flatMap(shipmentConditions::find)
                .or(() -> shipmentCondition);

        LocalDate loadingActDate = ConversionUtils.convertUploadedToDate(dto.getLoadingActDate());
        String loadingActNumber = extractLoadingActNumber(dto);
        Optional<BigDecimal> loadingActAmount = ConversionUtils.convertToBigDecimal(dto.getLoadingAmount());
        Optional<ShipmentConditionDto> loadingShipmentCondition =
                Optional.ofNullable(dto.getLoadingShipmentConditionCode())
                        .map(String::strip)
                        .flatMap(shipmentConditions::find);

        String customsCargoDeclaration = StringUtils.strip(dto.getCustomsCargoDeclaration());

        List<ShipmentDto> shipments = shipmentCondition.map(ShipmentConditionDto::getId)
                .map(shipmentConditionFilter -> shipmentService.findDtos(
                        ShipmentSearchCriteria.builder()
                                .shippingDocumentNumber(dto.getWaybillNumber())
                                .vehicleNumber(dto.getVehicleNumber())
                                .shipmentConditionId(shipmentConditionFilter)
                                .shipmentDateTill(StringUtils.isBlank(dto.getWaybillNumber())
                                        ? drainActDate
                                        : null)
                                .customsCargoDeclaration(StringUtils.isBlank(dto.getWaybillNumber())
                                        ? customsCargoDeclaration
                                        : null)
                                .build()))
                .orElseGet(ArrayList::new);

        if (shipments.size() > 1) {
            shipments.removeIf(s -> !s.isConfirmed());
        }

        shipments.sort(Comparator.comparing(ShipmentDto::getShipmentDate, nullsLast(reverseOrder()))
                .thenComparing(ShipmentDto::getWaybillNumber, nullsLast(naturalOrder()))
                .thenComparing(ShipmentDto::getVehicleNumber, nullsLast(naturalOrder()))
                .thenComparing(s -> s.getMaterialTechnicalResource().getId())
                .thenComparing(ShipmentDto::getWeight, nullsLast(naturalOrder())));

        Optional<ShipmentDto> shipment = shipments.stream().findFirst();

        Optional<RouteNodeDto> loadingTransshipmentPoint = Optionals.firstNonEmpty(
                () -> Optional.ofNullable(strip(dto.getTransshipmentPointCode()))
                        .flatMap(routeNodes::find),
                () -> shipment.map(ShipmentDto::getDestinationStation)
                        .filter(ds -> loadingShipmentCondition.isPresent())
                        .flatMap(ds -> transportHubUnits.find(Pair.of(ds, loadingShipmentCondition.get().getCode()))));

        Optional<RouteNodeDto> loadingTransshipmentPointToReceipt = Optional.ofNullable(dto.getTransshipmentPointCode())
                .map(StringUtils::strip)
                .filter(p -> enabledFifo)
                .filter(p -> drainShipmentCondition.isPresent())
                .flatMap(routeNodes::find)
                .flatMap(p -> transportHubUnits.find(Pair.of(p, drainShipmentCondition.get().getCode())));

        Optional<RouteNodeDto> loadingDestinationPoint = Optional.ofNullable(dto.getDestinationPortCode())
                .map(StringUtils::strip)
                .flatMap(ports::find);
        Optional<MaterialTechnicalResourceNodeDto> loadingMaterial = Optional.ofNullable(strip(dto.getMaterialCode()))
                .flatMap(materials::find)
                .or(() -> shipment.map(ShipmentDto::getMaterialTechnicalResource));

        LocalDate cargoManifestStampDate = ConversionUtils.convertUploadedToDate(dto.getCargoManifestStampDate());

        LocalDate loadingOrderDate = ConversionUtils.convertUploadedToDate(dto.getLoadingInstructionDate());
        String loadingOrderNumber = strip(dto.getLoadingInstruction());

        String tankerName = extractTankerName(dto);

        boolean enabledDrainActUpdates = extractBoolean(dto.getEnabledDrainActUpdates(), true);
        boolean enabledLoadingActUpdates = extractBoolean(dto.getEnabledLoadingActUpdates(), true);
        boolean enabledFullDrain = extractBoolean(dto.getEnabledFullDrain(), false);

        return ConvertedData.builder()
                .dto(dto)
                .enabledFifo(enabledFifo)
                .shipment(shipment.orElse(null))
                .shipments(shipments)
                .shipmentCondition(shipmentCondition.orElse(null))
                .tonUom(tonUom.orElse(null))
                .uom(uom.orElse(null))
                .drainActDate(drainActDate)
                .drainActNumber(drainActNumber)
                .drainActAmount(drainActAmount.orElse(null))
                .drainTillDate(drainTillDate)
                .drainShipmentCondition(drainShipmentCondition.orElse(null))
                .enabledDrainActUpdates(enabledDrainActUpdates)
                .enabledFullDrain(enabledFullDrain)
                .loadingActDate(loadingActDate)
                .loadingActNumber(loadingActNumber)
                .loadingActAmount(loadingActAmount.orElse(null))
                .loadingShipmentCondition(loadingShipmentCondition.orElse(null))
                .loadingTransshipmentPoint(loadingTransshipmentPoint.orElse(null))
                .loadingTransshipmentPointToReceipt(loadingTransshipmentPointToReceipt.orElse(null))
                .loadingDestinationPointCode(dto.getDestinationPortCode())
                .loadingDestinationPoint(loadingDestinationPoint.orElse(null))
                .loadingMaterial(loadingMaterial.orElse(null))
                .enabledLoadingActUpdates(enabledLoadingActUpdates)
                .cargoManifestStampDate(cargoManifestStampDate)
                .loadingOrderDate(loadingOrderDate)
                .loadingOrderNumber(loadingOrderNumber)
                .tankerName(tankerName)
                .loadingVehicleNumber(strip(dto.getLoadingVehicleNumber()))
                .build();
    }

    //TODO: try replace with regexp?
    private String extractTankerName(TransshipmentActUploadDto dto) {
        return Optionals.firstNonEmpty(
                () -> Optional.ofNullable(dto.getLoadingVehicleNumber()).map(StringUtils::strip),
                () -> Optional.ofNullable(dto.getLoadingActNumberData())
                        .map(s -> s.lastIndexOf("("))
                        .filter(idx -> idx > 0)
                        .map(idx -> dto.getLoadingActNumberData().substring(0, idx))
                        .map(StringUtils::strip),
                () -> Optional.ofNullable(dto.getLoadingActNumberData()).map(StringUtils::strip))
            .map(StringUtils::strip)
            .map(String::toUpperCase)
            .orElse(null);
    }

    private String extractLoadingActNumber(TransshipmentActUploadDto dto) {
        String loadingActNumber = strip(dto.getLoadingActNumber());
        if (loadingActNumber == null) {
            return extractConsignmentNumber(dto);
        }
        return loadingActNumber;
    }

    //TODO: try replace with regexp?
    private String extractConsignmentNumber(TransshipmentActUploadDto dto) {
        if (StringUtils.isBlank(dto.getLoadingActNumberData())) {
            return null;
        }
        int idx = dto.getLoadingActNumberData().lastIndexOf("(");
        String consignmentNumber = idx > 0
                ? dto.getLoadingActNumberData().substring(idx + 1)
                : "";

        idx = consignmentNumber.indexOf(")");
        if (idx > 0) {
            consignmentNumber = consignmentNumber.substring(0, idx);
        }
        return strip(consignmentNumber);
    }

    private boolean extractBoolean(String value, boolean defaultValue) {
        return Optional.ofNullable(value)
                .map(StringUtils::strip)
                .map(Boolean::parseBoolean)
                .orElse(defaultValue);
    }
}
