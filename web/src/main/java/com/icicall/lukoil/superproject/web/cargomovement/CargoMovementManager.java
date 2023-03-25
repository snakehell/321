package com.icicall.lukoil.superproject.web.cargomovement;

import com.icicall.ideal.portal.spring.core.user.User;
import com.icicall.lukoil.superproject.application.cargomovement.CargoMovementService;
import com.icicall.lukoil.superproject.application.oiltypes.OilTypeService;
import com.icicall.lukoil.superproject.application.shipmentconditions.ShipmentConditionService;
import com.icicall.lukoil.superproject.common.oiltypes.OilTypeDto;
import com.icicall.lukoil.superproject.common.oiltypes.OilTypeSearchCriteria;
import com.icicall.lukoil.superproject.common.tankers.TankerDto;
import com.icicall.lukoil.superproject.common.utils.DateUtils;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoMovementReportDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoMovementSearchCriteria;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.cargomovement.Operation;
import com.icicall.lukoil.superproject.common.web.cargomovement.ReportDataType;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActDto;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeDto;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import com.icicall.lukoil.superproject.common.web.shipmentconditions.ShipmentConditionDto;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.faces.view.ViewScoped;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class CargoMovementManager implements Serializable {
    final CargoMovementService cargoMovementService;
    final ShipmentConditionService shipmentConditionService;
    final TransshipmentActCopyStrategy copyStrategy;
    final OilTypeService oilTypeService;

    @Getter
    final Filters filters;

    @Getter
    List<CargoMovementReportDto> items;

    @Getter
    @Setter
    boolean allSelected;

    @Getter
    List<OilTypeDto> oilTypes;

    @Getter
    List<ShipmentConditionDto> shipmentConditions;

    @PostConstruct
    private void init() {
        shipmentConditions = shipmentConditionService.getAll();
        shipmentConditions.sort(Comparator.comparing(ShipmentConditionDto::getName));

        oilTypes = oilTypeService.getAll(OilTypeSearchCriteria.builder()
                .build());

        update();
    }

    public void update() {
        items = cargoMovementService.getReports(filters.toSearchCriteria());
    }

    public void onAllSelected() {
        items.forEach(i -> i.setSelected(allSelected));
    }

    public void onItemSelected() {
        allSelected = items.stream()
                .allMatch(CargoMovementReportDto::isSelected);
    }

    public TransshipmentActDto get(UUID id) {
        return cargoMovementService.get(id);
    }

    public TransshipmentActDto copy(UUID id) {
        return copyStrategy.copy(cargoMovementService.copy(id));
    }

    public void onReportTypeChange() {
        items = Collections.emptyList();
        allSelected = false;
        if (filters.getReportDataType() == ReportDataType.SHIPMENT) {
            filters.setOilType(null);
            filters.setTanker(null);
            filters.setRouteTelegram(null);
            filters.setOperation(null);
            filters.setOperationPoint(null);
        }
    }

    public void onCargoTypeChange() {
        filters.setMtrNode(null);
        filters.setOilType(null);
        filters.setManufacturer(null);
    }

    public void onShipmentConditionChange() {
        filters.setRouteTelegram(null);
        filters.setTanker(null);
        filters.setVehicleNumber(null);
    }

    public boolean isShipmentConditionSea() {
        return filters.getShipmentCondition() != null && filters.getShipmentCondition().isSea();
    }

    public boolean isShipmentConditionPipe() {
        return filters.getShipmentCondition() != null && filters.getShipmentCondition().isPipe();
    }

    @Component
    @ViewScoped
    @RequiredArgsConstructor
    @Getter
    @Setter
    @FieldDefaults(level = AccessLevel.PRIVATE)
    public static class Filters implements Serializable {
        final User currentUser;

        ReportDataType reportDataType = ReportDataType.SHIPMENT;
        Operation operation;
        CargoType cargoType;
        MaterialTechnicalResourceNodeDto mtrNode;
        OilTypeDto oilType;
        CounterpartyDto manufacturer;
        ShipmentConditionDto shipmentCondition;
        TankerDto tanker;
        String routeTelegram;
        String vehicleNumber;
        LocalDate sinceDate = DateUtils.getStartOfCurrentMonth();
        LocalDate tillDate = DateUtils.getEndOfCurrentMonth();
        String documentNumber;
        RouteNodeDto operationPoint;
        RouteNodeDto departurePoint;
        RouteNodeDto destinationPoint;

        public CargoMovementSearchCriteria toSearchCriteria() {
            return CargoMovementSearchCriteria.builder()
                    .reportDataType(reportDataType)
                    .operation(operation)
                    .cargoType(cargoType)
                    .mtrNode(mtrNode)
                    .oilType(oilType)
                    .manufacturer(manufacturer)
                    .shipmentCondition(shipmentCondition)
                    .tanker(tanker)
                    .routeTelegram(routeTelegram)
                    .vehicleNumber(vehicleNumber)
                    .sinceDate(sinceDate)
                    .tillDate(tillDate)
                    .documentNumber(documentNumber)
                    .operationPoint(operationPoint)
                    .departurePoint(departurePoint)
                    .destinationPoint(destinationPoint)
                    .username(currentUser.getUsername())
                    .build();
        }
    }
}
