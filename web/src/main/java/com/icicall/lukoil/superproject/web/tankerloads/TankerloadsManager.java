package com.icicall.lukoil.superproject.web.tankerloads;

import com.icicall.ideal.idealfaces.components.InspectionResult;
import com.icicall.ideal.portal.spring.core.account.WorkplaceFilter;
import com.icicall.ideal.portal.spring.core.user.User;
import com.icicall.ideal.portal.spring.core.user.UserService;
import com.icicall.ideal.portal.spring.web.account.workplacesettings.WorkplaceSettingsHolder;
import com.icicall.lukoil.superproject.application.common.RequestResult;
import com.icicall.lukoil.superproject.application.tankerloads.TankerloadService;
import com.icicall.lukoil.superproject.application.uoms.UomService;
import com.icicall.lukoil.superproject.common.KsssCodeConstants;
import com.icicall.lukoil.superproject.common.oiltypes.OilTypeDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeDto;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import com.icicall.lukoil.superproject.common.web.shipmentconditions.ShipmentConditionDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.LoadingInstructionDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.LoadingStatus;
import com.icicall.lukoil.superproject.common.web.tankerloads.SearchCriteria;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadPrintedForm;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadReportDto;
import com.icicall.lukoil.superproject.common.web.userpresentation.LocalUserPresentation;
import com.icicall.lukoil.superproject.domain.main.tankerloads.Tankerload;
import com.icicall.lukoil.superproject.domain.main.uoms.Uom;
import com.icicall.lukoil.superproject.web.converters.CargoTypeFilterConverter;
import com.icicall.lukoil.superproject.web.converters.CounterpartyFilterConverter;
import com.icicall.lukoil.superproject.web.converters.LoadingStatusFilterConverter;
import com.icicall.lukoil.superproject.web.converters.MaterialTechnicalResourceNodeFilterConverter;
import com.icicall.lukoil.superproject.web.converters.OilTypeFilterConverter;
import com.icicall.lukoil.superproject.web.converters.RouteNodeFilterConverter;
import com.icicall.lukoil.superproject.web.downloadreports.loadinginstructions.LoadingInstructionExcelExporter;
import com.icicall.lukoil.superproject.web.downloadreports.loadinginstructions.LoadingInstructionPrintedFormMapper;
import com.icicall.lukoil.superproject.web.downloadreports.tankerloads.TankerloadsExcelExporter;
import com.icicall.lukoil.superproject.web.shipmentconditions.ShipmentConditions;
import com.icicall.lukoil.superproject.web.utils.DataTableContextSorter;
import com.icicall.lukoil.superproject.web.utils.DataTablePath;
import com.icicall.lukoil.superproject.web.utils.ToastAssistant;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.omnifaces.util.Ajax;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import javax.annotation.PostConstruct;
import javax.faces.view.ViewScoped;
import java.io.IOException;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.UUID;
import java.util.function.Consumer;

