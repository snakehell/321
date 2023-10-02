package com.icicall.lukoil.superproject.web.cargomovement;

import com.icicall.ideal.idealfaces.components.InspectionResult;
import com.icicall.ideal.portal.spring.core.account.WorkplaceFilter;
import com.icicall.ideal.portal.spring.core.user.User;
import com.icicall.ideal.portal.spring.web.account.workplacesettings.WorkplaceSettingsHolder;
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
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActTypeDto;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeDto;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import com.icicall.lukoil.superproject.common.web.shipmentconditions.ShipmentConditionDto;
import com.icicall.lukoil.superproject.common.web.uoms.UomDto;
import com.icicall.lukoil.superproject.web.converters.CargoTypeFilterConverter;
import com.icicall.lukoil.superproject.web.converters.CounterpartyFilterConverter;
import com.icicall.lukoil.superproject.web.converters.MaterialTechnicalResourceNodeFilterConverter;
import com.icicall.lukoil.superproject.web.converters.OilTypeFilterConverter;
import com.icicall.lukoil.superproject.web.converters.OperationFilterConverter;
import com.icicall.lukoil.superproject.web.converters.ReportDataTypeFilterConverter;
import com.icicall.lukoil.superproject.web.converters.RouteNodeFilterConverter;
import com.icicall.lukoil.superproject.web.converters.ShipmentConditionFilterConverter;
import com.icicall.lukoil.superproject.web.converters.StringFilterConverter;
import com.icicall.lukoil.superproject.web.converters.TankerFilterConverter;
import com.icicall.lukoil.superproject.web.converters.TransshipmentActTypesFilterConverter;
import com.icicall.lukoil.superproject.web.transshipmentacttypes.TransshipmentActTypes;
import com.icicall.lukoil.superproject.web.uoms.Uoms;
import com.icicall.lukoil.superproject.web.utils.DataTableContextSorter;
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
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.ResourceBundle;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;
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
    final DataTableContextSorter<CargoMovementReportDto> dataTableContextSorter;
    final TransshipmentActTypes transshipmentActTypesKeeper;

    @Getter
    final Filters filters;

    @Getter
    List<CargoMovementReportDto> items;

    @Getter
    @Setter
    boolean allSelected;

    boolean viewIsCreated = false;

    @PostConstruct
    private void init() {
        update();
        viewIsCreated = true;
    }

    public void update() {
        items = cargoMovementService.getReports(filters.toSearchCriteria());

        sortItems();
        filters.save();
    }

    private void sortItems() {
        Consumer<List<CargoMovementReportDto>> sorter = items ->
                items.sort(Comparator.comparing(CargoMovementReportDto::getDate, nullsLast(reverseOrder()))
                        .thenComparing(dto -> dto.getShipmentCondition().getName(), nullsLast(naturalOrder()))
                        .thenComparing(CargoMovementReportDto::getMtrName, nullsLast(naturalOrder()))
                        .thenComparing(dto -> dto.getOperationPoint().getName(), nullsLast(naturalOrder())));

        dataTableContextSorter.sort(DataTableContextSorter.DataTablePath.CARGO_MOVEMENT, sorter, items, viewIsCreated);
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

    public long getSelectedItemsNumber() {
        return getSelected().count();
    }

    public BigDecimal getSummaryVolume() {
        return getVolume(items.stream());
    }

    public BigDecimal getSummaryVolumeBySelectedItems() {
        return getVolume(items.stream().filter(CargoMovementReportDto::isSelected));
    }

    private BigDecimal getVolume(Stream<CargoMovementReportDto> stream) {
        return stream.map(CargoMovementReportDto::getVolume)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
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

    public void exportTransshipmentActAdditionalInfo(UUID transshipmentActId) {
        transshipmentActService.exportTransshipmentActAdditionalInfo(transshipmentActId);
    }

    public List<TransshipmentActTypeDto> getTransshipmentActTypes() {
        return transshipmentActTypesKeeper.getValues();
    }

    @Component
    @ViewScoped
    @Getter
    @Setter
    @FieldDefaults(level = AccessLevel.PRIVATE)
    public static class Filters implements Serializable {
        WorkplaceSettingsHolder workplaceSettings;

        WorkplaceFilter<ReportDataType> reportDataTypeFilter;
        WorkplaceFilter<Operation> operationFilter;
        WorkplaceFilter<CargoType> cargoTypeFilter;
        WorkplaceFilter<MaterialTechnicalResourceNodeDto> mtrNodeFilter;
        WorkplaceFilter<OilTypeDto> oilTypeFilter;
        WorkplaceFilter<CounterpartyDto> manufacturerFilter;
        WorkplaceFilter<ShipmentConditionDto> shipmentConditionFilter;
        WorkplaceFilter<TankerDto> tankerFilter;
        WorkplaceFilter<String> routeTelegramFilter;
        WorkplaceFilter<String> vehicleNumberFilter;
        WorkplaceFilter<LocalDate> sinceDateFilter;
        WorkplaceFilter<LocalDate> tillDateFilter;
        WorkplaceFilter<String> documentNumberFilter;
        WorkplaceFilter<RouteNodeDto> operationPointFilter;
        WorkplaceFilter<RouteNodeDto> departurePointFilter;
        WorkplaceFilter<RouteNodeDto> destinationPointFilter;
        WorkplaceFilter<Collection<TransshipmentActTypeDto>> transshipmentActTypesFilter;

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
        LocalDate sinceDate;
        LocalDate tillDate;
        String documentNumber;
        RouteNodeDto operationPoint;
        RouteNodeDto departurePoint;
        RouteNodeDto destinationPoint;
        List<TransshipmentActTypeDto> transshipmentActTypes;

        public Filters(WorkplaceSettingsHolder workplaceSettings,
                       User currentUser,
                       ReportDataTypeFilterConverter reportDataTypeFilterConverter,
                       OperationFilterConverter operationFilterConverter,
                       CargoTypeFilterConverter cargoTypeFilterConverter,
                       MaterialTechnicalResourceNodeFilterConverter mtrNodeFilterConverter,
                       OilTypeFilterConverter oilTypeFilterConverter,
                       CounterpartyFilterConverter manufacturerFilterConverter,
                       ShipmentConditionFilterConverter shipmentConditionFilterConverter,
                       TankerFilterConverter tankerFilterConverter,
                       StringFilterConverter stringFilterConverter,
                       RouteNodeFilterConverter routeNodeFilterConverter,
                       TransshipmentActTypesFilterConverter transshipmentActTypesFilterConverter) {

            this.workplaceSettings = workplaceSettings;
            this.currentUser = currentUser;

            createFilters(reportDataTypeFilterConverter,
                    operationFilterConverter,
                    cargoTypeFilterConverter,
                    mtrNodeFilterConverter,
                    oilTypeFilterConverter,
                    manufacturerFilterConverter,
                    shipmentConditionFilterConverter,
                    tankerFilterConverter,
                    stringFilterConverter,
                    routeNodeFilterConverter,
                    transshipmentActTypesFilterConverter);

            setFiltersValues();
        }

        private void createFilters(ReportDataTypeFilterConverter reportDataTypeFilterConverter,
                                   OperationFilterConverter operationFilterConverter,
                                   CargoTypeFilterConverter cargoTypeFilterConverter,
                                   MaterialTechnicalResourceNodeFilterConverter mtrNodeFilterConverter,
                                   OilTypeFilterConverter oilTypeFilterConverter,
                                   CounterpartyFilterConverter manufacturerFilterConverter,
                                   ShipmentConditionFilterConverter shipmentConditionFilterConverter,
                                   TankerFilterConverter tankerFilterConverter,
                                   StringFilterConverter stringFilterConverter,
                                   RouteNodeFilterConverter routeNodeFilterConverter,
                                   TransshipmentActTypesFilterConverter transshipmentActTypesFilterConverter) {

            reportDataTypeFilter = new WorkplaceFilter<>("reportDataTypeFilter", reportDataTypeFilterConverter);
            operationFilter = new WorkplaceFilter<>("operationFilter", operationFilterConverter);
            cargoTypeFilter = new WorkplaceFilter<>("cargoTypeFilter", cargoTypeFilterConverter);
            mtrNodeFilter  = new WorkplaceFilter<>("mtrNodeFilter", mtrNodeFilterConverter);
            oilTypeFilter  = new WorkplaceFilter<>("oilTypeFilter", oilTypeFilterConverter);
            manufacturerFilter  = new WorkplaceFilter<>("manufacturerFilter", manufacturerFilterConverter);
            shipmentConditionFilter  = new WorkplaceFilter<>("shipmentConditionFilter",
                    shipmentConditionFilterConverter);
            tankerFilter = new WorkplaceFilter<>("tankerFilter", tankerFilterConverter);
            routeTelegramFilter = new WorkplaceFilter<>("routeTelegramFilter", stringFilterConverter);
            vehicleNumberFilter = new WorkplaceFilter<>("vehicleNumberFilter", stringFilterConverter);
            sinceDateFilter = WorkplaceFilter.ofLocalDate("sinceDateFilter");
            tillDateFilter = WorkplaceFilter.ofLocalDate("tillDateFilter");
            documentNumberFilter = new WorkplaceFilter<>("documentNumberFilter", stringFilterConverter);
            operationPointFilter = new WorkplaceFilter<>("operationPointFilter", routeNodeFilterConverter);
            departurePointFilter = new WorkplaceFilter<>("departurePointFilter", routeNodeFilterConverter);
            destinationPointFilter = new WorkplaceFilter<>("destinationPointFilter", routeNodeFilterConverter);
            transshipmentActTypesFilter = new WorkplaceFilter<>("transshipmentActTypesFilter",
                    transshipmentActTypesFilterConverter);

        }

        private void setFiltersValues() {
            reportDataType = workplaceSettings.getFilterValue(reportDataTypeFilter)
                    .orElse(ReportDataType.SHIPMENT);
            operation = workplaceSettings.getFilterValue(operationFilter)
                    .orElse(null);
            cargoType = workplaceSettings.getFilterValue(cargoTypeFilter)
                    .orElse(null);
            mtrNode = workplaceSettings.getFilterValue(mtrNodeFilter)
                    .orElse(null);
            oilType = workplaceSettings.getFilterValue(oilTypeFilter)
                    .orElse(null);
            manufacturer = workplaceSettings.getFilterValue(manufacturerFilter)
                    .orElse(null);
            shipmentCondition = workplaceSettings.getFilterValue(shipmentConditionFilter)
                    .orElse(null);
            tanker = workplaceSettings.getFilterValue(tankerFilter)
                    .orElse(null);
            routeTelegram = workplaceSettings.getFilterValue(routeTelegramFilter)
                    .orElse(null);
            vehicleNumber = workplaceSettings.getFilterValue(vehicleNumberFilter)
                    .orElse(null);
            sinceDate = workplaceSettings.getFilterValue(sinceDateFilter)
                    .orElse(DateUtils.getStartOfCurrentMonth());
            tillDate = workplaceSettings.getFilterValue(tillDateFilter)
                    .orElse(DateUtils.getEndOfCurrentMonth());
            documentNumber = workplaceSettings.getFilterValue(documentNumberFilter)
                    .orElse(null);
            operationPoint = workplaceSettings.getFilterValue(operationPointFilter)
                    .orElse(null);
            departurePoint = workplaceSettings.getFilterValue(departurePointFilter)
                    .orElse(null);
            destinationPoint = workplaceSettings.getFilterValue(destinationPointFilter)
                    .orElse(null);
            transshipmentActTypes = new ArrayList<>(workplaceSettings.getFilterValue(transshipmentActTypesFilter)
                    .orElse(new ArrayList<>()));
        }

        void save() {
            workplaceSettings.setFilterValue(reportDataTypeFilter, reportDataType);
            workplaceSettings.setFilterValue(operationFilter, operation);
            workplaceSettings.setFilterValue(cargoTypeFilter, cargoType);
            workplaceSettings.setFilterValue(mtrNodeFilter, mtrNode);
            workplaceSettings.setFilterValue(oilTypeFilter, oilType);
            workplaceSettings.setFilterValue(manufacturerFilter, manufacturer);
            workplaceSettings.setFilterValue(shipmentConditionFilter, shipmentCondition);
            workplaceSettings.setFilterValue(tankerFilter, tanker);
            workplaceSettings.setFilterValue(routeTelegramFilter, routeTelegram);
            workplaceSettings.setFilterValue(vehicleNumberFilter, vehicleNumber);
            workplaceSettings.setFilterValue(sinceDateFilter, sinceDate);
            workplaceSettings.setFilterValue(tillDateFilter, tillDate);
            workplaceSettings.setFilterValue(documentNumberFilter, documentNumber);
            workplaceSettings.setFilterValue(operationPointFilter, operationPoint);
            workplaceSettings.setFilterValue(departurePointFilter, departurePoint);
            workplaceSettings.setFilterValue(destinationPointFilter, destinationPoint);
            workplaceSettings.setFilterValue(transshipmentActTypesFilter, transshipmentActTypes);
            workplaceSettings.save();
        }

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
                    .transshipmentActTypes(transshipmentActTypes)
                    .build();
        }
    }
}
