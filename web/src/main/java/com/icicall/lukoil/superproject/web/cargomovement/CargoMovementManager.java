package com.icicall.lukoil.superproject.web.cargomovement;

import com.icicall.ideal.idealfaces.components.InspectionResult;
import com.icicall.ideal.portal.spring.core.user.User;
import com.icicall.lukoil.superproject.application.cargomovement.CargoMovementService;
import com.icicall.lukoil.superproject.application.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeService;
import com.icicall.lukoil.superproject.application.transshipmentacts.TransshipmentActService;
import com.icicall.lukoil.superproject.common.oiltypes.OilTypeDto;
import com.icicall.lukoil.superproject.common.tankers.TankerDto;
import com.icicall.lukoil.superproject.common.utils.DateUtils;
import com.icicall.lukoil.superproject.common.utils.UomUtils;
import com.icicall.lukoil.superproject.common.web.amounts.AmountDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoMovementReportDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoMovementSearchCriteria;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.cargomovement.Operation;
import com.icicall.lukoil.superproject.common.web.cargomovement.ReportDataType;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActPositionDto;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeDto;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import com.icicall.lukoil.superproject.common.web.shipmentconditions.ShipmentConditionDto;
import com.icicall.lukoil.superproject.common.web.uoms.UomDto;
import com.icicall.lukoil.superproject.web.uoms.Uoms;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.faces.view.ViewScoped;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.ResourceBundle;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static com.icicall.lukoil.superproject.common.KsssCodeConstants.Uom.TON;
import static java.util.Comparator.naturalOrder;
import static java.util.Comparator.nullsLast;
import static java.util.Comparator.reverseOrder;
import static java.util.stream.Collectors.groupingBy;
import static java.util.stream.Collectors.reducing;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class CargoMovementManager implements Serializable {
    final CargoMovementService cargoMovementService;
    final TransshipmentActService transshipmentActService;
    final MaterialTechnicalResourceNodeService materialTechnicalResourceNodeService;
    final TransshipmentActCopyStrategy copyStrategy;
    final ResourceBundle messagesBundle;
    final Uoms uoms;

    @Getter
    final Filters filters;

    @Getter
    List<CargoMovementReportDto> items;

    @Getter
    @Setter
    boolean allSelected;

    @PostConstruct
    private void init() {
        update();
    }

    public void update() {
        items = cargoMovementService.getReports(filters.toSearchCriteria());
        items.sort(Comparator.comparing(CargoMovementReportDto::getDate, nullsLast(reverseOrder()))
                .thenComparing(CargoMovementReportDto::getOperation, nullsLast(naturalOrder()))
                .thenComparing(dto -> dto.getShipmentCondition().getName(), nullsLast(naturalOrder()))
                .thenComparing(CargoMovementReportDto::getVehicleNumber, nullsLast(naturalOrder()))
                .thenComparing(CargoMovementReportDto::getNumber, nullsLast(naturalOrder())));
    }

    public void onAllSelected() {
        items.forEach(i -> i.setSelected(allSelected));
    }

    public void onItemSelected() {
        allSelected = items.stream()
                .allMatch(CargoMovementReportDto::isSelected);
    }

    public TransshipmentActDto createDraft() {
        List<CargoMovementReportDto> selected = getSelected()
                .collect(Collectors.toList());

        CargoMovementReportDto reportDto = selected.get(0);

        Operation currentOperation = reportDto.getOperation();
        ShipmentConditionDto shipmentCondition = null;
        RouteNodeDto transshipmentPoint = null;
        RouteNodeDto destinationPoint = null;
        UomDto uom = uoms.getByCode(TON);

        if (currentOperation == Operation.DISPATCH) {
            shipmentCondition = reportDto.getShipmentCondition();
            transshipmentPoint = reportDto.getDestinationPoint();
            destinationPoint = reportDto.getDestinationPoint();
        }
        if (currentOperation == Operation.RECEIPT) {
            transshipmentPoint = reportDto.getOperationPoint();
        }

        List<TransshipmentActPositionDto> positions = cargoMovementService.buildPositions(selected);
        BigDecimal positionsTotalAmount = positions.stream()
                .map(TransshipmentActPositionDto::getAmount)
                .filter(Objects::nonNull)
                .map(a -> a.getValue().multiply(UomUtils.getConversionRate(a.getUom().getCode(), TON)))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        List<AmountDto> additionalAmounts = positions.stream()
                .flatMap(p -> p.getAdditionalAmounts().stream())
                .collect(groupingBy(AmountDto::getUom, reducing(BigDecimal.ZERO, AmountDto::getValue, BigDecimal::add)))
                .entrySet()
                .stream()
                .map(e -> AmountDto.builder().value(e.getValue()).uom(e.getKey()).build())
                .collect(Collectors.toList());

        TransshipmentActDto transshipmentAct = TransshipmentActDto.builder()
                .date(LocalDate.now())
                .operation(currentOperation.getNextOperation())
                .cargoType(reportDto.getCargoType())
                .material(materialTechnicalResourceNodeService.get(reportDto.getMtrId()))
                .shipmentCondition(shipmentCondition)
                .transshipmentPoint(transshipmentPoint)
                .destinationPoint(destinationPoint)
                .amount(AmountDto.builder()
                        .value(positionsTotalAmount)
                        .uom(uom)
                        .build())
                .additionalAmounts(additionalAmounts)
                .positions(positions)
                .build();

        positions.forEach(p -> p.setTransshipmentAct(transshipmentAct));

        return transshipmentAct;
    }

    public InspectionResult validateBeforeTransshipmentActCreation() {
        InspectionResult result = InspectionResult.createEmpty();

        boolean notSelected = items.stream()
                .noneMatch(CargoMovementReportDto::isSelected);

        if (notSelected) {
            result.addError(messagesBundle.getString("needToSelectPositionsItemsForTransshipmentActCreation"));
            return result;
        }

        Set<CargoType> cargoTypes = new HashSet<>();
        Set<UUID> mtrIds = new HashSet<>();
        Set<Operation> operations = new HashSet<>();
        Set<UUID> shipmentConditionIds = new HashSet<>();
        Set<UUID> transshipmentPointIds = new HashSet<>();
        Set<UUID> destinationPointIds = new HashSet<>();

        getSelected().forEach(i -> {
            cargoTypes.add(i.getCargoType());
            mtrIds.add(i.getMtrId());
            operations.add(i.getOperation());
            shipmentConditionIds.add(i.getShipmentCondition().getId());
            transshipmentPointIds.add(i.getOperationPoint().getId());

            if (i.getDestinationPoint() != null) {
                destinationPointIds.add(i.getDestinationPoint().getId());
            }
        });

        if (cargoTypes.size() > 1) {
            result.addError(messagesBundle.getString("selectedPositionsWithDifferentCargoTypes"));
        }
        if (mtrIds.size() > 1) {
            result.addError(messagesBundle.getString("selectedPositionsWithDifferentProducts"));
        }

        Operation operation = null;

        if (operations.size() > 1) {
            result.addError(messagesBundle.getString("selectedPositionsWithDifferentOperations"));
        } else {
            operation = operations.iterator().next();
        }
        if (operation == Operation.DISPATCH) {
            if (destinationPointIds.size() > 1) {
                result.addError(messagesBundle.getString("selectedPositionsWithDifferentDestinationPoints"));
            }
            if (shipmentConditionIds.size() > 1) {
                result.addError(messagesBundle.getString("selectedPositionsWithDifferentShipmentConditions"));
            }
        }
        if (operation == Operation.RECEIPT && transshipmentPointIds.size() > 1) {
            result.addError(messagesBundle.getString("selectedPositionsWithDifferentTransshipmentPoints"));
        }

        return result;
    }

    private Stream<CargoMovementReportDto> getSelected() {
        return items.stream()
                .filter(CargoMovementReportDto::isSelected);
    }

    public Collection<CargoMovementReportDto> getSelectedItems() {
        return items.stream()
                .filter(CargoMovementReportDto::isSelected)
                .collect(Collectors.toList());
    }

    public TransshipmentActDto get(UUID id) {
        return transshipmentActService.get(id);
    }

    public TransshipmentActDto copy(UUID id) {
        return copyStrategy.copy(transshipmentActService.get(id));
    }

    public void onReportTypeChange() {
        allSelected = false;
        if (filters.getReportDataType() == ReportDataType.SHIPMENT) {
            filters.setOilType(null);
            filters.setTanker(null);
            filters.setRouteTelegram(null);
            filters.setOperation(null);
            filters.setOperationPoint(null);
        }
        update();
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
