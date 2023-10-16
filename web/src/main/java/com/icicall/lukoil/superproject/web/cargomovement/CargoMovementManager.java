package com.icicall.lukoil.superproject.web.cargomovement;

import com.icicall.ideal.portal.spring.core.account.WorkplaceFilter;
import com.icicall.ideal.portal.spring.core.user.User;
import com.icicall.ideal.portal.spring.web.account.workplacesettings.WorkplaceSettingsHolder;
import com.icicall.lukoil.superproject.application.cargomovement.CargoMovementService;
import com.icicall.lukoil.superproject.application.transshipmentacts.TransshipmentActService;
import com.icicall.lukoil.superproject.common.oiltypes.OilTypeDto;
import com.icicall.lukoil.superproject.common.tankers.TankerDto;
import com.icicall.lukoil.superproject.common.utils.DateUtils;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoMovementReportDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoMovementSearchCriteria;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.cargomovement.Operation;
import com.icicall.lukoil.superproject.common.web.cargomovement.ReportDataType;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActTypeDto;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.enums.TransferStatus;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeDto;
import com.icicall.lukoil.superproject.common.web.requests.RequestHistory;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import com.icicall.lukoil.superproject.common.web.shipmentconditions.ShipmentConditionDto;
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
import com.icicall.lukoil.superproject.web.converters.TransferStatusesFilterConverter;
import com.icicall.lukoil.superproject.web.converters.TransshipmentActTypesFilterConverter;
import com.icicall.lukoil.superproject.web.transshipmentacttypes.TransshipmentActTypes;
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
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static java.util.Comparator.naturalOrder;
import static java.util.Comparator.nullsLast;
import static java.util.Comparator.reverseOrder;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class CargoMovementManager implements Serializable {
    final CargoMovementService cargoMovementService;
    final TransshipmentActService transshipmentActService;
    final TransshipmentActCopyStrategy copyStrategy;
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

    public List<CargoMovementReportDto> getSelectedItems() {
        return getSelected().collect(Collectors.toList());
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

    public Collection<RequestHistory> getTransshipmentActRequestHistory(UUID transshipmentActId) {
        if (transshipmentActId != null) {
            return transshipmentActService.getTransshipmentActRequestHistory(transshipmentActId);
        }

        return Collections.emptyList();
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
        WorkplaceFilter<Collection<TransferStatus>> transferStatusesFilter;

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
        List<TransferStatus> transferStatuses;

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
                       TransshipmentActTypesFilterConverter transshipmentActTypesFilterConverter,
                       TransferStatusesFilterConverter transferStatusesFilterConverter) {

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
                    transshipmentActTypesFilterConverter,
                    transferStatusesFilterConverter);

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
                                   TransshipmentActTypesFilterConverter transshipmentActTypesFilterConverter,
                                   TransferStatusesFilterConverter transferStatusesFilterConverter) {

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
            transferStatusesFilter = new WorkplaceFilter<>("transferStatusesFilter", transferStatusesFilterConverter);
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
            transferStatuses = new ArrayList<>(workplaceSettings.getFilterValue(transferStatusesFilter)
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
            workplaceSettings.setFilterValue(transferStatusesFilter, transferStatuses);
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
                    .transferStatuses(transferStatuses)
                    .build();
        }
    }
}
