package com.icicall.lukoil.superproject.web.portshipments;

import com.icicall.ideal.idealfaces.components.settingstemplates.IFilters;
import com.icicall.ideal.portal.spring.core.account.WorkplaceFilter;
import com.icicall.ideal.portal.spring.core.user.User;
import com.icicall.ideal.portal.spring.web.account.workplacesettings.WorkplaceSettingsHolder;
import com.icicall.ideal.portal.spring.web.layout.LocaleController;
import com.icicall.lukoil.superproject.application.portshipments.PortShipmentsService;
import com.icicall.lukoil.superproject.common.KsssCodeConstants;
import com.icicall.lukoil.superproject.common.oiltypes.OilTypeDto;
import com.icicall.lukoil.superproject.common.tankers.TankerDto;
import com.icicall.lukoil.superproject.common.tankertypes.TankerSubSubTypeDto;
import com.icicall.lukoil.superproject.common.tankertypes.TankerSubTypeDto;
import com.icicall.lukoil.superproject.common.tankertypes.TankerTypeDto;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.enums.ShippingPeriodType;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeDto;
import com.icicall.lukoil.superproject.common.web.portshipments.PortShipmentGroupItem;
import com.icicall.lukoil.superproject.common.web.portshipments.PortShipmentReportDto;
import com.icicall.lukoil.superproject.common.web.portshipments.PortShipmentSearchCriteria;
import com.icicall.lukoil.superproject.common.web.portshipments.PortShipmentsPrintedForm;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import com.icicall.lukoil.superproject.common.web.shipmentconditions.ShipmentConditionDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.LoadingStatus;
import com.icicall.lukoil.superproject.common.web.unloadpoints.UnloadPointDto;
import com.icicall.lukoil.superproject.web.converters.filterconverters.CounterpartiesFilterConverter;
import com.icicall.lukoil.superproject.web.converters.filterconverters.CounterpartyFilterConverter;
import com.icicall.lukoil.superproject.web.converters.filterconverters.OilTypeFilterConverter;
import com.icicall.lukoil.superproject.web.converters.filterconverters.RouteNodeFilterConverter;
import com.icicall.lukoil.superproject.web.converters.filterconverters.TankerFilterConverter;
import com.icicall.lukoil.superproject.web.converters.filterconverters.TankerSubSubTypeFilterConverter;
import com.icicall.lukoil.superproject.web.converters.filterconverters.TankerSubTypeFilterConverter;
import com.icicall.lukoil.superproject.web.converters.filterconverters.TankerTypeFilterConverter;
import com.icicall.lukoil.superproject.web.converters.filterconverters.UnloadPointFilterConverter;
import com.icicall.lukoil.superproject.web.shipmentconditions.ShipmentConditions;
import com.icicall.lukoil.superproject.web.utils.FormatUtils;
import com.icicall.lukoil.superproject.web.utils.ToastAssistant;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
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
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.ResourceBundle;
import java.util.function.Function;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractField;
import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractIds;
import static com.icicall.lukoil.superproject.common.web.utils.StringUtils.strip;
import static com.icicall.lukoil.superproject.web.utils.Constants.LINE_BREAK;
import static com.icicall.lukoil.superproject.web.utils.FormatUtils.formatDecimalValue;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class PortShipmentsManager implements Serializable {

    final PortShipmentsService service;
    final PortShipmentsExcelExporter excelExporter;
    final ShipmentConditions shipmentConditions;
    final ResourceBundle messagesBundle;
    final ResourceBundle applicationBundle;
    final LocaleController localeController;
    @Getter
    final Filters filters;

    @Getter
    List<PortShipmentReportDto> items;

    List<PortShipmentsPrintedForm> printedForm;

    @PostConstruct
    public void init() {
        update();
    }

    public void update() {
        if (filters.isPeriodMoreThanYear()) {
            ToastAssistant.showError(messagesBundle.getString("shippingPeriodCannotBeMoreThanYear"));
            return;
        }

        items = service.getReports(filters.toSearchCriteria());

        filters.save();
    }

    public void prepareReport() {
        printedForm = service.getPrintedForm(filters.toSearchCriteria());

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
            excelExporter.downloadReport(printedForm, YearMonth.now(), YearMonth.now());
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

    public ShipmentConditionDto getSeaShipmentCondition() {
        return shipmentConditions.getByCode(KsssCodeConstants.ShipmentCondition.SEA);
    }

    public boolean isTankerTypeFilled() {
        return filters.getTankerType() != null;
    }

    public String getFactGrossValue(PortShipmentReportDto item) {
        return getFactValue(item, PortShipmentReportDto.ActData.VolumeHolder::getGrossVolume);
    }

    public String getFactNetValue(PortShipmentReportDto item) {
        return getFactValue(item, PortShipmentReportDto.ActData.VolumeHolder::getNetVolume);
    }

    public String getFactBarrelValue(PortShipmentReportDto item) {
        return getFactValue(item, PortShipmentReportDto.ActData.VolumeHolder::getBarrelVolume);
    }

    private String getFactValue(PortShipmentReportDto item,
                                Function<PortShipmentReportDto.ActData.VolumeHolder, BigDecimal> mapper) {

        return item.getSummaryVolumes()
                .stream()
                .map(mapper)
                .map(v -> formatDecimalValue("#,##0.000", v))
                .collect(Collectors.joining(LINE_BREAK));
    }

    public BigDecimal getTotalPlanValue(PortShipmentGroupItem port) {
        return items.stream()
                .filter(i -> i.getPort().equals(port))
                .map(PortShipmentReportDto::getPlannedVolume)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal getTotalFactGrossValue(PortShipmentGroupItem port) {
        return getTotalFactVolume(port, PortShipmentReportDto.ActData.VolumeHolder::getGrossVolume);
    }

    public BigDecimal getTotalFactNetValue(PortShipmentGroupItem port) {
        return getTotalFactVolume(port, PortShipmentReportDto.ActData.VolumeHolder::getNetVolume);
    }

    public BigDecimal getTotalFactBarrelValue(PortShipmentGroupItem port) {
        return getTotalFactVolume(port, PortShipmentReportDto.ActData.VolumeHolder::getBarrelVolume);
    }

    private BigDecimal getTotalFactVolume(PortShipmentGroupItem port,
                                          Function<PortShipmentReportDto.ActData.VolumeHolder, BigDecimal> mapper) {

        return items.stream()
                .filter(i -> i.getPort().equals(port))
                .flatMap(p -> p.getSummaryVolumes().stream())
                .map(mapper)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public String getOilType(PortShipmentReportDto item) {
        val oilTypes = item.getPlanBatches()
                .stream()
                .map(PortShipmentReportDto.PlanBatchData::getOilType)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        if (oilTypes.size() == 1) {
            return oilTypes.iterator().next().getLocalizedName(localeController.getLocale());
        } else if (oilTypes.size() > 1) {
            return applicationBundle.getString("asterisk");
        }

        return null;
    }

    public String getBuyer(PortShipmentReportDto item) {
        return item.getBuyers()
                .stream()
                .map(b -> b.getLocalizedName(localeController.getLocale()))
                .collect(Collectors.joining(", "));
    }

    public String getContract(PortShipmentReportDto item) {
        val contracts = item.getPlanBatches()
                .stream()
                .map(PortShipmentReportDto.PlanBatchData::getContract)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        if (contracts.size() == 1) {
            return contracts.iterator().next().getFullNumber();
        } else if (contracts.size() > 1) {
            return applicationBundle.getString("asterisk");
        }

        return null;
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
        final WorkplaceFilter<LoadingStatus> loadingStatusFilter;
        final WorkplaceFilter<OilTypeDto> oilTypeFilter;
        final WorkplaceFilter<CounterpartyDto> customerFilter;
        final WorkplaceFilter<String> tankerFlagFilter;
        final WorkplaceFilter<UnloadPointDto> unloadPointFilter;
        final WorkplaceFilter<TankerDto> tankerFilter;
        final WorkplaceFilter<TankerTypeDto> tankerTypeFilter;
        final WorkplaceFilter<TankerSubTypeDto> tankerSubTypeFilter;
        final WorkplaceFilter<TankerSubSubTypeDto> tankerSubSubTypeFilter;
        final WorkplaceFilter<Collection<CounterpartyDto>> surveyorsFilter;

        final String username;
        ShippingPeriodType periodType;
        YearMonth month;
        YearMonth since;
        YearMonth till;
        RouteNodeDto port;
        LoadingStatus loadingStatus;
        MaterialTechnicalResourceNodeDto mtrNode;
        OilTypeDto oilType;
        CounterpartyDto customer;
        String tankerFlag;
        UnloadPointDto unloadPoint;
        TankerDto tanker;
        TankerTypeDto tankerType;
        TankerSubTypeDto tankerSubType;
        TankerSubSubTypeDto tankerSubSubType;
        List<CounterpartyDto> surveyors;

        public Filters(WorkplaceSettingsHolder workplaceSettings,
                       User currentUser,
                       RouteNodeFilterConverter routeNodeFilterConverter,
                       OilTypeFilterConverter oilTypeFilterConverter,
                       CounterpartyFilterConverter counterpartyFilterConverter,
                       UnloadPointFilterConverter unloadPointFilterConverter,
                       TankerFilterConverter tankerFilterConverter,
                       TankerTypeFilterConverter tankerTypeFilterConverter,
                       TankerSubTypeFilterConverter tankerSubTypeFilterConverter,
                       TankerSubSubTypeFilterConverter tankerSubSubTypeFilterConverter,
                       CounterpartiesFilterConverter counterpartiesFilterConverter) {

            this.workplaceSettings = workplaceSettings;
            this.username = currentUser.getUsername();

            periodTypeFilter = WorkplaceFilter.ofEnum("periodTypeFilter", ShippingPeriodType.class);
            monthFilter = WorkplaceFilter.ofYearMonth("monthFilter");
            sinceFilter = WorkplaceFilter.ofYearMonth("sinceFilter");
            tillFilter = WorkplaceFilter.ofYearMonth("tillFilter");
            portFilter = new WorkplaceFilter<>("portFilter", routeNodeFilterConverter);
            loadingStatusFilter = WorkplaceFilter.ofEnum("loadingStatusFilter", LoadingStatus.class);
            oilTypeFilter = new WorkplaceFilter<>("oilTypeFilter", oilTypeFilterConverter);
            customerFilter = new WorkplaceFilter<>("customerFilter", counterpartyFilterConverter);
            tankerFlagFilter = WorkplaceFilter.ofString("tankerFlagFilter");
            unloadPointFilter = new WorkplaceFilter<>("unloadPointFilter", unloadPointFilterConverter);
            tankerFilter = new WorkplaceFilter<>("tankerFilter", tankerFilterConverter);
            tankerTypeFilter = new WorkplaceFilter<>("tankerTypeFilter", tankerTypeFilterConverter);
            tankerSubTypeFilter = new WorkplaceFilter<>("tankerSubTypeFilter", tankerSubTypeFilterConverter);
            tankerSubSubTypeFilter = new WorkplaceFilter<>("tankerSubSubTypeFilter",
                    tankerSubSubTypeFilterConverter);
            surveyorsFilter = new WorkplaceFilter<>("surveyorsFilter", counterpartiesFilterConverter);

            setFiltersValues();
        }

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
            loadingStatus = workplaceSettings.getFilterValue(loadingStatusFilter)
                    .orElse(null);
            oilType = workplaceSettings.getFilterValue(oilTypeFilter)
                    .orElse(null);
            customer = workplaceSettings.getFilterValue(customerFilter)
                    .orElse(null);
            tankerFlag = workplaceSettings.getFilterValue(tankerFlagFilter)
                    .orElse(null);
            unloadPoint = workplaceSettings.getFilterValue(unloadPointFilter)
                    .orElse(null);
            tanker = workplaceSettings.getFilterValue(tankerFilter)
                    .orElse(null);
            tankerType = workplaceSettings.getFilterValue(tankerTypeFilter)
                    .orElse(null);
            tankerSubType = workplaceSettings.getFilterValue(tankerSubTypeFilter)
                    .orElse(null);
            tankerSubSubType = workplaceSettings.getFilterValue(tankerSubSubTypeFilter)
                    .orElse(null);
            surveyors = new ArrayList<>(workplaceSettings.getFilterValue(surveyorsFilter)
                    .orElseGet(ArrayList::new));
        }

        public void save() {
            workplaceSettings.setFilterValue(periodTypeFilter, periodType);
            workplaceSettings.setFilterValue(monthFilter, month);
            workplaceSettings.setFilterValue(sinceFilter, since);
            workplaceSettings.setFilterValue(tillFilter, till);
            workplaceSettings.setFilterValue(portFilter, port);
            workplaceSettings.setFilterValue(loadingStatusFilter, loadingStatus);
            workplaceSettings.setFilterValue(oilTypeFilter, oilType);
            workplaceSettings.setFilterValue(customerFilter, customer);
            workplaceSettings.setFilterValue(tankerFlagFilter, tankerFlag);
            workplaceSettings.setFilterValue(unloadPointFilter, unloadPoint);
            workplaceSettings.setFilterValue(tankerFilter, tanker);
            workplaceSettings.setFilterValue(tankerTypeFilter, tankerType);
            workplaceSettings.setFilterValue(tankerSubTypeFilter, tankerSubType);
            workplaceSettings.setFilterValue(tankerSubSubTypeFilter, tankerSubSubType);
            workplaceSettings.setFilterValue(surveyorsFilter, surveyors);
            workplaceSettings.save();
        }

        @Override
        public void clear() {
            periodType = ShippingPeriodType.MONTH;
            month = YearMonth.now();
            since = YearMonth.now();
            till = YearMonth.now();
            port = null;
            loadingStatus = null;
            oilType = null;
            customer = null;
            tankerFlag = null;
            unloadPoint = null;
            tanker = null;
            tankerType = null;
            tankerSubType = null;
            tankerSubSubType = null;
            surveyors = new ArrayList<>();
        }

        public PortShipmentSearchCriteria toSearchCriteria() {
            return PortShipmentSearchCriteria.builder()
                    .username(username)
                    .periodType(periodType)
                    .month(month)
                    .since(since)
                    .till(till)
                    .port(port)
                    .loadingStatus(loadingStatus)
                    .oilType(oilType)
                    .customer(customer)
                    .tankerFlag(strip(tankerFlag))
                    .unloadPointId(extractField(unloadPoint, UnloadPointDto::getId))
                    .tankerId(extractField(tanker, TankerDto::getId))
                    .tankerTypeId(extractField(tankerType, TankerTypeDto::getId))
                    .tankerSubTypeId(extractField(tankerSubType, TankerSubTypeDto::getId))
                    .tankerSubSubTypeId(extractField(tankerSubSubType, TankerSubSubTypeDto::getId))
                    .surveyorIds(extractIds(surveyors))
                    .build();
        }

        private boolean isPeriodMoreThanYear() {
            return periodType == ShippingPeriodType.PERIOD
                    && ChronoUnit.MONTHS.between(since, till) > 11;
        }
    }
}
