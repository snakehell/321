package com.icicall.lukoil.superproject.integration.transshipmentacts.in;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.icicall.lukoil.superproject.common.web.utils.StringUtils;
import com.icicall.lukoil.superproject.domain.main.routenodes.RouteNode;
import com.icicall.lukoil.superproject.domain.main.shipmentconditions.ShipmentCondition;
import com.icicall.lukoil.superproject.domain.main.transporthubs.TransportHub;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.integration.CargoMovementTypeKeysFilter;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.integration.TransshipmentActIntegrationImportSetting;
import lombok.Value;

import java.util.Collection;
import java.util.List;
import java.util.Objects;

@Value
public class ImportSetting {
    CargoMovementTypeKeyFilter cargoMovementTypeKeyFilter;
    List<CargoMovementTypeKeyFilter> previousStageCargoMovementTypeKeyFilter;
    Collection<String> subdivisionCodesFilter;
    Collection<String> exporterCodesFilter;
    String transportTypeCodeFilter;

    ShipmentCondition shipmentCondition;
    TransportHub transportHub;
    RouteNode transshipmentPoint;
    TransshipmentActIntegrationImportSetting.MappingStrategy mappingStrategy;
    int previousActsSearchDepth;

    ImportSetting(TransshipmentActIntegrationImportSetting integrationImportSetting, ObjectMapper objectMapper)
            throws JsonProcessingException {
        CargoMovementTypeKeysFilter cargoMovementTypeKeysFilter =
                objectMapper.readerFor(new TypeReference<CargoMovementTypeKeysFilter>(){})
                .readValue(integrationImportSetting.getSerializedCargoMovementTypeKeysFilter());

        this.cargoMovementTypeKeyFilter = new CargoMovementTypeKeyFilter(
                cargoMovementTypeKeysFilter.getMain().getCode(),
                cargoMovementTypeKeysFilter.getMain().isAcceptanceTransportNumberRequired());
        this.previousStageCargoMovementTypeKeyFilter = Objects.requireNonNullElse(
                        cargoMovementTypeKeysFilter.getPreviousStage(),
                        List.<CargoMovementTypeKeysFilter.CargoMovementTypeKeyFilter>of())
                .stream()
                .map(f -> new CargoMovementTypeKeyFilter(f.getCode(), f.isAcceptanceTransportNumberRequired()))
                .toList();
        this.subdivisionCodesFilter = Objects.requireNonNullElse(
                StringUtils.split(integrationImportSetting.getSubdivisionCodesFilter(), ";"), List.of());
        this.exporterCodesFilter = Objects.requireNonNullElse(
                StringUtils.split(integrationImportSetting.getExporterCodesFilter(), ";"), List.of());
        this.transportTypeCodeFilter = integrationImportSetting.getTransportTypeCodeFilter();

        this.shipmentCondition = integrationImportSetting.getShipmentCondition();
        this.transportHub = integrationImportSetting.getTransportHub();
        this.transshipmentPoint = integrationImportSetting.getTransshipmentPoint();
        this.mappingStrategy = integrationImportSetting.getMappingStrategy();
        this.previousActsSearchDepth = integrationImportSetting.getPreviousActsSearchDepth();
    }

    public record CargoMovementTypeKeyFilter(String code, boolean acceptanceTransportNumberRequired) { }
}
