package com.icicall.lukoil.superproject.web.tankerloads;

import com.icicall.ideal.idealfaces.components.settingstemplates.IFilters;
import com.icicall.ideal.portal.spring.core.account.WorkplaceFilter;
import com.icicall.ideal.portal.spring.core.user.User;
import com.icicall.ideal.portal.spring.core.user.UserService;
import com.icicall.ideal.portal.spring.web.account.workplacesettings.WorkplaceSettingsHolder;
import com.icicall.ideal.portal.spring.web.datatable.DataTableContextSorter;
import com.icicall.ideal.portal.spring.web.layout.LocaleController;
import com.icicall.lukoil.superproject.application.common.RequestResult;
import com.icicall.lukoil.superproject.application.tankerloads.TankerloadService;
import com.icicall.lukoil.superproject.common.oiltypes.OilTypeDto;
import com.icicall.lukoil.superproject.common.tankers.TankerDto;
import com.icicall.lukoil.superproject.common.tankertypes.TankerSubSubTypeDto;
import com.icicall.lukoil.superproject.common.tankertypes.TankerSubTypeDto;
import com.icicall.lukoil.superproject.common.tankertypes.TankerTypeDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.enums.ShippingPeriodType;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeDto;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import com.icicall.lukoil.superproject.common.web.shipmentconditions.ShipmentConditionDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.LoadingInstructionDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.LoadingStatus;
import com.icicall.lukoil.superproject.common.web.tankerloads.SearchCriteria;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadReportDto;
import com.icicall.lukoil.superproject.common.web.unloadpoints.UnloadPointDto;
import com.icicall.lukoil.superproject.common.web.userpresentation.LocalUserPresentation;
import com.icicall.lukoil.superproject.common.web.utils.StringUtils;
import com.icicall.lukoil.superproject.domain.main.tankerloads.Tankerload;
import com.icicall.lukoil.superproject.web.converters.filterconverters.CounterpartiesFilterConverter;
import com.icicall.lukoil.superproject.web.converters.filterconverters.MaterialTechnicalResourceNodeFilterConverter;
import com.icicall.lukoil.superproject.web.converters.filterconverters.OilTypeFilterConverter;
import com.icicall.lukoil.superproject.web.converters.filterconverters.RouteNodesFilterConverter;
import com.icicall.lukoil.superproject.web.converters.filterconverters.TankerSubSubTypeFilterConverter;
import com.icicall.lukoil.superproject.web.converters.filterconverters.TankerSubTypeFilterConverter;
import com.icicall.lukoil.superproject.web.converters.filterconverters.TankerTypeFilterConverter;
import com.icicall.lukoil.superproject.web.converters.filterconverters.TankersFilterConverter;
import com.icicall.lukoil.superproject.web.converters.filterconverters.UnloadPointsFilterConverter;
import com.icicall.lukoil.superproject.web.downloadreports.loadinginstructions.LoadingInstructionExcelExporter;
import com.icicall.lukoil.superproject.web.downloadreports.loadinginstructions.LoadingInstructionPrintedFormMapper;
import com.icicall.lukoil.superproject.web.downloadreports.tankerloads.TankerloadsExcelExporter;
import com.icicall.lukoil.superproject.web.shipmentconditions.ShipmentConditions;
import com.icicall.lukoil.superproject.web.summary.SummaryInfo;
import com.icicall.lukoil.superproject.web.utils.DataTablePath;
import com.icicall.lukoil.superproject.web.utils.FormatUtils;
import com.icicall.lukoil.superproject.web.utils.ToastAssistant;
import com.icicall.lukoil.superproject.web.validators.PeriodValidator;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.omnifaces.util.Ajax;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import javax.annotation.PostConstruct;
import javax.faces.view.ViewScoped;
import java.io.IOException;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.ResourceBundle;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.stream.Stream;

import static com.icicall.lukoil.superproject.common.KsssCodeConstants.ShipmentCondition.SEA;
import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractField;
import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractIds;
import static com.icicall.lukoil.superproject.common.web.utils.StringUtils.strip;
import static com.icicall.lukoil.superproject.web.utils.Constants.EXTENDED_PERIOD_LIMIT;
import static java.text.MessageFormat.format;
import static java.util.Comparator.comparing;

