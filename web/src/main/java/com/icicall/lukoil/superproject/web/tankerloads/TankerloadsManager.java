package com.icicall.lukoil.superproject.web.tankerloads;

import com.icicall.ideal.idealfaces.components.InspectionResult;
import com.icicall.ideal.idealfaces.util.Toasts;
import com.icicall.ideal.portal.spring.core.account.WorkplaceFilter;
import com.icicall.ideal.portal.spring.core.user.User;
import com.icicall.ideal.portal.spring.core.user.UserService;
import com.icicall.ideal.portal.spring.web.account.workplacesettings.WorkplaceSettingsHolder;
import com.icicall.lukoil.superproject.application.common.RequestResult;
import com.icicall.lukoil.superproject.application.tankerloads.TankerloadService;
import com.icicall.lukoil.superproject.application.uoms.UomService;
import com.icicall.lukoil.superproject.common.KsssCodeConstants;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import com.icicall.lukoil.superproject.common.web.shipmentconditions.ShipmentConditionDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.LoadingInstructionDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.LoadingStatus;
import com.icicall.lukoil.superproject.common.web.tankerloads.SearchCriteria;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadReportDto;
import com.icicall.lukoil.superproject.common.web.userpresentation.LocalUserPresentation;
import com.icicall.lukoil.superproject.domain.main.tankerloads.Tankerload;
import com.icicall.lukoil.superproject.domain.main.uoms.Uom;
import com.icicall.lukoil.superproject.web.converters.CargoTypeFilterConverter;
import com.icicall.lukoil.superproject.web.converters.LoadingStatusFilterConverter;
import com.icicall.lukoil.superproject.web.converters.RouteNodeFilterConverter;
import com.icicall.lukoil.superproject.web.downloadreports.loadinginstructions.LoadingInstructionExcelExporter;
import com.icicall.lukoil.superproject.web.downloadreports.loadinginstructions.LoadingInstructionPrintedFormMapper;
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
import java.io.IOException;
import java.io.Serializable;
import java.time.YearMonth;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.UUID;
import java.util.function.Consumer;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TankerloadsManager implements Serializable {
    final TankerloadService tankerloadService;
    final TankerloadCopyStrategy copyStrategy;
    final ShipmentConditions shipmentConditions;
    final LoadingInstructionExcelExporter loadingInstructionExcelExporter;
    final LoadingInstructionPrintedFormMapper printedFormMapper;
    final UserService userService;
    final User user;
    final ResourceBundle messagesBundle;
    final UomService uomService;
    final DataTableContextSorter<TankerloadReportDto> dataTableContextSorter;
    final TankerloadOrderPositionSorter orderPositionSorter;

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
                items.sort((TankerloadReportDto t1, TankerloadReportDto t2) ->
                        orderPositionSorter.sortOrderPositions(t1.getLoadingOrderPosition(),
                                t2.getLoadingOrderPosition()));

        dataTableContextSorter.sort(DataTableContextSorter.DataTablePath.TANKERLOADS, sorter, items, viewIsCreated);
    }

    public TankerloadDto create() {
        return TankerloadDto.builder()
                .build();
    }

    public TankerloadDto get(UUID id) {
        clickOnGeneralTab();
        return tankerloadService.get(id);
    }

    public TankerloadDto copy(UUID id) {
        clickOnGeneralTab();
        return copyStrategy.copy(tankerloadService.get(id));
    }

    private void clickOnGeneralTab() {
        String request = "document.getElementsByClassName('tankerLoadGeneralInfoTabLink')[0].click();";
        Ajax.oncomplete(request);
    }

    public void delete(UUID tankerload) {
        RequestResult<Tankerload> result = tankerloadService.markDeleted(tankerload);

        if (result.isFailure() && !result.getMessages().isEmpty()) {
            result.getMessages()
                    .forEach(m -> Toasts.showError(messagesBundle.getString(m)));
        }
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

    public void downloadLoadingInstructionExcel(UUID loadingInstructionId) throws IOException {
        LoadingInstructionDto loadingInstruction = tankerloadService.getLoadingInstruction(loadingInstructionId);

        loadingInstructionExcelExporter.downloadReport(
                printedFormMapper.mapToPrintedForm(loadingInstruction, buildLocalUserPresentation()));
    }

    private LocalUserPresentation buildLocalUserPresentation() {
        User currentUser = userService.build(user.getId(), true);

        return LocalUserPresentation.builder()
                .firstName(currentUser.getFirstName())
                .lastName(currentUser.getLastName())
                .middleName(currentUser.getMiddleName())
                .email(currentUser.getEmail())
                .phoneNumber(currentUser.getEnclosedInformation().getPhone())
                .companyName(currentUser.getEnclosedInformation().getCompanyName())
                .additionalInfo(currentUser.getEnclosedInformation().getAdditionalInfo())
                .build();
    }

    public Long getItemsAmount() {
        return items.stream()
                .distinct()
                .count();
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
        WorkplaceFilter<Boolean> showDeletedFilter;

        String userName;
        YearMonth month;
        CargoType cargoType;
        RouteNodeDto port;
        LoadingStatus loadingStatus;
        boolean showDeleted;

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
            showDeletedFilter = WorkplaceFilter.ofBoolean("showDeletedFilter");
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
            showDeleted = workplaceSettings.getFilterValue(showDeletedFilter)
                    .orElse(false);
        }

        void save() {
            workplaceSettings.setFilterValue(monthFilter, month);
            workplaceSettings.setFilterValue(cargoTypeFilter, cargoType);
            workplaceSettings.setFilterValue(portFilter, port);
            workplaceSettings.setFilterValue(loadingStatusFilter, loadingStatus);
            workplaceSettings.setFilterValue(showDeletedFilter, showDeleted);
            workplaceSettings.save();
        }

        public SearchCriteria toSearchCriteria() {
            return SearchCriteria.builder()
                    .username(userName)
                    .month(month)
                    .cargoType(cargoType)
                    .port(port)
                    .loadingStatus(loadingStatus)
                    .showDeleted(showDeleted)
                    .build();
        }
    }
}
