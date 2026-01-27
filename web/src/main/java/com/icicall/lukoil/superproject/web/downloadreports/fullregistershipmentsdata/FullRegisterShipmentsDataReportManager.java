package com.icicall.lukoil.superproject.web.downloadreports.fullregistershipmentsdata;

import com.icicall.ideal.portal.spring.core.account.WorkplaceFilter;
import com.icicall.ideal.portal.spring.core.user.User;
import com.icicall.ideal.portal.spring.web.account.workplacesettings.WorkplaceSettingsHolder;
import com.icicall.lukoil.superproject.application.downloadreports.DownloadReportService;
import com.icicall.lukoil.superproject.common.oiltypes.OilTypeDto;
import com.icicall.lukoil.superproject.common.tankers.TankerDto;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.downloadreports.fullregistershipmentsdata.FullRegisterShipmentsDataSearchCriteria;
import com.icicall.lukoil.superproject.common.web.downloadreports.fullregistershipmentsdata.FullRegisterShipmentsPrintedForm;
import com.icicall.lukoil.superproject.common.web.salesplaces.SalesPlaceDto;
import com.icicall.lukoil.superproject.common.web.utils.StringUtils;
import com.icicall.lukoil.superproject.web.converters.filterconverters.CounterpartiesFilterConverter;
import com.icicall.lukoil.superproject.web.converters.filterconverters.OilTypeFilterConverter;
import com.icicall.lukoil.superproject.web.converters.filterconverters.SalesPlacesFilterConverter;
import com.icicall.lukoil.superproject.web.converters.filterconverters.TankersFilterConverter;
import com.icicall.lukoil.superproject.web.utils.Constants;
import com.icicall.lukoil.superproject.web.utils.ToastAssistant;
import com.icicall.lukoil.superproject.web.validators.PeriodValidator;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.omnifaces.util.Ajax;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import javax.faces.view.ViewScoped;
import java.io.IOException;
import java.io.Serializable;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Collection;
import java.util.ResourceBundle;

