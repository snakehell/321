package com.icicall.lukoil.superproject.web.transshipmentacts.processing.uploads;

import com.icicall.lukoil.superproject.application.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeService;
import com.icicall.lukoil.superproject.application.routenodes.RouteNodeService;
import com.icicall.lukoil.superproject.application.shipmentconditions.ShipmentConditionService;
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
import com.icicall.lukoil.superproject.common.web.uoms.UomDto;
import com.icicall.lukoil.superproject.common.web.utils.StringUtils;
import com.icicall.lukoil.superproject.upload.files.importer.utils.ConversionUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.Value;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.data.util.Optionals;
import org.springframework.data.util.Pair;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.Collections;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.common.web.cargomovement.CargoType.OIL_PRODUCT;
import static com.icicall.lukoil.superproject.common.web.externalencodingdictionaries.ExternalEncodingDictionaryBelonging.TRANSSHIPMENT_ACTS_UPLOADS;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class TransshipmentActUploadDtoConverter {
    ShipmentConditionService shipmentConditionService;
    MaterialTechnicalResourceNodeService mtrService;
    UomService uomService;
    TransportHubService transportHubService;
    RouteNodeService routeNodeService;

    public Collection<ConvertedData> convert(Collection<TransshipmentActUploadDto> transshipmentActUploadDtos) {
        Cache<String, UomDto> uoms = new Cache<>(uomService::getByCode);
        Cache<String, ShipmentConditionDto> shipmentConditions = new Cache<>(
                k -> shipmentConditionService.findByCode(k, TRANSSHIPMENT_ACTS_UPLOADS)
                        .orElseGet(() -> shipmentConditionService.getByCode(k)));
        Cache<Pair<RouteNodeDto, String>, RouteNodeDto> transportHubUnits =
                new Cache<>(pair ->
                        transportHubService.findTransshipmentUnitFor(pair.getFirst(), pair.getSecond(), OIL_PRODUCT)
                                .orElse(pair.getFirst()));
        Cache<RouteNodeSearchParams, RouteNodeDto> routeNodes = new Cache<>(
                searchParams -> routeNodeService.find(RouteNodeSearchCriteria.builder()
                            .name(searchParams.getValue(RouteNodeSearchParams.Type.NAME))
                            .knote(searchParams.getValue(RouteNodeSearchParams.Type.KNOTE))
                            .code(searchParams.getValue(RouteNodeSearchParams.Type.CODE))
                            .transportationType(searchParams.getTransportationType())
                            .onlyActive(true)
                            .build())
                        .orElse(null));
        Cache<String, MaterialTechnicalResourceNodeDto> materials =
                new Cache<>(code -> mtrService.findByCode(code).orElse(null));

        return Optional.ofNullable(transshipmentActUploadDtos)
                .orElseGet(Collections::emptyList)
                .stream()
                .map(dto -> convertDto(dto, uoms, shipmentConditions, transportHubUnits, routeNodes, materials))
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    private ConvertedData convertDto(TransshipmentActUploadDto dto,
                                     Cache<String, UomDto> uoms,
                                     Cache<String, ShipmentConditionDto> shipmentConditions,
                                     Cache<Pair<RouteNodeDto, String>, RouteNodeDto> transportHubUnits,
                                     Cache<RouteNodeSearchParams, RouteNodeDto> routeNodes,
                                     Cache<String, MaterialTechnicalResourceNodeDto> materials) {
        boolean enabledFifo = UploadUtils.extractBoolean(dto.getEnabledFifo(), false);

        val convertedDataBuilder = ConvertedData.builder()
                .dto(dto)
                .enabledFifo(enabledFifo);

        Optional<UomDto> tonUom = uoms.find(KsssCodeConstants.Uom.TON);

        Optional.ofNullable(dto.getUomCode())
                .map(String::strip)
                .flatMap(uoms::find)
                .or(() -> tonUom)
                .ifPresent(convertedDataBuilder::uom);

        Optional<ShipmentConditionDto> shipmentCondition = Optional.ofNullable(dto.getShipmentConditionCode())
                .map(String::strip)
                .flatMap(shipmentConditions::find);

        Optional<ShipmentConditionDto> drainShipmentCondition = Optional.ofNullable(dto.getDrainShipmentConditionCode())
                .map(String::strip)
                .flatMap(shipmentConditions::find)
                .or(() -> shipmentCondition);

        Optional<ShipmentConditionDto> loadingShipmentCondition =
                Optional.ofNullable(dto.getLoadingShipmentConditionCode())
                        .map(String::strip)
                        .flatMap(shipmentConditions::find);

        Optional.ofNullable(dto.getTransshipmentPointCode())
                .map(StringUtils::strip)
                .filter(p -> enabledFifo)
                .filter(p -> drainShipmentCondition.isPresent())
                .map(p -> new RouteNodeSearchParams(p, RouteNodeSearchParams.Type.CODE))
                .flatMap(routeNodes::find)
                .flatMap(p -> transportHubUnits.find(Pair.of(p, drainShipmentCondition.get().getCode())))
                .ifPresent(convertedDataBuilder::loadingTransshipmentPointToReceipt);

        Optionals.firstNonEmpty(
                () -> Optional.ofNullable(dto.getDestinationPortCode())
                        .map(StringUtils::strip)
                        .map(s -> new RouteNodeSearchParams(s,
                                RouteNodeSearchParams.Type.NAME,
                                TransportationType.WATER)),
                () -> Optional.ofNullable(dto.getDestinationPointKnote())
                        .map(StringUtils::strip)
                        .filter(s -> loadingShipmentCondition.isPresent())
                        .map(s -> new RouteNodeSearchParams(s,
                                RouteNodeSearchParams.Type.KNOTE,
                                loadingShipmentCondition.get().getTransportationType())))
                .ifPresent(p -> {
                    convertedDataBuilder.loadingDestinationPointCode(p.getValue());
                    convertedDataBuilder.loadingDestinationPoint(routeNodes.find(p).orElse(null));
                });

        Optional.ofNullable(StringUtils.strip(dto.getMaterialCode()))
                .flatMap(materials::find)
                .ifPresent(convertedDataBuilder::loadingMaterial);

        ConversionUtils.convertToBigDecimal(dto.getDrainAmount())
                .ifPresent(convertedDataBuilder::drainActAmount);

        ConversionUtils.convertToBigDecimal(dto.getLoadingAmount())
                .ifPresent(convertedDataBuilder::loadingActAmount);

        return convertedDataBuilder
                .tonUom(tonUom.orElse(null))
                .shipmentCondition(shipmentCondition.orElse(null))
                .drainShipmentCondition(drainShipmentCondition.orElse(null))
                .loadingShipmentCondition(loadingShipmentCondition.orElse(null))
                .drainActDate(ConversionUtils.convertUploadedToDate(dto.getDrainActDate()))
                .drainTillDate(ConversionUtils.convertUploadedToDate(dto.getDrainTillDate()))
                .enabledDrainActUpdates(UploadUtils.extractBoolean(dto.getEnabledDrainActUpdates(), true))
                .enabledFullDrain(UploadUtils.extractBoolean(dto.getEnabledFullDrain(), false))
                .loadingActDate(ConversionUtils.convertUploadedToDate(dto.getLoadingActDate()))
                .loadingActNumber(extractLoadingActNumber(dto))
                .enabledLoadingActUpdates(UploadUtils.extractBoolean(dto.getEnabledLoadingActUpdates(), true))
                .cargoManifestStampDate(ConversionUtils.convertUploadedToDate(dto.getCargoManifestStampDate()))
                .loadingOrderDate(ConversionUtils.convertUploadedToDate(dto.getLoadingInstructionDate()))
                .tankerName(extractTankerName(dto))
                .enabledDestinationPointCheck(UploadUtils.extractBoolean(dto.getEnabledDestinationPointCheck(), false))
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
        String loadingActNumber = StringUtils.strip(dto.getLoadingActNumber());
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
        return StringUtils.strip(consignmentNumber);
    }

    @Value
    private static class RouteNodeSearchParams {
        Type type;
        String value;
        TransportationType transportationType;

        RouteNodeSearchParams(String value, Type type) {
            this.value = value;
            this.type = type;
            transportationType = null;
        }

        RouteNodeSearchParams(String value, Type type, TransportationType transportationType) {
            this.value = value;
            this.type = type;
            this.transportationType = transportationType;
        }

        String getValue(Type type) {
            return this.type == type
                    ? value
                    : null;
        }

        enum Type {
            NAME,
            KNOTE,
            CODE
        }
    }
}
