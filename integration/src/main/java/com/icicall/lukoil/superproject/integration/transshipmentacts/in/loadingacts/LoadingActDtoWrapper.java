package com.icicall.lukoil.superproject.integration.transshipmentacts.in.loadingacts;

import com.icicall.lukoil.superproject.domain.main.routenodes.RouteNode;
import com.icicall.lukoil.superproject.domain.main.shipmentconditions.ShipmentCondition;
import com.icicall.lukoil.superproject.domain.main.transporthubs.TransportHub;
import com.icicall.lukoil.superproject.integration.importer.MonitoringItemHolder;
import com.icicall.lukoil.superproject.integration.transshipmentacts.in.ActData;
import com.icicall.lukoil.superproject.integration.transshipmentacts.in.ImportSetting;
import com.icicall.lukoil.superproject.integration.transshipmentacts.in.ImportSettingUtils;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Getter(AccessLevel.PACKAGE)
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class LoadingActDtoWrapper implements MonitoringItemHolder {
    @Getter(AccessLevel.NONE)
    LoadingActDto original;
    @Getter(AccessLevel.NONE)
    ImportSetting importSetting;
    @Getter(AccessLevel.NONE)
    Map<ActData, List<LoadingActDto.Position>> allActs = new HashMap<>();

    LoadingActDto loadingAct;

    LoadingActDtoWrapper(LoadingActDto loadingAct, ImportSetting importSetting) {
        original = loadingAct;
        this.importSetting = importSetting;

        if (importSetting != null) {
            this.loadingAct = buildProcessableDto(loadingAct, importSetting);
            this.loadingAct.getPositions()
                    .forEach(position -> allActs.computeIfAbsent(buildActData(position, this.loadingAct, importSetting),
                                    actData -> new ArrayList<>())
                            .add(position));
        } else {
            this.loadingAct = null;
        }
    }

    private static LoadingActDto buildProcessableDto(LoadingActDto source, ImportSetting importSetting) {
        LoadingActDto actCopy = new LoadingActDto(source.getExpenseInvoiceId(),
                source.getCargoMovementTypeKey(),
                source.getSubdivisionCode(),
                source.getTransportTypeCode(),
                source.getExporterCode(),
                source.getDestinationPortCode(),
                source.getTankerImo(),
                source.getDeleted());

        for (LoadingActDto.Position position : source.getPositions()) {
            LoadingActDto.Position positionCopy = new LoadingActDto.Position(position.getLadingBillNumber(),
                    position.getLadingBillDate(),
                    position.getQualityPassportNumber(),
                    position.getQualityPassportDate(),
                    position.getLadingBillTotalMass(),
                    position.getLoadingInstructionNumber(),
                    position.getLoadingInstructionDate(),
                    position.getLoadingAllowedStampDate(),
                    position.getCustomDeclarationNumber(),
                    position.getProductCode(),
                    position.getQualityIndicators());

            position.getExpenses()
                    .stream()
                    .filter(e -> importSetting.getPreviousStageCargoMovementTypeKeyFilter().isEmpty()
                            || importSetting.getPreviousStageCargoMovementTypeKeyFilter()
                                    .stream()
                                    .anyMatch(s -> ImportSettingUtils.isAcceptanceDataAppropriateImportSetting(s, e)))
                    .forEach(e -> positionCopy.getExpenses().add(e));

            actCopy.getPositions()
                    .add(positionCopy);
        }

        return actCopy;
    }

    private static ActData buildActData(LoadingActDto.Position position,
                                        LoadingActDto loadingAct,
                                        ImportSetting importSetting) {
        if (importSetting.getMappingStrategy() == null) {
            return new ActData(position.getLadingBillNumber(),
                    position.getLadingBillDate(),
                    position.getProductCode(),
                    position.getLadingBillTotalMass(),
                    loadingAct.getTankerImo());
        }

        throw new IllegalArgumentException("Unknown import settings mapping: " + importSetting.getMappingStrategy());
    }

    private static boolean isSkippedPositions(List<LoadingActDto.Position> positions) {
        return positions.stream()
                .allMatch(p -> p.getExpenses().isEmpty());
    }

    List<LoadingActDto.Position> getSkippedPositions() {
        return allActs.entrySet()
                .stream()
                .filter(e -> isSkippedPositions(e.getValue()))
                .flatMap(e -> e.getValue().stream())
                .toList();
    }

    Map<ActData, List<LoadingActDto.Position>> getActs() {
        return allActs.entrySet()
                .stream()
                .filter(e -> !isSkippedPositions(e.getValue()))
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
    }

    @Override
    public Object getMonitoringItem() {
        return original;
    }

    public boolean hasImportSetting() {
        return importSetting != null;
    }

    public ShipmentCondition getShipmentCondition() {
        return importSetting.getShipmentCondition();
    }

    public TransportHub getTransportHub() {
        return importSetting.getTransportHub();
    }

    public RouteNode getTransshipmentPoint() {
        return importSetting.getTransshipmentPoint();
    }

    public boolean isDeleted() {
        return Boolean.TRUE.equals(loadingAct.getDeleted());
    }
}
