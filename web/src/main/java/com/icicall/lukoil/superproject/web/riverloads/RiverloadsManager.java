package com.icicall.lukoil.superproject.web.riverloads;

import com.icicall.ideal.idealfaces.components.settingstemplates.IFilters;
import com.icicall.ideal.portal.spring.core.account.WorkplaceFilter;
import com.icicall.ideal.portal.spring.core.user.User;
import com.icicall.ideal.portal.spring.web.account.workplacesettings.WorkplaceSettingsHolder;
import com.icicall.ideal.portal.spring.web.datatable.DataTableContextSorter;
import com.icicall.ideal.portal.spring.web.layout.LocaleController;
import com.icicall.lukoil.superproject.application.common.RequestResult;
import com.icicall.lukoil.superproject.application.tankerloads.TankerloadService;
import com.icicall.lukoil.superproject.application.tankers.TankerService;
import com.icicall.lukoil.superproject.common.tankers.TankerDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.enums.ReadinessStatus;
import com.icicall.lukoil.superproject.common.web.enums.ShippingPeriodType;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeDto;
import com.icicall.lukoil.superproject.common.web.riverloads.RiverloadGroupItem;
import com.icicall.lukoil.superproject.common.web.riverloads.RiverloadPrintedForm;
import com.icicall.lukoil.superproject.common.web.riverloads.RiverloadReportDto;
import com.icicall.lukoil.superproject.common.web.riverloads.RiverloadSearchCriteria;
import com.icicall.lukoil.superproject.common.web.riverloads.VettingInspectionStatus;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import com.icicall.lukoil.superproject.common.web.shipmentconditions.ShipmentConditionDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadPositionDto;
import com.icicall.lukoil.superproject.common.web.utils.StringUtils;
import com.icicall.lukoil.superproject.domain.main.tankerloads.Tankerload;
import com.icicall.lukoil.superproject.web.converters.filterconverters.MaterialTechnicalResourceNodeFilterConverter;
import com.icicall.lukoil.superproject.web.converters.filterconverters.RouteNodeFilterConverter;
import com.icicall.lukoil.superproject.web.converters.filterconverters.TankersFilterConverter;
import com.icicall.lukoil.superproject.web.downloadreports.riverloads.RiverloadsExcelExporter;
import com.icicall.lukoil.superproject.web.shipmentconditions.ShipmentConditions;
import com.icicall.lukoil.superproject.web.summary.SummaryInfo;
import com.icicall.lukoil.superproject.web.utils.Constants;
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
import org.primefaces.event.RowEditEvent;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import javax.annotation.PostConstruct;
import javax.faces.view.ViewScoped;
import java.io.IOException;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.ResourceBundle;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static com.icicall.lukoil.superproject.common.KsssCodeConstants.ShipmentCondition.RIVER;
import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractField;
import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractIds;
import static com.icicall.lukoil.superproject.common.web.utils.StringUtils.strip;
import static com.icicall.lukoil.superproject.web.utils.Constants.STANDARD_PERIOD_LIMIT;
import static java.text.MessageFormat.format;
import static java.util.Comparator.comparing;
import static java.util.Comparator.naturalOrder;
import static java.util.Comparator.nullsLast;

@Component
@ViewScoped
@FieldDefaults(level = AccessLevel.PRIVATE)
public class RiverloadsManager implements Serializable {
    final TankerloadService tankerloadService;
    final TankerService tankerService;
    final RiverloadCopyStrategy copyStrategy;
    final ResourceBundle messagesBundle;
    final LocaleController localeController;
    final DataTableContextSorter dataTableContextSorter;
    @Getter
    final Filters filters;
    @Getter
    final ShipmentConditionDto shipmentCondition;
    final RiverloadsExcelExporter excelExporter;

    RiverloadReportDto editorItemCache = new RiverloadReportDto();
    @Getter
    RiverloadSummaryInfo totalInfo = new RiverloadSummaryInfo();
    @Getter
    List<RiverloadReportDto> items = new ArrayList<>();
    List<RiverloadPrintedForm> printedForms;
    boolean viewIsCreated = false;

