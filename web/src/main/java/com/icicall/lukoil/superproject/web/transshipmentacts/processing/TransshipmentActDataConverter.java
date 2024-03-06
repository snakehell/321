package com.icicall.lukoil.superproject.web.transshipmentacts.processing;

import com.icicall.lukoil.superproject.application.materialtechnicalresources.MaterialTechnicalResourceService;
import com.icicall.lukoil.superproject.application.routenodes.RouteNodeService;
import com.icicall.lukoil.superproject.application.shipmentconditions.ShipmentConditionService;
import com.icicall.lukoil.superproject.application.shipments.ShipmentService;
import com.icicall.lukoil.superproject.application.transporthubs.TransportHubService;
import com.icicall.lukoil.superproject.application.uoms.UomService;
import com.icicall.lukoil.superproject.common.KsssCodeConstants;
import com.icicall.lukoil.superproject.common.uploads.filescontent.transshipment.TransshipmentActUploadDto;
import com.icicall.lukoil.superproject.common.utils.Cache;
import com.icicall.lukoil.superproject.common.web.enums.TransportationType;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeSearchCriteria;
import com.icicall.lukoil.superproject.common.web.shipments.ShipmentSearchCriteria;
import com.icicall.lukoil.superproject.domain.main.materialtechnicalresources.MaterialTechnicalResource;
import com.icicall.lukoil.superproject.domain.main.routenodes.RouteNode;
import com.icicall.lukoil.superproject.domain.main.shipmentconditions.ShipmentCondition;
import com.icicall.lukoil.superproject.domain.main.shipments.Shipment;
import com.icicall.lukoil.superproject.domain.main.uoms.Uom;
import com.icicall.lukoil.superproject.upload.files.importer.utils.ConversionUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.util.Optionals;
import org.springframework.data.util.Pair;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collection;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.domain.main.enums.CargoType.OIL_PRODUCT;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class TransshipmentActDataConverter {
    ShipmentConditionService shipmentConditionService;
    MaterialTechnicalResourceService mtrService;
    UomService uomService;
    ShipmentService shipmentService;
    TransportHubService transportHubService;
    RouteNodeService routeNodeService;

    public Collection<TransshipmentActData> convert(Collection<TransshipmentActUploadDto> transshipmentActUploadDtos) {
        Cache<String, Uom> uoms = new Cache<>(code -> uomService.findByCode(code).orElse(null));
        Cache<String, ShipmentCondition> shipmentConditions =
                new Cache<>(code -> shipmentConditionService.findByCode(code).orElse(null));
        Cache<Pair<RouteNode, String>, RouteNode> transportHubUnits =
                new Cache<>(pair ->
                        transportHubService.findTransshipmentUnitFor(pair.getFirst(), pair.getSecond(), OIL_PRODUCT)
                                .orElse(pair.getFirst()));
        Cache<String, RouteNode> ports = new Cache<>(name -> routeNodeService.find(RouteNodeSearchCriteria.builder()
                        .transportationType(TransportationType.WATER)
                        .name(name)
                        .onlyActive(true)
                        .build())
                .orElse(null));
        Cache<String, RouteNode> routeNodes = new Cache<>(code -> routeNodeService.findByCode(code).orElse(null));
        Cache<String, MaterialTechnicalResource> materials =
                new Cache<>(code -> mtrService.findByCode(code).orElse(null));

        return transshipmentActUploadDtos.stream()
                .map(dto -> convertDto(dto, uoms, shipmentConditions, transportHubUnits, ports, routeNodes, materials))
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    private TransshipmentActData convertDto(TransshipmentActUploadDto dto,
                                            Cache<String, Uom> uoms,
                                            Cache<String, ShipmentCondition> shipmentConditions,
                                            Cache<Pair<RouteNode, String>, RouteNode> transportHubUnits,
                                            Cache<String, RouteNode> ports,
                                            Cache<String, RouteNode> routeNodes,
                                            Cache<String, MaterialTechnicalResource> materials) {
        boolean enabledFifo = Boolean.parseBoolean(dto.getEnabledFifo());

        boolean strictSelectionFailed = !enabledFifo
                && !StringUtils.hasText(dto.getVehicleNumber())
                && !StringUtils.hasText(dto.getWaybillNumber())
                && !StringUtils.hasText(dto.getDrainActDate());

        boolean fifoSelectionFailed = enabledFifo
                && !StringUtils.hasText(dto.getCustomsCargoDeclaration())
                && !StringUtils.hasText(dto.getLoadingActDate());

        if (strictSelectionFailed || fifoSelectionFailed) {
            log.debug("Empty string #{}", dto.getLineNumber());
            return null;
        }

        Optional<Uom> tonUom = uoms.find(KsssCodeConstants.Uom.TON);
        Optional<Uom> uom = Optional.ofNullable(dto.getUomCode())
                .map(String::strip)
                .flatMap(uoms::find)
                .or(() -> tonUom);
        Optional<ShipmentCondition> shipmentCondition = Optional.ofNullable(dto.getShipmentConditionCode())
                .map(String::strip)
                .flatMap(shipmentConditions::find);

        LocalDate drainActDate = ConversionUtils.convertUploadedToDate(dto.getDrainActDate());
        String drainActNumber = strip(dto.getDrainActNumber());
        Optional<BigDecimal> drainActAmount = ConversionUtils.convertToBigDecimal(dto.getDrainAmount());
        Optional<ShipmentCondition> drainShipmentCondition = Optional.ofNullable(dto.getDrainShipmentConditionCode())
                .map(String::strip)
                .flatMap(shipmentConditions::find)
                .or(() -> shipmentCondition);

        LocalDate loadingActDate = ConversionUtils.convertUploadedToDate(dto.getLoadingActDate());
        String loadingActNumber = extractLoadingActNumber(dto);
        Optional<BigDecimal> loadingActAmount = ConversionUtils.convertToBigDecimal(dto.getLoadingAmount());
        Optional<ShipmentCondition> loadingShipmentCondition =
                Optional.ofNullable(dto.getLoadingShipmentConditionCode())
                        .map(String::strip)
                        .flatMap(shipmentConditions::find);

        String customsCargoDeclaration = Optional.ofNullable(dto.getCustomsCargoDeclaration())
                .map(String::strip)
                .filter(StringUtils::hasText)
                .orElse(null);

        Optional<Shipment> shipment = shipmentCondition.map(ShipmentCondition::getId)
                .flatMap(shipmentConditionFilter -> shipmentService.find(
                        ShipmentSearchCriteria.builder()
                                .shippingDocumentNumber(dto.getWaybillNumber())
                                .vehicleNumber(dto.getVehicleNumber())
                                .shipmentConditionId(shipmentConditionFilter)
                                .drainVolumeExist(!StringUtils.hasText(dto.getWaybillNumber()))
                                .drainDate(StringUtils.hasText(dto.getWaybillNumber())
                                        ? null
                                        : drainActDate)
                                .customsCargoDeclaration(StringUtils.hasText(dto.getWaybillNumber())
                                        ? null
                                        : customsCargoDeclaration)
                                .build()));

        Optional<RouteNode> loadingTransshipmentPoint = Optionals.firstNonEmpty(
                () -> Optional.ofNullable(strip(dto.getTransshipmentPointCode()))
                        .flatMap(routeNodes::find),
                () -> shipment.map(Shipment::getDestinationStation)
                        .filter(ds -> loadingShipmentCondition.isPresent())
                        .flatMap(ds -> transportHubUnits.find(Pair.of(ds, loadingShipmentCondition.get().getCode()))));

        Optional<RouteNode> loadingTransshipmentPointToReceipt = Optional.ofNullable(dto.getTransshipmentPointCode())
                .map(this::strip)
                .filter(p -> enabledFifo)
                .filter(p -> drainShipmentCondition.isPresent())
                .flatMap(routeNodes::find)
                .flatMap(p -> transportHubUnits.find(Pair.of(p, drainShipmentCondition.get().getCode())));

        Optional<RouteNode> loadingDestinationPoint = Optional.ofNullable(dto.getDestinationPortCode())
                .map(this::strip)
                .flatMap(ports::find);
        Optional<MaterialTechnicalResource> loadingMaterial = Optional.ofNullable(strip(dto.getMaterialCode()))
                .flatMap(materials::find)
                .or(() -> shipment.map(Shipment::getMaterialTechnicalResource));

        LocalDate cargoManifestStampDate = ConversionUtils.convertUploadedToDate(dto.getCargoManifestStampDate());

        LocalDate loadingOrderDate = ConversionUtils.convertUploadedToDate(dto.getLoadingInstructionDate());
        String loadingOrderNumber = strip(dto.getLoadingInstruction());

        String tankerName = extractTankerName(dto);

        return TransshipmentActData.builder()
                .dto(dto)
                .enabledFifo(enabledFifo)
                .shipment(shipment.orElse(null))
                .shipmentCondition(shipmentCondition.orElse(null))
                .tonUom(tonUom.orElse(null))
                .uom(uom.orElse(null))
                .drainActDate(drainActDate)
                .drainActNumber(drainActNumber)
                .drainActAmount(drainActAmount.orElse(null))
                .drainShipmentCondition(drainShipmentCondition.orElse(null))
                .loadingActDate(loadingActDate)
                .loadingActNumber(loadingActNumber)
                .loadingActAmount(loadingActAmount.orElse(null))
                .loadingShipmentCondition(loadingShipmentCondition.orElse(null))
                .loadingTransshipmentPoint(loadingTransshipmentPoint.orElse(null))
                .loadingTransshipmentPointToReceipt(loadingTransshipmentPointToReceipt.orElse(null))
                .loadingDestinationPoint(loadingDestinationPoint.orElse(null))
                .loadingMaterial(loadingMaterial.orElse(null))
                .cargoManifestStampDate(cargoManifestStampDate)
                .loadingOrderDate(loadingOrderDate)
                .loadingOrderNumber(loadingOrderNumber)
                .tankerName(tankerName)
                .loadingVehicleNumber(strip(dto.getLoadingVehicleNumber()))
                .build();
    }

    private String strip(String text) {
        if (StringUtils.hasText(text)) {
            return text.strip();
        }
        return null;
    }

    //TODO: try replace with regexp?
    private String extractTankerName(TransshipmentActUploadDto dto) {
        return Optionals.firstNonEmpty(
                () -> Optional.ofNullable(dto.getLoadingVehicleNumber()).map(this::strip),
                () -> Optional.ofNullable(dto.getLoadingActNumberData())
                        .map(s -> s.lastIndexOf("("))
                        .filter(idx -> idx > 0)
                        .map(idx -> dto.getLoadingActNumberData().substring(0, idx))
                        .map(this::strip),
                () -> Optional.ofNullable(dto.getLoadingActNumberData()).map(this::strip))
            .map(this::strip)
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
        if (!StringUtils.hasText(dto.getLoadingActNumberData())) {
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
}