import static com.icicall.lukoil.superproject.common.web.utils.BigDecimalUtils.sum;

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
    final ResourceBundle enumsBundle;
    final UomService uomService;
    final DataTableContextSorter dataTableContextSorter;
    final TankerloadOrderPositionSorter orderPositionSorter;
    final TankerloadsExcelExporter excelExporter;

    @Getter
    SummaryAmountInfo summaryAmountInfo;

    @Getter
    final Filters filters;

    @Getter
    List<TankerloadReportDto> items;

    boolean viewIsCreated = false;

    List<TankerloadPrintedForm> printedForms;

    @PostConstruct
    private void init() {
        summaryAmountInfo = new SummaryAmountInfo();
        update();
        viewIsCreated = true;
    }

    public void update() {
        items = tankerloadService.getReport(filters.toSearchCriteria());
        sortItems();
        summaryAmountInfo.fillAmountFields(items);
        filters.save();
    }

    private void sortItems() {
        final Consumer<List<TankerloadReportDto>> sorter = items ->
                items.sort((TankerloadReportDto t1, TankerloadReportDto t2) ->
                        orderPositionSorter.sortOrderPositions(t1.getLoadingOrderPosition(),
                                t2.getLoadingOrderPosition()));

        dataTableContextSorter.sort(DataTablePath.TANKERLOADS, sorter, items, viewIsCreated);
    }

    public void onCargoTypeChange() {
        filters.setCustomer(null);
        filters.setMtrNode(null);
        filters.setOilType(null);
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
                    .forEach(m -> ToastAssistant.showError(messagesBundle.getString(m)));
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

    public boolean isCargoTypeOil() {
        return filters.getCargoType() == CargoType.OIL;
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

    public void prepareReport() {
        printedForms = tankerloadService.getPrintedForms(filters.toSearchCriteria());

        if (CollectionUtils.isEmpty(printedForms)) {
            String message = messagesBundle.getString("resultsNotFound");
            ToastAssistant.showError(message);
            return;
        }

        clickHiddenDownloadButton();
    }

    private void clickHiddenDownloadButton() {
        String query = "document.getElementById('hiddenTankerloadsDownloadButton').click()";
        Ajax.oncomplete(query);
    }

    public void downloadReport() throws IOException {
        YearMonth shippingPeriod = filters.getMonth();
        excelExporter.downloadReport(printedForms, shippingPeriod);
    }

    @NoArgsConstructor
    @Getter
    @FieldDefaults(level = AccessLevel.PRIVATE)
    public static class SummaryAmountInfo {
        BigDecimal plannedGrossLoadingMass = BigDecimal.ZERO;
        BigDecimal actualGrossLoadingMass = BigDecimal.ZERO;
        BigDecimal actualNetLoadingMass = BigDecimal.ZERO;
        BigDecimal actualLoadingVolumeBarrel = BigDecimal.ZERO;

        private void fillAmountFields(List<TankerloadReportDto> items) {
            plannedGrossLoadingMass = sum(items.stream().distinct(), TankerloadReportDto::getPlannedGrossVolume);
            actualGrossLoadingMass = sum(items.stream().distinct(), TankerloadReportDto::getShippedGross);
            actualNetLoadingMass = sum(items.stream().distinct(), TankerloadReportDto::getShippedVolume);
            actualLoadingVolumeBarrel = sum(items.stream().distinct(), TankerloadReportDto::getShippedBarrels);
        }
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
        WorkplaceFilter<MaterialTechnicalResourceNodeDto> mtrNodeFilter;
        WorkplaceFilter<OilTypeDto> oilTypeFilter;
        WorkplaceFilter<CounterpartyDto> customerFilter;
        WorkplaceFilter<Boolean> showDeletedFilter;

        String userName;
        YearMonth month;
        CargoType cargoType;
        RouteNodeDto port;
        LoadingStatus loadingStatus;
        MaterialTechnicalResourceNodeDto mtrNode;
        OilTypeDto oilType;
        CounterpartyDto customer;
        boolean showDeleted;

        public Filters(WorkplaceSettingsHolder workplaceSettings,
                       User currentUser,
                       CargoTypeFilterConverter cargoTypeFilterConverter,
                       RouteNodeFilterConverter routeNodeFilterConverter,
                       MaterialTechnicalResourceNodeFilterConverter mtrNodeFilterConverter,
                       OilTypeFilterConverter oilTypeFilterConverter,
                       CounterpartyFilterConverter counterpartyFilterConverter,
                       LoadingStatusFilterConverter loadingStatusFilterConverter) {

            this.workplaceSettings = workplaceSettings;
            this.userName = currentUser.getUsername();

            createFilters(cargoTypeFilterConverter,
                    routeNodeFilterConverter,
                    mtrNodeFilterConverter,
                    oilTypeFilterConverter,
                    counterpartyFilterConverter,
                    loadingStatusFilterConverter);

            setFiltersValues();
        }

        private void createFilters(CargoTypeFilterConverter cargoTypeFilterConverter,
                                   RouteNodeFilterConverter routeNodeFilterConverter,
                                   MaterialTechnicalResourceNodeFilterConverter mtrNodeFilterConverter,
                                   OilTypeFilterConverter oilTypeFilterConverter,
                                   CounterpartyFilterConverter counterpartyFilterConverter,
                                   LoadingStatusFilterConverter loadingStatusFilterConverter) {

            monthFilter = WorkplaceFilter.ofYearMonth("monthFilter");
            cargoTypeFilter = new WorkplaceFilter<>("cargoTypeFilter", cargoTypeFilterConverter);
            portFilter = new WorkplaceFilter<>("portFilter", routeNodeFilterConverter);
            loadingStatusFilter = new WorkplaceFilter<>("loadingStatusFilter", loadingStatusFilterConverter);
            mtrNodeFilter = new WorkplaceFilter<>("mtrNodeFilter", mtrNodeFilterConverter);
            oilTypeFilter = new WorkplaceFilter<>("oilTypeFilter", oilTypeFilterConverter);
            customerFilter = new WorkplaceFilter<>("customerFilter", counterpartyFilterConverter);
            showDeletedFilter = WorkplaceFilter.ofBoolean("showDeletedFilter");
        }

        private void setFiltersValues() {
            month = workplaceSettings.getFilterValue(monthFilter)
                    .orElseGet(YearMonth::now);
            cargoType = workplaceSettings.getFilterValue(cargoTypeFilter)
                    .orElse(null);
            port = workplaceSettings.getFilterValue(portFilter)
                    .orElse(null);
            loadingStatus = workplaceSettings.getFilterValue(loadingStatusFilter)
                    .orElse(null);
            mtrNode = workplaceSettings.getFilterValue(mtrNodeFilter)
                    .orElse(null);
            oilType = workplaceSettings.getFilterValue(oilTypeFilter)
                    .orElse(null);
            customer = workplaceSettings.getFilterValue(customerFilter)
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
            workplaceSettings.setFilterValue(mtrNodeFilter, mtrNode);
            workplaceSettings.setFilterValue(oilTypeFilter, oilType);
            workplaceSettings.setFilterValue(customerFilter, customer);
            workplaceSettings.save();
        }

        public SearchCriteria toSearchCriteria() {
            return SearchCriteria.builder()
                    .username(userName)
                    .month(month)
                    .cargoType(cargoType)
                    .port(port)
                    .loadingStatus(loadingStatus)
                    .mtrNode(mtrNode)
                    .oilType(oilType)
                    .customer(customer)
                    .showDeleted(showDeleted)
                    .build();
        }
    }
}
