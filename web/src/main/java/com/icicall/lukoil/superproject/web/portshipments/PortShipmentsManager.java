package com.icicall.lukoil.superproject.web.portshipments;

import com.icicall.ideal.idealfaces.components.settingstemplates.IFilters;
import com.icicall.ideal.portal.spring.core.account.WorkplaceFilter;
import com.icicall.ideal.portal.spring.core.user.User;
import com.icicall.ideal.portal.spring.web.account.workplacesettings.WorkplaceSettingsHolder;
import com.icicall.ideal.portal.spring.web.datatable.DataTableContextSorter;
import com.icicall.ideal.portal.spring.web.layout.LocaleController;
import com.icicall.lukoil.superproject.application.portshipments.PortShipmentsService;
import com.icicall.lukoil.superproject.common.oiltypes.OilTypeDto;
import com.icicall.lukoil.superproject.common.tankers.TankerDto;
import com.icicall.lukoil.superproject.common.tankertypes.TankerSubSubTypeDto;
import com.icicall.lukoil.superproject.common.tankertypes.TankerSubTypeDto;
import com.icicall.lukoil.superproject.common.tankertypes.TankerTypeDto;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.enums.ShippingPeriodType;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeDto;
import com.icicall.lukoil.superproject.common.web.portshipments.PortShipmentGroupItem;
import com.icicall.lukoil.superproject.common.web.portshipments.PortShipmentSearchCriteria;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import com.icicall.lukoil.superproject.common.web.shipmentconditions.ShipmentConditionDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.LoadingStatus;
import com.icicall.lukoil.superproject.common.web.unloadpoints.UnloadPointDto;
import com.icicall.lukoil.superproject.common.web.utils.StringUtils;
import com.icicall.lukoil.superproject.web.converters.filterconverters.CounterpartiesFilterConverter;
import com.icicall.lukoil.superproject.web.converters.filterconverters.OilTypeFilterConverter;
import com.icicall.lukoil.superproject.web.converters.filterconverters.RouteNodesFilterConverter;
import com.icicall.lukoil.superproject.web.converters.filterconverters.TankerSubSubTypeFilterConverter;
import com.icicall.lukoil.superproject.web.converters.filterconverters.TankerSubTypeFilterConverter;
import com.icicall.lukoil.superproject.web.converters.filterconverters.TankerTypeFilterConverter;
import com.icicall.lukoil.superproject.web.converters.filterconverters.TankersFilterConverter;
import com.icicall.lukoil.superproject.web.converters.filterconverters.UnloadPointsFilterConverter;
import com.icicall.lukoil.superproject.web.shipmentconditions.ShipmentConditions;
import com.icicall.lukoil.superproject.web.tankerloads.LoadingDatesFilters;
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
import java.util.Objects;
import java.util.ResourceBundle;
import java.util.UUID;
import java.util.function.BinaryOperator;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Stream;

import static com.icicall.lukoil.superproject.common.KsssCodeConstants.ShipmentCondition.SEA;
import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractField;
import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractIds;
import static com.icicall.lukoil.superproject.common.web.utils.StringUtils.strip;
import static com.icicall.lukoil.superproject.web.utils.Constants.EXTENDED_PERIOD_LIMIT;
import static java.text.MessageFormat.format;
import static java.util.Comparator.comparing;
import static java.util.function.BinaryOperator.maxBy;
import static java.util.function.BinaryOperator.minBy;

@Component
@ViewScoped
@FieldDefaults(level = AccessLevel.PRIVATE)
public class PortShipmentsManager implements Serializable {

    final PortShipmentsService service;
    final PortShipmentsExcelExporter excelExporter;
    final PortShipmentsConverter<PortShipmentReportItem> portShipmentsReportConverter;
    final PortShipmentsConverter<PortShipmentsPrintedForm> portShipmentsPrintedFormConverter;
    final ResourceBundle messagesBundle;
    final LocaleController localeController;
    final DataTableContextSorter dataTableContextSorter;
    @Getter
    final Filters filters;
    @Getter
    final ShipmentConditionDto shipmentCondition;

    @Getter
    List<PortShipmentReportItem> items;

    List<PortShipmentsPrintedForm> printedForm;
    boolean viewIsCreated;

