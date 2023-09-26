package com.icicall.lukoil.superproject.web.tankerloads;

import com.icicall.ideal.idealfaces.components.InspectionResult;
import com.icicall.ideal.portal.spring.core.account.WorkplaceFilter;
import com.icicall.ideal.portal.spring.core.user.User;
import com.icicall.ideal.portal.spring.web.account.workplacesettings.WorkplaceSettingsHolder;
import com.icicall.lukoil.superproject.application.tankerloads.TankerloadService;
import com.icicall.lukoil.superproject.application.uoms.UomService;
import com.icicall.lukoil.superproject.common.KsssCodeConstants;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import com.icicall.lukoil.superproject.common.web.shipmentconditions.ShipmentConditionDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.LoadingStatus;
import com.icicall.lukoil.superproject.common.web.tankerloads.SearchCriteria;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadReportDto;
import com.icicall.lukoil.superproject.domain.main.uoms.Uom;
import com.icicall.lukoil.superproject.web.converters.CargoTypeFilterConverter;
import com.icicall.lukoil.superproject.web.converters.LoadingStatusFilterConverter;
import com.icicall.lukoil.superproject.web.converters.RouteNodeFilterConverter;
import com.icicall.lukoil.superproject.web.shipmentconditions.ShipmentConditions;
import com.icicall.lukoil.superproject.web.utils.DataTableContextSorter;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.omnifaces.util.Ajax;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.faces.view.ViewScoped;
import java.io.Serializable;
import java.time.YearMonth;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.UUID;
import java.util.function.Consumer;

import static java.util.Comparator.nullsLast;
import static java.util.Comparator.reverseOrder;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TankerloadsManager implements Serializable {
    final TankerloadService tankerloadService;
    final TankerloadCopyStrategy copyStrategy;
    final ShipmentConditions shipmentConditions;
    final ResourceBundle messagesBundle;
    final UomService uomService;
    final DataTableContextSorter<TankerloadReportDto> dataTableContextSorter;

    @Getter
    final Filters filters;

    @Getter
    List<TankerloadReportDto> items;

    boolean viewIsCreated = false;

    @PostConstruct
    private void init() {
        update();
        viewIsCreated = true;
    }

    public void update() {
        items = tankerloadService.getReport(filters.toSearchCriteria());
        sortItems();
        filters.save();
    }

    private void sortItems() {
        Consumer<List<TankerloadReportDto>> sorter = items ->
                items.sort(Comparator.comparing(TankerloadReportDto::getShippingDateSince, nullsLast(reverseOrder())));

        dataTableContextSorter.sort(DataTableContextSorter.DataTablePath.TANKERLOADS, sorter, items, viewIsCreated);
    }

    public TankerloadDto create() {
        return TankerloadDto.builder()
                .build();
    }

    public TankerloadDto get(UUID id) {
        String request = "document.getElementsByClassName('tankerLoadGeneralInfoTabLink')[0].click();";
        Ajax.oncomplete(request);

        return tankerloadService.get(id);
    }

    public TankerloadDto copy(UUID id) {
        return copyStrategy.copy(tankerloadService.get(id));
    }

    public InspectionResult validateBeforeTankerloadEditing() {
        InspectionResult result = InspectionResult.createEmpty();

        Optional<Uom> uom = uomService.findByCode(KsssCodeConstants.Uom.TON);
        if (uom.isEmpty()) {
            result.addError(messagesBundle.getString("notFoundUomForTon"));
        }

        return result;
    }

    public ShipmentConditionDto getSeaShipmentCondition() {
        return shipmentConditions.getByCode(KsssCodeConstants.ShipmentCondition.SEA);
    }

    @Component
    @ViewScoped
    @Getter
    @Setter
    @FieldDefaults(level = AccessLevel.PRIVATE)
    public static class Filters implements Serializable {
        WorkplaceSettingsHolder workplaceSettings;

        WorkplaceFilter<YearMonth> monthFilter;
        WorkplaceFilter<CargoType> cargoTypeFilter;
        WorkplaceFilter<RouteNodeDto> portFilter;
        WorkplaceFilter<LoadingStatus> loadingStatusFilter;

        String userName;
        YearMonth month;
        CargoType cargoType;
        RouteNodeDto port;
        LoadingStatus loadingStatus;

        public Filters(WorkplaceSettingsHolder workplaceSettings,
                       User currentUser,
                       CargoTypeFilterConverter cargoTypeFilterConverter,
                       RouteNodeFilterConverter routeNodeFilterConverter,
                       LoadingStatusFilterConverter loadingStatusFilterConverter) {

            this.workplaceSettings = workplaceSettings;
            this.userName = currentUser.getUsername();

            createFilters(cargoTypeFilterConverter,
                    routeNodeFilterConverter,
                    loadingStatusFilterConverter);

            setFiltersValues();
        }

        private void createFilters(CargoTypeFilterConverter cargoTypeFilterConverter,
                                   RouteNodeFilterConverter routeNodeFilterConverter,
                                   LoadingStatusFilterConverter loadingStatusFilterConverter) {

            monthFilter = WorkplaceFilter.ofYearMonth("monthFilter");
            cargoTypeFilter = new WorkplaceFilter<>("cargoTypeFilter", cargoTypeFilterConverter);
            portFilter = new WorkplaceFilter<>("portFilter", routeNodeFilterConverter);
            loadingStatusFilter = new WorkplaceFilter<>("loadingStatusFilter", loadingStatusFilterConverter);
        }

        private void setFiltersValues() {
            month = workplaceSettings.getFilterValue(monthFilter)
                    .orElse(YearMonth.now());
            cargoType = workplaceSettings.getFilterValue(cargoTypeFilter)
                    .orElse(null);
            port = workplaceSettings.getFilterValue(portFilter)
                    .orElse(null);
            loadingStatus = workplaceSettings.getFilterValue(loadingStatusFilter)
                    .orElse(null);
        }

        void save() {
            workplaceSettings.setFilterValue(monthFilter, month);
            workplaceSettings.setFilterValue(cargoTypeFilter, cargoType);
            workplaceSettings.setFilterValue(portFilter, port);
            workplaceSettings.setFilterValue(loadingStatusFilter, loadingStatus);
            workplaceSettings.save();
        }

        public SearchCriteria toSearchCriteria() {
            return SearchCriteria.builder()
                    .username(userName)
                    .month(month)
                    .cargoType(cargoType)
                    .port(port)
                    .loadingStatus(loadingStatus)
                    .build();
        }
    }
}