    public RiverloadsManager(TankerloadService tankerloadService,
                             TankerService tankerService,
                             RiverloadCopyStrategy copyStrategy,
                             ResourceBundle messagesBundle,
                             LocaleController localeController,
                             Filters filters,
                             ShipmentConditions shipmentConditions,
                             RiverloadsExcelExporter excelExporter,
                             DataTableContextSorter dataTableContextSorter) {

        this.tankerloadService = tankerloadService;
        this.tankerService = tankerService;
        this.copyStrategy = copyStrategy;
        this.messagesBundle = messagesBundle;
        this.localeController = localeController;
        this.filters = filters;
        this.shipmentCondition = shipmentConditions.getByCode(RIVER);
        this.excelExporter = excelExporter;
        this.dataTableContextSorter = dataTableContextSorter;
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

        items.clear();
        items.addAll(tankerloadService.getReport(filters.toSearchCriteria(shipmentCondition.getId())));
        sortItems();
        fillPositionNumbers();
        totalInfo.recalculate(items);
        filters.save();
    }

    public void sortItems() {
        final Consumer<List<RiverloadReportDto>> sorter = items ->
                items.sort(comparing((RiverloadReportDto r) -> r.getPortAndBerth().getName())
                        .thenComparing(r -> r.getPortAndBerth().getBerth(), nullsLast(naturalOrder()))
                        .thenComparing(RiverloadReportDto::getShippingDate, nullsLast(naturalOrder()))
                        .thenComparing(RiverloadReportDto::getApproachDate, nullsLast(naturalOrder()))
                        .thenComparing(RiverloadReportDto::getId));

        dataTableContextSorter.sort(DataTablePath.RIVERLOADS.getDataTableId(), sorter, items, viewIsCreated);
    }

    private void fillPositionNumbers() {
        items.stream()
                .collect(Collectors.groupingBy(RiverloadReportDto::getPortAndBerth))
                .forEach((groupKey, groupItems) ->
                        IntStream.range(0, groupItems.size())
                                .forEach(i -> groupItems.get(i).setNumber(i + 1)));
    }

    public TankerloadDto create() {
        return TankerloadDto.builder()
                .readinessStatus(ReadinessStatus.COMPLETE)
                .cargoType(CargoType.OIL_PRODUCT)
                .shipmentCondition(shipmentCondition)
                .build();
    }

    public TankerloadDto get(UUID id) {
        return tankerloadService.get(id);
    }

    public TankerloadDto copy(UUID id) {
        return copyStrategy.copy(tankerloadService.get(id));
    }

    public void delete(UUID tankerload) {
        RequestResult<Tankerload> result = tankerloadService.markDeletedRiverload(tankerload);

        if (result.isFailure() && !result.getMessages().isEmpty()) {
            result.getMessages()
                    .forEach(m -> ToastAssistant.showError(messagesBundle.getString(m)));
        }
    }

    public BigDecimal getTotalCargoMass(RiverloadGroupItem group) {
        return calculateTotalMass(group, p -> true);
    }

    public BigDecimal getTotalPlannedNetLoadingMass(RiverloadGroupItem group) {
        return calculateTotalMass(group, p -> !p.isDeleted());
    }

