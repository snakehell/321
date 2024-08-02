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
import com.icicall.lukoil.superproject.common.web.utils.StringUtils;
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

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.common.web.utils.StringUtils.strip;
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

        String customsCargoDeclaration = StringUtils.strip(dto.getCustomsCargoDeclaration());

        List<Shipment> shipments = shipmentCondition.map(ShipmentCondition::getId)
                .map(shipmentConditionFilter -> shipmentService.find(
                        ShipmentSearchCriteria.builder()
                                .shippingDocumentNumber(dto.getWaybillNumber())
                                .vehicleNumber(dto.getVehicleNumber())
                                .shipmentConditionId(shipmentConditionFilter)
                                .drainVolumeExist(StringUtils.isBlank(dto.getWaybillNumber()))
                                .drainDate(StringUtils.isBlank(dto.getWaybillNumber())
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

        shipments.sort(Comparator.comparing(Shipment::getWeight));

        Optional<Shipment> shipment = shipments.stream().findFirst();

        Optional<RouteNode> loadingTransshipmentPoint = Optionals.firstNonEmpty(
                () -> Optional.ofNullable(strip(dto.getTransshipmentPointCode()))
                        .flatMap(routeNodes::find),
                () -> shipment.map(Shipment::getDestinationStation)
                        .filter(ds -> loadingShipmentCondition.isPresent())
                        .flatMap(ds -> transportHubUnits.find(Pair.of(ds, loadingShipmentCondition.get().getCode()))));

        Optional<RouteNode> loadingTransshipmentPointToReceipt = Optional.ofNullable(dto.getTransshipmentPointCode())
                .map(StringUtils::strip)
                .filter(p -> enabledFifo)
                .filter(p -> drainShipmentCondition.isPresent())
                .flatMap(routeNodes::find)
                .flatMap(p -> transportHubUnits.find(Pair.of(p, drainShipmentCondition.get().getCode())));

        Optional<RouteNode> loadingDestinationPoint = Optional.ofNullable(dto.getDestinationPortCode())
                .map(StringUtils::strip)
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
                .shipments(shipments)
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
                .loadingDestinationPointCode(dto.getDestinationPortCode())
                .loadingDestinationPoint(loadingDestinationPoint.orElse(null))
                .loadingMaterial(loadingMaterial.orElse(null))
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
}
