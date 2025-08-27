package com.icicall.lukoil.superproject.integration.postingdocuments;

import com.icicall.lukoil.superproject.common.web.utils.StringUtils;
import com.icicall.lukoil.superproject.domain.main.routenodes.RouteNode;
import com.icicall.lukoil.superproject.domain.main.shipmentconditions.ShipmentCondition;
import com.icicall.lukoil.superproject.domain.main.transporthubs.TransportHub;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentActIntegrationImportSetting;
import lombok.Value;

import java.util.Collection;
import java.util.List;
import java.util.Objects;

@Value
class ImportSetting {
    Collection<String> cargoMovementTypeKeysFilter;
    boolean acceptanceTransportNumberRequiredFilter;
    Collection<String> subdivisionCodesFilter;
    Collection<String> exporterCodesFilter;
    String transportTypeCodeFilter;

    ShipmentCondition shipmentCondition;
    TransportHub transportHub;
    RouteNode transshipmentPoint;
    TransshipmentActIntegrationImportSetting.MappingStrategy mappingStrategy;
    int previousActsSearchDepth;

    ImportSetting(TransshipmentActIntegrationImportSetting integrationImportSetting) {
        this.cargoMovementTypeKeysFilter = Objects.requireNonNullElse(
                StringUtils.split(integrationImportSetting.getCargoMovementTypeKeysFilter(), ";"), List.of());
        this.acceptanceTransportNumberRequiredFilter =
                integrationImportSetting.isAcceptanceTransportNumberRequiredFilter();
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
}