    private BigDecimal calculateTotalMass(RiverloadGroupItem group,
                                          Predicate<TankerloadPositionDto> positionFilter) {

        return items.stream()
                .filter(i -> i.getPortAndBerth().equals(group))
                .map(RiverloadReportDto::getPositions)
                .flatMap(List::stream)
                .filter(positionFilter)
                .map(TankerloadPositionDto::getNetVolume)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public void saveRow(RowEditEvent event) {
        RiverloadReportDto editableItem = (RiverloadReportDto) event.getObject();

        TankerloadDto riverloadToSave = tankerloadService.get(editableItem.getId());

        riverloadToSave.setTanker(editableItem.getTanker());
        riverloadToSave.setShippingDate(editableItem.getShippingDate());
        riverloadToSave.setApproachDate(editableItem.getApproachDate());
        riverloadToSave.setVettingInspectionStatus(editableItem.getVettingInspectionStatus());

        riverloadToSave.getTankerloadComments().clear();
        if (editableItem.getComment().getComment() != null) {
            riverloadToSave.getTankerloadComments().add(editableItem.getComment());
        }

        riverloadToSave.getTankerloadPositions()
                .forEach(savedPosition -> editableItem.getPositions()
                        .stream()
                        .filter(editedPos -> editedPos.equals(savedPosition))
                        .findFirst()
                        .ifPresent(editedPos -> savedPosition.setNetVolume(editedPos.getNetVolume())));

        tankerloadService.saveRiverload(riverloadToSave);

        update();
    }


    public void prepareToEditingRow(RowEditEvent event) {
        RiverloadReportDto editableItem = (RiverloadReportDto) event.getObject();
        editableItem.setTanker(tankerService.get(editableItem.getTanker().getId()));
        editorItemCache = editableItem.toBuilder().build();
    }

    public void prepareToCancelEditingRow(RowEditEvent event) {
        RiverloadReportDto editableItem = (RiverloadReportDto) event.getObject();
        BeanUtils.copyProperties(editorItemCache, editableItem);
    }

    public String getPeriod() {
        val locale = localeController.getLocale();

        if (filters.getPeriodType() == ShippingPeriodType.MONTH) {
            return FormatUtils.getLocalizedYearMonth(filters.getMonth(), locale);
        }

        return FormatUtils.getLocalizedPeriod(filters.getSince(), filters.getTill(), locale);
    }

    public void prepareReport() {
        printedForms = tankerloadService.getPrintedForms(filters.toSearchCriteria(shipmentCondition.getId()));

        if (CollectionUtils.isEmpty(printedForms)) {
            String message = messagesBundle.getString("resultsNotFound");
            ToastAssistant.showError(message);
            return;
        }

        clickHiddenDownloadButton();
    }

    private void clickHiddenDownloadButton() {
        String query = "document.getElementById('hiddenRiverloadsDownloadButton').click()";
        Ajax.oncomplete(query);
    }

    public void downloadReport() throws IOException {
        if (!CollectionUtils.isEmpty(printedForms)) {
            List<YearMonth> shippingDates;

            if (filters.getPeriodType() == ShippingPeriodType.MONTH) {
                shippingDates = List.of(filters.getMonth());
            } else {
                shippingDates = List.of(filters.getSince(), filters.getTill());
            }

            excelExporter.downloadReport(printedForms, shippingDates);
        }
        printedForms = Collections.emptyList();
    }

    @Getter
    @FieldDefaults(level = AccessLevel.PRIVATE)
    public static class RiverloadSummaryInfo extends SummaryInfo<RiverloadReportDto> {
        BigDecimal plannedMassNet = BigDecimal.ZERO;

        protected RiverloadSummaryInfo() {
            super();
        }

        @Override
        protected void resetValues() {
            plannedMassNet = BigDecimal.ZERO;
        }

        @Override
        protected void addItem(RiverloadReportDto item) {
            plannedMassNet = sum(item, plannedMassNet, RiverloadReportDto::getPlannedNetLoadingMass);
        }
    }

    @Component
    @ViewScoped
    @Getter
    @Setter
    @FieldDefaults(level = AccessLevel.PRIVATE)
    public static class Filters implements IFilters, Serializable {
        final WorkplaceSettingsHolder workplaceSettings;

        final WorkplaceFilter<ShippingPeriodType> periodTypeFilter;
        final WorkplaceFilter<YearMonth> monthFilter;
        final WorkplaceFilter<YearMonth> sinceFilter;
        final WorkplaceFilter<YearMonth> tillFilter;
        final WorkplaceFilter<RouteNodeDto> portFilter;
        final WorkplaceFilter<Collection<VettingInspectionStatus>> vettingInspectionStatusesFilter;
        final WorkplaceFilter<MaterialTechnicalResourceNodeDto> mtrNodeFilter;
        final WorkplaceFilter<Boolean> showDeletedFilter;
        final WorkplaceFilter<String> berthFilter;
        final WorkplaceFilter<Collection<TankerDto>> tankersFilter;

        final String username;
        final ResourceBundle messagesBundle;
        ShippingPeriodType periodType;
        YearMonth month;
        YearMonth since;
        YearMonth till;
        RouteNodeDto port;
        List<VettingInspectionStatus> vettingInspectionStatuses;
        MaterialTechnicalResourceNodeDto mtrNode;
        boolean showDeleted;
        String berth;
        Collection<TankerDto> tankers;

        public Filters(WorkplaceSettingsHolder workplaceSettings,
                       User currentUser,
                       RouteNodeFilterConverter routeNodeFilterConverter,
                       MaterialTechnicalResourceNodeFilterConverter mtrNodeFilterConverter,
                       TankersFilterConverter tankersFilterConverter,
                       ResourceBundle messagesBundle) {

            this.workplaceSettings = workplaceSettings;
            this.username = currentUser.getUsername();
            this.messagesBundle = messagesBundle;

            periodTypeFilter = WorkplaceFilter.ofEnum("periodTypeFilter", ShippingPeriodType.class);
            monthFilter = WorkplaceFilter.ofYearMonth("monthFilter");
            sinceFilter = WorkplaceFilter.ofYearMonth("sinceFilter");
            tillFilter = WorkplaceFilter.ofYearMonth("tillFilter");
            portFilter = new WorkplaceFilter<>("portFilter", routeNodeFilterConverter);
            vettingInspectionStatusesFilter = WorkplaceFilter.ofEnumCollection("vettingInspectionStatusFilter",
                    VettingInspectionStatus.class);
            mtrNodeFilter = new WorkplaceFilter<>("mtrNodeFilter", mtrNodeFilterConverter);
            showDeletedFilter = WorkplaceFilter.ofBoolean("showDeletedFilter");
            berthFilter = WorkplaceFilter.ofString("berthFilter");
            tankersFilter = new WorkplaceFilter<>("tankersFilter", tankersFilterConverter);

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
            port = workplaceSettings.getFilterValue(portFilter)
                    .orElse(null);
            vettingInspectionStatuses = new ArrayList<>(
                    workplaceSettings.getFilterValue(vettingInspectionStatusesFilter)
                    .orElseGet(ArrayList::new));
            mtrNode = workplaceSettings.getFilterValue(mtrNodeFilter)
                    .orElse(null);
            showDeleted = workplaceSettings.getFilterValue(showDeletedFilter)
                    .orElse(false);
            tankers = new ArrayList<>(workplaceSettings.getFilterValue(tankersFilter)
                    .orElseGet(ArrayList::new));
            berth = workplaceSettings.getFilterValue(berthFilter)
                    .orElse(null);
        }

        @Override
        public void save() {
            workplaceSettings.setFilterValue(periodTypeFilter, periodType);
            workplaceSettings.setFilterValue(monthFilter, month);
            workplaceSettings.setFilterValue(sinceFilter, since);
            workplaceSettings.setFilterValue(tillFilter, till);
            workplaceSettings.setFilterValue(portFilter, port);
            workplaceSettings.setFilterValue(vettingInspectionStatusesFilter, vettingInspectionStatuses);
            workplaceSettings.setFilterValue(showDeletedFilter, showDeleted);
            workplaceSettings.setFilterValue(mtrNodeFilter, mtrNode);
            workplaceSettings.setFilterValue(tankersFilter, tankers);
            workplaceSettings.setFilterValue(berthFilter, berth);
            workplaceSettings.save();
        }

        @Override
        public void clear() {
            periodType = ShippingPeriodType.MONTH;
            month = YearMonth.now();
            since = YearMonth.now();
            till = YearMonth.now();
            port = null;
            vettingInspectionStatuses = new ArrayList<>();
            mtrNode = null;
            showDeleted = false;
            tankers = new ArrayList<>();
            berth = null;
        }

        public RiverloadSearchCriteria toSearchCriteria(UUID shipmentConditionId) {
            val berths = StringUtils.split(strip(berth), Constants.STRING_FILTER_MULTIPLE_VALUES_SPLITTER_REGEX);

            return RiverloadSearchCriteria.builder()
                    .username(username)
                    .periodType(periodType)
                    .month(month)
                    .since(since)
                    .till(till)
                    .portId(extractField(port, RouteNodeDto::getId))
                    .mtrNodeId(extractField(mtrNode, MaterialTechnicalResourceNodeDto::getId))
                    .showDeleted(showDeleted)
                    .tankerIds(extractIds(tankers))
                    .shipmentConditionId(shipmentConditionId)
                    .berths(berths)
                    .vettingInspectionStatuses(vettingInspectionStatuses)
                    .build();
        }

        private String getPeriodValidationMessage() {
            return periodType == ShippingPeriodType.PERIOD
                        && PeriodValidator.isExceedsMaxMonths(since, till, STANDARD_PERIOD_LIMIT)
                    ? format(messagesBundle.getString("periodExceedsMaxMonths"), STANDARD_PERIOD_LIMIT)
                    : null;
        }
    }
}