    public PortShipmentsManager(PortShipmentsService service,
                                PortShipmentsExcelExporter excelExporter,
                                PortShipmentsConverter<PortShipmentReportItem> portShipmentsReportConverter,
                                PortShipmentsConverter<PortShipmentsPrintedForm> portShipmentsPrintedFormConverter,
                                ResourceBundle messagesBundle,
                                LocaleController localeController,
                                ShipmentConditions shipmentConditions,
                                Filters filters,
                                DataTableContextSorter dataTableContextSorter) {

        this.service = service;
        this.excelExporter = excelExporter;
        this.portShipmentsReportConverter = portShipmentsReportConverter;
        this.portShipmentsPrintedFormConverter = portShipmentsPrintedFormConverter;
        this.messagesBundle = messagesBundle;
        this.localeController = localeController;
        this.filters = filters;
        this.dataTableContextSorter = dataTableContextSorter;
        shipmentCondition = shipmentConditions.getByCode(SEA);
    }

    @PostConstruct
    public void init() {
        update();
        viewIsCreated = true;
    }

    public void update() {
        val periodDurationValidationMessage = filters.getPeriodValidationMessage();
        if (!StringUtils.isBlank(periodDurationValidationMessage)) {
            ToastAssistant.showError(periodDurationValidationMessage);
            return;
        }

        items = portShipmentsReportConverter.convert(service.getAll(
                filters.toSearchCriteria(shipmentCondition.getId())));
        sortItems();

        filters.save();
    }

    public void sortItems() {
        final Consumer<List<PortShipmentReportItem>> sorter = items ->
                items.sort(comparing(PortShipmentReportItem::getPort)
                        .thenComparing(PortShipmentReportItem::getNumber));

        dataTableContextSorter.sort(DataTablePath.PORT_SHIPMENTS.getDataTableId(), sorter, items, viewIsCreated);
    }

    public void prepareReport() {
        printedForm = portShipmentsPrintedFormConverter.convert(service.getAll(
                filters.toSearchCriteria(shipmentCondition.getId())));

        if (CollectionUtils.isEmpty(printedForm)) {
            String message = messagesBundle.getString("resultsNotFound");
            ToastAssistant.showError(message);
            return;
        }

        clickHiddenDownloadButton();
    }

    private void clickHiddenDownloadButton() {
        var script = "document.getElementById('hiddenDownloadButton').click()";
        Ajax.oncomplete(script);
    }

    public void downloadReport() throws IOException {
        if (!CollectionUtils.isEmpty(printedForm)) {
            YearMonth since;
            YearMonth till;

            if (filters.getPeriodType() == ShippingPeriodType.MONTH) {
                since = filters.getMonth();
                till = null;
            } else {
                since = filters.getSince();
                till = filters.getTill();
            }

            excelExporter.downloadReport(printedForm, since, till);
        }
        printedForm = Collections.emptyList();
    }

    public String getPeriod() {
        val locale = localeController.getLocale();

        if (filters.getPeriodType() == ShippingPeriodType.MONTH) {
            return FormatUtils.getLocalizedYearMonth(filters.getMonth(), locale);
        }

        return FormatUtils.getLocalizedPeriod(filters.getSince(), filters.getTill(), locale);
    }

    public void onTankerTypeChange() {
        filters.setTankerSubType(null);
        filters.setTankerSubSubType(null);
    }

    public void onTankerSubTypeChange() {
        filters.setTankerSubSubType(null);
    }

    public boolean isTankerTypeFilled() {
        return filters.getTankerType() != null;
    }

    public BigDecimal getTotalPlanValue(PortShipmentGroupItem port) {
        return getTotalVolume(port, PortShipmentReportItem::getPlannedVolume);
    }

    public BigDecimal getTotalFactGrossValue(PortShipmentGroupItem port) {
        return getTotalVolume(port, PortShipmentReportItem::getSummaryFactGross);
    }

    public BigDecimal getTotalFactNetValue(PortShipmentGroupItem port) {
        return getTotalVolume(port, PortShipmentReportItem::getSummaryFactNet);
    }

    public BigDecimal getTotalFactBarrelValue(PortShipmentGroupItem port) {
        return getTotalVolume(port, PortShipmentReportItem::getSummaryFactBbl);
    }

