package com.icicall.lukoil.superproject.web.cargomovement;

import com.icicall.lukoil.superproject.application.cargomovement.CargoMovementService;
import com.icicall.lukoil.superproject.application.shipmentconditions.ShipmentConditionService;
import com.icicall.lukoil.superproject.common.shipmentconditions.ShipmentConditionDto;
import com.icicall.lukoil.superproject.common.tankers.TankerDto;
import com.icicall.lukoil.superproject.common.utils.DateUtils;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoMovementDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoMovementReportDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoMovementSearchCriteria;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.cargomovement.DocumentType;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeDto;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.faces.view.ViewScoped;
import java.io.Serializable;
import java.time.LocalDate;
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
    final CargoMovementCopyStrategy copyStrategy;

    @Getter
    final Filters filters;

    @Getter
    List<CargoMovementReportDto> items;

    @Getter
    @Setter
    boolean allSelected;

    @Getter
    List<ShipmentConditionDto> shipmentConditions;

    @PostConstruct
    private void init() {
        shipmentConditions = shipmentConditionService.getAll();
        shipmentConditions.sort(Comparator.comparing(ShipmentConditionDto::getName));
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

    public CargoMovementDto get(UUID id) {
        return cargoMovementService.get(id);
    }

    public CargoMovementDto copy(UUID id) {
        return copyStrategy.copy(cargoMovementService.copy(id));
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
    @NoArgsConstructor
    @Getter
    @Setter
    @FieldDefaults(level = AccessLevel.PRIVATE)
    public static class Filters implements Serializable {
        DocumentType documentType;
        CargoType cargoType;
        ShipmentConditionDto shipmentCondition;
        MaterialTechnicalResourceNodeDto mtrNode;
        LocalDate sinceDate = DateUtils.getStartOfCurrentMonth();
        LocalDate tillDate = DateUtils.getEndOfCurrentMonth();
        String routeTelegram;
        TankerDto tanker;
        String vehicleNumber;
        String documentNumber;
        RouteNodeDto operationPoint;
        RouteNodeDto departurePoint;
        RouteNodeDto destinationPoint;
        CounterpartyDto manufacturer;

        public CargoMovementSearchCriteria toSearchCriteria() {
            return CargoMovementSearchCriteria.builder()
                    .documentType(documentType)
                    .cargoType(cargoType)
                    .shipmentCondition(shipmentCondition)
                    .mtrNode(mtrNode)
                    .sinceDate(sinceDate)
                    .tillDate(tillDate)
                    .routeTelegram(routeTelegram)
                    .tanker(tanker)
                    .vehicleNumber(vehicleNumber)
                    .operationPoint(operationPoint)
                    .departurePoint(departurePoint)
                    .destinationPoint(destinationPoint)
                    .manufacturer(manufacturer)
                    .build();
        }
    }
}