import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractField;
import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractIds;
import static com.icicall.lukoil.superproject.common.web.utils.StringUtils.strip;
import static com.icicall.lukoil.superproject.web.utils.Constants.STANDARD_PERIOD_LIMIT;
import static java.text.MessageFormat.format;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class FullRegisterShipmentsDataReportManager {
    final DownloadReportService downloadReportService;
    final FullRegisterShipmentsDataExcelExporter excelExporter;
    final ResourceBundle messagesBundle;
    final ResourceBundle downloadReportBundle;

    @Getter
    final Filters filters;

    FullRegisterShipmentsPrintedForm report;

    public void prepareReport() {
        filters.save();

        if (!isValid()) {
            return;
        }

        report = downloadReportService.getFullRegisterShipmentsDataReport(
                filters.toSearchCriteria(), downloadReportBundle);

        if (CollectionUtils.isEmpty(report.getData())) {
            ToastAssistant.showError(messagesBundle.getString("resultsNotFound"));
            return;
        }

        clickHiddenDownloadButton();
    }

    private boolean isValid() {
        String periodValidationMessage =
                PeriodValidator.isSinceAfterTill(filters.getSincePeriod(), filters.getTillPeriod())
                        ? "sincePeriodAfterTillPeriod"
                        : null;

        if (!StringUtils.isBlank(periodValidationMessage)) {
            ToastAssistant.showError(messagesBundle.getString(periodValidationMessage));
            return false;
        }

        String periodDurationValidationMessage = PeriodValidator.isExceedsMaxMonths(filters.getSincePeriod(),
                    filters.getTillPeriod(),
                    STANDARD_PERIOD_LIMIT)
                ? format(messagesBundle.getString("periodExceedsMaxMonths"), STANDARD_PERIOD_LIMIT)
                : null;

        if (!StringUtils.isBlank(periodDurationValidationMessage)) {
            ToastAssistant.showError(periodDurationValidationMessage);
            return false;
        }

        return true;
    }

    private void clickHiddenDownloadButton() {
        var script = "document.getElementById('hiddenDownloadButton').click()";
        Ajax.oncomplete(script);
    }

    public void downloadReport() throws IOException {
        excelExporter.downloadReport(report);
    }

    @Component
    @ViewScoped
    @Getter
    @Setter
    @FieldDefaults(level = AccessLevel.PRIVATE)
    public static class Filters implements Serializable {
        final String username;
        final WorkplaceSettingsHolder workplaceSettings;

        final WorkplaceFilter<YearMonth> sincePeriodFilter;
        final WorkplaceFilter<YearMonth> tillPeriodFilter;
        final WorkplaceFilter<Collection<SalesPlaceDto>> salesPlacesFilter;
        final WorkplaceFilter<OilTypeDto> oilTypeFilter;
        final WorkplaceFilter<Collection<CounterpartyDto>> producersFilter;
        final WorkplaceFilter<Collection<TankerDto>> tankersFilter;
        final WorkplaceFilter<String> routeTelegramNumberFilter;

        YearMonth sincePeriod;
        YearMonth tillPeriod;
        Collection<SalesPlaceDto> salesPlaces;
        OilTypeDto oilType;
        Collection<CounterpartyDto> producers;
        Collection<TankerDto> tankers;
        String routeTelegramNumber;

        public Filters(WorkplaceSettingsHolder workplaceSettings,
                       SalesPlacesFilterConverter salesPlacesFilterConverter,
                       OilTypeFilterConverter oilTypeFilterConverter,
                       CounterpartiesFilterConverter counterpartiesFilterConverter,
                       TankersFilterConverter tankersFilterConverter,
                       User currentUser) {
            this.workplaceSettings = workplaceSettings;
            this.username = currentUser.getUsername();

            sincePeriodFilter = WorkplaceFilter.ofYearMonth("sincePeriodFilter");
            tillPeriodFilter = WorkplaceFilter.ofYearMonth("tillPeriodFilter");
            salesPlacesFilter = new WorkplaceFilter<>("salesPlacesFilter", salesPlacesFilterConverter);
            oilTypeFilter = new WorkplaceFilter<>("oilTypeFilter", oilTypeFilterConverter);
            producersFilter = new WorkplaceFilter<>("producersFilter", counterpartiesFilterConverter);
            tankersFilter = new WorkplaceFilter<>("tankersFilter", tankersFilterConverter);
            routeTelegramNumberFilter = WorkplaceFilter.ofString("routeTelegramNumberFilter");

            setFiltersValues();
        }

        private void setFiltersValues() {
            sincePeriod = workplaceSettings.getFilterValue(sincePeriodFilter)
                    .orElseGet(YearMonth::now);
            tillPeriod = workplaceSettings.getFilterValue(tillPeriodFilter)
                    .orElseGet(YearMonth::now);
            salesPlaces = new ArrayList<>(workplaceSettings.getFilterValue(salesPlacesFilter)
                    .orElseGet(ArrayList::new));
            oilType = workplaceSettings.getFilterValue(oilTypeFilter)
                    .orElse(null);
            producers = new ArrayList<>(workplaceSettings.getFilterValue(producersFilter)
                    .orElseGet(ArrayList::new));
            tankers = new ArrayList<>(workplaceSettings.getFilterValue(tankersFilter)
                    .orElseGet(ArrayList::new));
            routeTelegramNumber = workplaceSettings.getFilterValue(routeTelegramNumberFilter)
                    .orElse(null);
        }

        void save() {
            workplaceSettings.setFilterValue(sincePeriodFilter, sincePeriod);
            workplaceSettings.setFilterValue(tillPeriodFilter, tillPeriod);
            workplaceSettings.setFilterValue(salesPlacesFilter, salesPlaces);
            workplaceSettings.setFilterValue(oilTypeFilter, oilType);
            workplaceSettings.setFilterValue(producersFilter, producers);
            workplaceSettings.setFilterValue(tankersFilter, tankers);
            workplaceSettings.setFilterValue(routeTelegramNumberFilter, routeTelegramNumber);

            workplaceSettings.save();
        }

        public FullRegisterShipmentsDataSearchCriteria toSearchCriteria() {
            var salesPlacesIds = extractIds(salesPlaces);
            var oilTypeId = extractField(oilType, OilTypeDto::getId);
            var producerIds = extractIds(producers);
            var tankerIds = extractIds(tankers);
            var routeTelegramNumberSplit = StringUtils.split(
                    strip(routeTelegramNumber), Constants.STRING_FILTER_MULTIPLE_VALUES_SPLITTER_REGEX);

            return FullRegisterShipmentsDataSearchCriteria.builder()
                    .sincePeriod(sincePeriod)
                    .tillPeriod(tillPeriod)
                    .salesPlacesIds(salesPlacesIds)
                    .oilTypeId(oilTypeId)
                    .producerIds(producerIds)
                    .tankerIds(tankerIds)
                    .routeTelegramNumbers(routeTelegramNumberSplit)
                    .username(username)
                    .build();
        }
    }
}