@Component
@ViewScoped
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TankerloadsManager implements Serializable {
    final TankerloadService tankerloadService;
    final TankerloadCopyStrategy copyStrategy;
    final LoadingInstructionExcelExporter loadingInstructionExcelExporter;
    final LoadingInstructionPrintedFormMapper printedFormMapper;
    final UserService userService;
    final User user;
    final ResourceBundle messagesBundle;
    final DataTableContextSorter dataTableContextSorter;
    final TankerloadOrderPositionSorter orderPositionSorter;
    final TankerloadsExcelExporter excelExporter;
    final LocaleController localeController;
    final TankerloadPrintedFormConverter tankerloadPrintedFormConverter;

    @Getter
    TankerloadSummaryInfo totalInfo = new TankerloadSummaryInfo();

    @Getter
    final Filters filters;

    @Getter
    final ShipmentConditionDto shipmentCondition;

    @Getter
    List<TankerloadReportDto> items;

    boolean viewIsCreated = false;

    List<TankerloadPrintedForm> printedForms;

    public TankerloadsManager(TankerloadService tankerloadService,
                              TankerloadCopyStrategy copyStrategy,
                              LoadingInstructionExcelExporter loadingInstructionExcelExporter,
                              LoadingInstructionPrintedFormMapper printedFormMapper,
                              UserService userService,
                              User user,
                              ResourceBundle messagesBundle,
                              DataTableContextSorter dataTableContextSorter,
                              TankerloadOrderPositionSorter orderPositionSorter,
                              TankerloadsExcelExporter excelExporter,
                              LocaleController localeController,
                              TankerloadPrintedFormConverter tankerloadPrintedFormConverter,
                              Filters filters,
                              ShipmentConditions shipmentConditions) {

        this.tankerloadService = tankerloadService;
        this.copyStrategy = copyStrategy;
        this.loadingInstructionExcelExporter = loadingInstructionExcelExporter;
        this.printedFormMapper = printedFormMapper;
        this.userService = userService;
        this.user = user;
        this.messagesBundle = messagesBundle;
        this.dataTableContextSorter = dataTableContextSorter;
        this.orderPositionSorter = orderPositionSorter;
        this.excelExporter = excelExporter;
        this.localeController = localeController;
        this.tankerloadPrintedFormConverter = tankerloadPrintedFormConverter;
        this.filters = filters;
        this.shipmentCondition = shipmentConditions.getByCode(SEA);
    }

    @PostConstruct
    private void init() {
        update();
        viewIsCreated = true;
    }

    public void update() {
        String periodValidationMessage = filters.getPeriodValidationMessage();
        if (!StringUtils.isBlank(periodValidationMessage)) {
            ToastAssistant.showError(periodValidationMessage);
            return;
        }

        items = tankerloadService.getReport(filters.toSearchCriteria(shipmentCondition.getId()));
        sortItems();
        totalInfo.recalculate(getDistinctStream());
        filters.save();
    }

    public void sortItems() {
        final Consumer<List<TankerloadReportDto>> sorter = items ->
                items.sort(comparing(TankerloadReportDto::getLoadingOrderPosition,
                            orderPositionSorter::sortOrderPositions)
                        .thenComparing(TankerloadReportDto::getId));

        dataTableContextSorter.sort(DataTablePath.TANKERLOADS.getDataTableId(), sorter, items, viewIsCreated);
    }

    private Stream<TankerloadReportDto> getDistinctStream() {
        return items.stream()
                .distinct();
    }

    public void onCargoTypeChange() {
        filters.setCustomers(new ArrayList<>());
        filters.setMtrNode(null);
        filters.setOilType(null);
    }

    public void onTankerTypeChange() {
        filters.setTankerSubType(null);
        filters.setTankerSubSubType(null);
    }

    public void onTankerSubTypeChange() {
        filters.setTankerSubSubType(null);
    }

    public TankerloadDto create() {
        return TankerloadDto.builder()
                .shipmentCondition(shipmentCondition)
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

    public String getPeriod() {
        val locale = localeController.getLocale();

        if (filters.getPeriodType() == ShippingPeriodType.MONTH) {
            return FormatUtils.getLocalizedYearMonth(filters.getMonth(), locale);
        }

        return FormatUtils.getLocalizedPeriod(filters.getSince(), filters.getTill(), locale);
    }

    public void prepareReport() {
        printedForms = tankerloadPrintedFormConverter.convert(
                tankerloadService.getPrintedForms(filters.toSearchCriteria(shipmentCondition.getId())));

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
        if (!CollectionUtils.isEmpty(printedForms)) {
            List<YearMonth> dates;

            if (filters.getPeriodType() == ShippingPeriodType.MONTH) {
                dates = List.of(filters.getMonth());
            } else {
                dates = List.of(filters.getSince(), filters.getTill());
            }
            excelExporter.downloadReport(printedForms, dates);
        }
        printedForms = Collections.emptyList();
    }

    public boolean isTankerTypeFilled() {
        return filters.getTankerType() != null;
    }

    @Getter
    @FieldDefaults(level = AccessLevel.PRIVATE)
    public static class TankerloadSummaryInfo extends SummaryInfo<TankerloadReportDto> {
        BigDecimal plannedMassGross = BigDecimal.ZERO;
        BigDecimal actualMassGross = BigDecimal.ZERO;
        BigDecimal actualMass = BigDecimal.ZERO;
        BigDecimal actualBarrelVolume = BigDecimal.ZERO;

        protected TankerloadSummaryInfo() {
            super();
        }

        @Override
        protected void resetValues() {
            plannedMassGross = BigDecimal.ZERO;
            actualMassGross = BigDecimal.ZERO;
            actualMass = BigDecimal.ZERO;
            actualBarrelVolume = BigDecimal.ZERO;
        }

        @Override
        protected void addItem(TankerloadReportDto item) {
            plannedMassGross = sum(item, plannedMassGross, TankerloadReportDto::getPlannedGrossVolume);
            actualMassGross = sum(item, actualMassGross, TankerloadReportDto::getShippedGross);
            actualMass = sum(item, actualMass, TankerloadReportDto::getShippedVolume);
            actualBarrelVolume = sum(item, actualBarrelVolume, TankerloadReportDto::getShippedBarrels);
        }
    }

    @Component
    @ViewScoped
    @Getter
    @Setter
    @FieldDefaults(level = AccessLevel.PRIVATE)
    public static class Filters implements IFilters, Serializable, LoadingDatesFilters {
        final WorkplaceSettingsHolder workplaceSettings;

        final WorkplaceFilter<ShippingPeriodType> periodTypeFilter;
        final WorkplaceFilter<YearMonth> monthFilter;
        final WorkplaceFilter<YearMonth> sinceFilter;
        final WorkplaceFilter<YearMonth> tillFilter;
        final WorkplaceFilter<CargoType> cargoTypeFilter;
        final WorkplaceFilter<Collection<RouteNodeDto>> portsFilter;
        final WorkplaceFilter<LoadingStatus> loadingStatusFilter;
        final WorkplaceFilter<MaterialTechnicalResourceNodeDto> mtrNodeFilter;
        final WorkplaceFilter<OilTypeDto> oilTypeFilter;
        final WorkplaceFilter<Collection<CounterpartyDto>> customersFilter;
        final WorkplaceFilter<Boolean> showDeletedFilter;
        final WorkplaceFilter<String> tankerFlagFilter;
        final WorkplaceFilter<Collection<UnloadPointDto>> unloadPointsFilter;
        final WorkplaceFilter<Collection<TankerDto>> tankersFilter;
        final WorkplaceFilter<TankerTypeDto> tankerTypeFilter;
        final WorkplaceFilter<TankerSubTypeDto> tankerSubTypeFilter;
        final WorkplaceFilter<TankerSubSubTypeDto> tankerSubSubTypeFilter;
        final WorkplaceFilter<Collection<CounterpartyDto>> surveyorsFilter;
        final WorkplaceFilter<LocalDate> charterPartyDateSinceFilter;
        final WorkplaceFilter<LocalDate> charterPartyDateTillFilter;
        final WorkplaceFilter<LocalDate> shipDateSinceFilter;
        final WorkplaceFilter<LocalDate> shipDateTillFilter;
        final WorkplaceFilter<LocalDate> billOfLadingDateSinceFilter;
        final WorkplaceFilter<LocalDate> billOfLadingDateTillFilter;
        final WorkplaceFilter<String> positionFilter;

        final String username;
        final ResourceBundle messagesBundle;
        ShippingPeriodType periodType;
        YearMonth month;
        YearMonth since;
        YearMonth till;
        CargoType cargoType;
        Collection<RouteNodeDto> ports;
        LoadingStatus loadingStatus;
        MaterialTechnicalResourceNodeDto mtrNode;
        OilTypeDto oilType;
        Collection<CounterpartyDto> customers;
        boolean showDeleted;
        String tankerFlag;
        Collection<UnloadPointDto> unloadPoints;
        Collection<TankerDto> tankers;
        TankerTypeDto tankerType;
        TankerSubTypeDto tankerSubType;
        TankerSubSubTypeDto tankerSubSubType;
        List<CounterpartyDto> surveyors;
        LocalDate charterPartyDateSince;
        LocalDate charterPartyDateTill;
        LocalDate shipDateSince;
        LocalDate shipDateTill;
        LocalDate billOfLadingDateSince;
        LocalDate billOfLadingDateTill;
        String position;

        public Filters(WorkplaceSettingsHolder workplaceSettings,
                       User currentUser,
                       RouteNodesFilterConverter routeNodesFilterConverter,
                       MaterialTechnicalResourceNodeFilterConverter mtrNodeFilterConverter,
                       OilTypeFilterConverter oilTypeFilterConverter,
                       CounterpartiesFilterConverter customersFilterConverter,
                       UnloadPointsFilterConverter unloadPointsFilterConverter,
                       TankersFilterConverter tankersFilterConverter,
                       TankerTypeFilterConverter tankerTypeFilterConverter,
                       TankerSubTypeFilterConverter tankerSubTypeFilterConverter,
                       TankerSubSubTypeFilterConverter tankerSubSubTypeFilterConverter,
                       CounterpartiesFilterConverter counterpartiesFilterConverter,
                       ResourceBundle messagesBundle) {

            this.workplaceSettings = workplaceSettings;
            this.username = currentUser.getUsername();
            this.messagesBundle = messagesBundle;

            periodTypeFilter = WorkplaceFilter.ofEnum("periodTypeFilter", ShippingPeriodType.class);
            monthFilter = WorkplaceFilter.ofYearMonth("monthFilter");
            sinceFilter = WorkplaceFilter.ofYearMonth("sinceFilter");
            tillFilter = WorkplaceFilter.ofYearMonth("tillFilter");
            cargoTypeFilter = WorkplaceFilter.ofEnum("cargoTypeFilter", CargoType.class);
            portsFilter = new WorkplaceFilter<>("portsFilter", routeNodesFilterConverter);
            loadingStatusFilter = WorkplaceFilter.ofEnum("loadingStatusFilter", LoadingStatus.class);
            mtrNodeFilter = new WorkplaceFilter<>("mtrNodeFilter", mtrNodeFilterConverter);
            oilTypeFilter = new WorkplaceFilter<>("oilTypeFilter", oilTypeFilterConverter);
            customersFilter = new WorkplaceFilter<>("customersFilter", customersFilterConverter);
            showDeletedFilter = WorkplaceFilter.ofBoolean("showDeletedFilter");
            tankerFlagFilter = WorkplaceFilter.ofString("tankerFlagFilter");
            unloadPointsFilter = new WorkplaceFilter<>("unloadPointsFilter", unloadPointsFilterConverter);
            tankersFilter = new WorkplaceFilter<>("tankersFilter", tankersFilterConverter);
            tankerTypeFilter = new WorkplaceFilter<>("tankerTypeFilter", tankerTypeFilterConverter);
            tankerSubTypeFilter = new WorkplaceFilter<>("tankerSubTypeFilter", tankerSubTypeFilterConverter);
            tankerSubSubTypeFilter = new WorkplaceFilter<>("tankerSubSubTypeFilter",
                tankerSubSubTypeFilterConverter);
            surveyorsFilter = new WorkplaceFilter<>("surveyorsFilter", counterpartiesFilterConverter);
            charterPartyDateSinceFilter = WorkplaceFilter.ofLocalDate("charterPartyDateSinceFilter");
            charterPartyDateTillFilter = WorkplaceFilter.ofLocalDate("charterPartyDateTillFilter");
            shipDateSinceFilter = WorkplaceFilter.ofLocalDate("shipDateSinceFilter");
            shipDateTillFilter = WorkplaceFilter.ofLocalDate("shipDateTillFilter");
            billOfLadingDateSinceFilter = WorkplaceFilter.ofLocalDate("billOfLadingDateSinceFilter");
            billOfLadingDateTillFilter = WorkplaceFilter.ofLocalDate("billOfLadingDateTillFilter");
            positionFilter = WorkplaceFilter.ofString("positionFilter");

            setFiltersValues();
        }

        @Override
        public void setFiltersValues() {
            periodType = workplaceSettings.getFilterValue(periodTypeFilter)
                    .orElse(ShippingPeriodType.MONTH);
            month = workplaceSettings.getFilterValue(monthFilter)
                .orElseGet(YearMonth::now);
            since = workplaceSettings.getFilterValue(sinceFilter)
                    .orElseGet(YearMonth::now);
            till = workplaceSettings.getFilterValue(tillFilter)
                    .orElseGet(YearMonth::now);
            cargoType = workplaceSettings.getFilterValue(cargoTypeFilter)
                    .orElse(null);
            ports = new ArrayList<>(workplaceSettings.getFilterValue(portsFilter)
                    .orElseGet(ArrayList::new));
            loadingStatus = workplaceSettings.getFilterValue(loadingStatusFilter)
                    .orElse(null);
            mtrNode = workplaceSettings.getFilterValue(mtrNodeFilter)
                    .orElse(null);
            oilType = workplaceSettings.getFilterValue(oilTypeFilter)
                    .orElse(null);
            customers = new ArrayList<>(workplaceSettings.getFilterValue(customersFilter)
                    .orElseGet(ArrayList::new));
            showDeleted = workplaceSettings.getFilterValue(showDeletedFilter)
                    .orElse(false);
            tankerFlag = workplaceSettings.getFilterValue(tankerFlagFilter)
                    .orElse(null);
            unloadPoints = workplaceSettings.getFilterValue(unloadPointsFilter)
                    .orElseGet(ArrayList::new);
            tankers = new ArrayList<>(workplaceSettings.getFilterValue(tankersFilter)
                    .orElseGet(ArrayList::new));
            tankerType = workplaceSettings.getFilterValue(tankerTypeFilter)
                    .orElse(null);
            tankerSubType = workplaceSettings.getFilterValue(tankerSubTypeFilter)
                    .orElse(null);
            tankerSubSubType = workplaceSettings.getFilterValue(tankerSubSubTypeFilter)
                    .orElse(null);
            surveyors = new ArrayList<>(workplaceSettings.getFilterValue(surveyorsFilter)
                    .orElseGet(ArrayList::new));
            charterPartyDateSince = workplaceSettings.getFilterValue(charterPartyDateSinceFilter)
                    .orElse(null);
            charterPartyDateTill = workplaceSettings.getFilterValue(charterPartyDateTillFilter)
                    .orElse(null);
            shipDateSince = workplaceSettings.getFilterValue(shipDateSinceFilter)
                    .orElse(null);
            shipDateTill = workplaceSettings.getFilterValue(shipDateTillFilter)
                    .orElse(null);
            billOfLadingDateSince = workplaceSettings.getFilterValue(billOfLadingDateSinceFilter)
                    .orElse(null);
            billOfLadingDateTill = workplaceSettings.getFilterValue(billOfLadingDateTillFilter)
                    .orElse(null);
            position = workplaceSettings.getFilterValue(positionFilter)
                    .orElse(null);
        }

        @Override
        public void save() {
            workplaceSettings.setFilterValue(periodTypeFilter, periodType);
            workplaceSettings.setFilterValue(monthFilter, month);
            workplaceSettings.setFilterValue(sinceFilter, since);
            workplaceSettings.setFilterValue(tillFilter, till);
            workplaceSettings.setFilterValue(cargoTypeFilter, cargoType);
            workplaceSettings.setFilterValue(portsFilter, ports);
            workplaceSettings.setFilterValue(loadingStatusFilter, loadingStatus);
            workplaceSettings.setFilterValue(showDeletedFilter, showDeleted);
            workplaceSettings.setFilterValue(mtrNodeFilter, mtrNode);
            workplaceSettings.setFilterValue(oilTypeFilter, oilType);
            workplaceSettings.setFilterValue(customersFilter, customers);
            workplaceSettings.setFilterValue(tankerFlagFilter, tankerFlag);
            workplaceSettings.setFilterValue(unloadPointsFilter, unloadPoints);
            workplaceSettings.setFilterValue(tankersFilter, tankers);
            workplaceSettings.setFilterValue(tankerTypeFilter, tankerType);
            workplaceSettings.setFilterValue(tankerSubTypeFilter, tankerSubType);
            workplaceSettings.setFilterValue(tankerSubSubTypeFilter, tankerSubSubType);
            workplaceSettings.setFilterValue(surveyorsFilter, surveyors);
            workplaceSettings.setFilterValue(charterPartyDateSinceFilter, charterPartyDateSince);
            workplaceSettings.setFilterValue(charterPartyDateTillFilter, charterPartyDateTill);
            workplaceSettings.setFilterValue(shipDateSinceFilter, shipDateSince);
            workplaceSettings.setFilterValue(shipDateTillFilter, shipDateTill);
            workplaceSettings.setFilterValue(billOfLadingDateSinceFilter, billOfLadingDateSince);
            workplaceSettings.setFilterValue(billOfLadingDateTillFilter, billOfLadingDateTill);
            workplaceSettings.setFilterValue(positionFilter, position);
            workplaceSettings.save();
        }

        @Override
        public void clear() {
            periodType = ShippingPeriodType.MONTH;
            month = YearMonth.now();
            since = YearMonth.now();
            till = YearMonth.now();
            cargoType = null;
            ports = new ArrayList<>();
            loadingStatus = null;
            mtrNode = null;
            oilType = null;
            customers = new ArrayList<>();
            showDeleted = false;
            tankerFlag = null;
            unloadPoints = new ArrayList<>();
            tankers = new ArrayList<>();
            tankerType = null;
            tankerSubType = null;
            tankerSubSubType = null;
            surveyors = new ArrayList<>();
            charterPartyDateSince = null;
            charterPartyDateTill = null;
            shipDateSince = null;
            shipDateTill = null;
            billOfLadingDateSince = null;
            billOfLadingDateTill = null;
            position = null;
        }

        public SearchCriteria toSearchCriteria(UUID shipmentConditionId) {
            return SearchCriteria.builder()
                    .username(username)
                    .periodType(periodType)
                    .month(month)
                    .since(since)
                    .till(till)
                    .cargoType(cargoType)
                    .portIds(extractIds(ports))
                    .loadingStatus(loadingStatus)
                    .mtrNode(mtrNode)
                    .oilType(oilType)
                    .customerIds(extractIds(customers))
                    .showDeleted(showDeleted)
                    .tankerFlag(strip(tankerFlag))
                    .unloadPointIds(extractIds(unloadPoints))
                    .tankerIds(extractIds(tankers))
                    .tankerTypeId(extractField(tankerType, TankerTypeDto::getId))
                    .tankerSubTypeId(extractField(tankerSubType, TankerSubTypeDto::getId))
                    .tankerSubSubTypeId(extractField(tankerSubSubType, TankerSubSubTypeDto::getId))
                    .surveyorIds(extractIds(surveyors))
                    .shipmentConditionId(shipmentConditionId)
                    .charterPartyDateSince(getReportCharterPartyDateSince())
                    .charterPartyDateTill(getReportCharterPartyDateTill())
                    .shipDateSince(getReportShipDateSince())
                    .shipDateTill(getReportShipDateTill())
                    .billOfLadingDateSince(getReportBillOfLadingDateSince())
                    .billOfLadingDateTill(getReportBillOfLadingDateTill())
                    .position(strip(position))
                    .build();
        }

        private String getPeriodValidationMessage() {
            return periodType == ShippingPeriodType.PERIOD
                        && PeriodValidator.isExceedsMaxMonths(since, till, EXTENDED_PERIOD_LIMIT)
                    ? format(messagesBundle.getString("periodExceedsMaxMonths"), EXTENDED_PERIOD_LIMIT)
                    : null;
        }
    }
}