    private BigDecimal getTotalVolume(PortShipmentGroupItem port,
                                      Function<PortShipmentReportItem, BigDecimal> mapper) {

        return items.stream()
                .filter(i -> i.getPort().equals(port))
                .map(mapper)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public void onDateSinceChange() {
        updatePeriodBoundary(
                Stream.of(filters.getReportCharterPartyDateSince(),
                        filters.getReportShipDateSince(),
                        filters.getReportBillOfLadingDateSince()),
                minBy(LocalDate::compareTo),
                filters::setSince);
    }

    public void onDateTillChange() {
        updatePeriodBoundary(
                Stream.of(filters.getReportCharterPartyDateTill(),
                        filters.getReportShipDateTill(),
                        filters.getReportBillOfLadingDateTill()),
                maxBy(LocalDate::compareTo),
                filters::setTill);
    }

    private void updatePeriodBoundary(Stream<LocalDate> dates,
                                      BinaryOperator<LocalDate> extremeSelector,
                                      Consumer<YearMonth> boundarySetter) {

        dates.filter(Objects::nonNull)
                .reduce(extremeSelector)
                .map(YearMonth::from)
                .ifPresent(boundarySetter);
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
        final WorkplaceFilter<Collection<RouteNodeDto>> portsFilter;
        final WorkplaceFilter<LoadingStatus> loadingStatusFilter;
        final WorkplaceFilter<OilTypeDto> oilTypeFilter;
        final WorkplaceFilter<Collection<CounterpartyDto>> customersFilter;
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
        Collection<RouteNodeDto> ports;
        LoadingStatus loadingStatus;
        MaterialTechnicalResourceNodeDto mtrNode;
        OilTypeDto oilType;
        Collection<CounterpartyDto> customers;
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
            portsFilter = new WorkplaceFilter<>("portsFilter", routeNodesFilterConverter);
            loadingStatusFilter = WorkplaceFilter.ofEnum("loadingStatusFilter", LoadingStatus.class);
            oilTypeFilter = new WorkplaceFilter<>("oilTypeFilter", oilTypeFilterConverter);
            customersFilter = new WorkplaceFilter<>("customersFilter", customersFilterConverter);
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
            ports = new ArrayList<>(workplaceSettings.getFilterValue(portsFilter)
                    .orElseGet(ArrayList::new));
            loadingStatus = workplaceSettings.getFilterValue(loadingStatusFilter)
                    .orElse(null);
            oilType = workplaceSettings.getFilterValue(oilTypeFilter)
                    .orElse(null);
            customers = new ArrayList<>(workplaceSettings.getFilterValue(customersFilter)
                    .orElseGet(ArrayList::new));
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
            workplaceSettings.setFilterValue(portsFilter, ports);
            workplaceSettings.setFilterValue(loadingStatusFilter, loadingStatus);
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
            ports = new ArrayList<>();
            loadingStatus = null;
            oilType = null;
            customers = new ArrayList<>();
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

        public PortShipmentSearchCriteria toSearchCriteria(UUID shipmentConditionId) {
            return PortShipmentSearchCriteria.builder()
                    .username(username)
                    .since(getReportPeriodSince())
                    .till(getReportPeriodTill())
                    .portIds(extractIds(ports))
                    .loadingStatus(loadingStatus)
                    .oilType(oilType)
                    .customerIds(extractIds(customers))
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

        YearMonth getReportPeriodSince() {
            if (periodType == ShippingPeriodType.MONTH) {
                return month;
            } else if (periodType == ShippingPeriodType.PERIOD) {
                return since;
            }
            return null;
        }

        YearMonth getReportPeriodTill() {
            if (periodType == ShippingPeriodType.MONTH) {
                return month;
            } else if (periodType == ShippingPeriodType.PERIOD) {
                return till;
            }
            return null;
        }

        private String getPeriodValidationMessage() {
            return periodType == ShippingPeriodType.PERIOD
                        && PeriodValidator.isExceedsMaxMonths(since, till, EXTENDED_PERIOD_LIMIT)
                    ? format(messagesBundle.getString("periodExceedsMaxMonths"), EXTENDED_PERIOD_LIMIT)
                    : null;
        }
    }
}
