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
import com.icicall.lukoil.superproject.web.converters.filterconverters.CounterpartyFilterConverter;
import com.icicall.lukoil.superproject.web.converters.filterconverters.OilTypeFilterConverter;
import com.icicall.lukoil.superproject.web.converters.filterconverters.SalesPlaceFilterConverter;
import com.icicall.lukoil.superproject.web.converters.filterconverters.TankerFilterConverter;
import com.icicall.lukoil.superproject.web.utils.Constants;
import com.icicall.lukoil.superproject.web.utils.ToastAssistant;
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
import java.time.temporal.ChronoUnit;
import java.util.ResourceBundle;

import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractField;
import static com.icicall.lukoil.superproject.common.web.utils.StringUtils.strip;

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
        if (filters.getSincePeriod().isAfter(filters.getTillPeriod())) {
            String message = messagesBundle.getString("sincePeriodAfterTillPeriod");
            ToastAssistant.showError(message);
            return false;
        }

        if (ChronoUnit.MONTHS.between(filters.getSincePeriod(), filters.getTillPeriod()) > 11) {
            String message = messagesBundle.getString("periodCannotBeMoreThanYear");
            ToastAssistant.showError(message);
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
        final WorkplaceFilter<SalesPlaceDto> salesPlaceFilter;
        final WorkplaceFilter<OilTypeDto> oilTypeFilter;
        final WorkplaceFilter<CounterpartyDto> producerFilter;
        final WorkplaceFilter<TankerDto> tankerFilter;
        final WorkplaceFilter<String> routeTelegramNumberFilter;

        YearMonth sincePeriod;
        YearMonth tillPeriod;
        SalesPlaceDto salesPlace;
        OilTypeDto oilType;
        CounterpartyDto producer;
        TankerDto tanker;
        String routeTelegramNumber;

        public Filters(WorkplaceSettingsHolder workplaceSettings,
                       SalesPlaceFilterConverter salesPlaceFilterConverter,
                       OilTypeFilterConverter oilTypeFilterConverter,
                       CounterpartyFilterConverter counterpartyFilterConverter,
                       TankerFilterConverter tankerFilterConverter,
                       User currentUser) {
            this.workplaceSettings = workplaceSettings;
            this.username = currentUser.getUsername();

            sincePeriodFilter = WorkplaceFilter.ofYearMonth("sincePeriodFilter");
            tillPeriodFilter = WorkplaceFilter.ofYearMonth("tillPeriodFilter");
            salesPlaceFilter = new WorkplaceFilter<>("salesPlaceFilter", salesPlaceFilterConverter);
            oilTypeFilter = new WorkplaceFilter<>("oilTypeFilter", oilTypeFilterConverter);
            producerFilter = new WorkplaceFilter<>("producerFilter", counterpartyFilterConverter);
            tankerFilter = new WorkplaceFilter<>("tankerFilter", tankerFilterConverter);
            routeTelegramNumberFilter = WorkplaceFilter.ofString("routeTelegramNumberFilter");

            setFiltersValues();
        }

        private void setFiltersValues() {
            sincePeriod = workplaceSettings.getFilterValue(sincePeriodFilter)
                    .orElseGet(YearMonth::now);
            tillPeriod = workplaceSettings.getFilterValue(tillPeriodFilter)
                    .orElseGet(YearMonth::now);
            salesPlace = workplaceSettings.getFilterValue(salesPlaceFilter)
                    .orElse(null);
            oilType = workplaceSettings.getFilterValue(oilTypeFilter)
                    .orElse(null);
            producer = workplaceSettings.getFilterValue(producerFilter)
                    .orElse(null);
            tanker = workplaceSettings.getFilterValue(tankerFilter)
                    .orElse(null);
            routeTelegramNumber = workplaceSettings.getFilterValue(routeTelegramNumberFilter)
                    .orElse(null);
        }

        void save() {
            workplaceSettings.setFilterValue(sincePeriodFilter, sincePeriod);
            workplaceSettings.setFilterValue(tillPeriodFilter, tillPeriod);
            workplaceSettings.setFilterValue(salesPlaceFilter, salesPlace);
            workplaceSettings.setFilterValue(oilTypeFilter, oilType);
            workplaceSettings.setFilterValue(producerFilter, producer);
            workplaceSettings.setFilterValue(tankerFilter, tanker);
            workplaceSettings.setFilterValue(routeTelegramNumberFilter, routeTelegramNumber);

            workplaceSettings.save();
        }

        public FullRegisterShipmentsDataSearchCriteria toSearchCriteria() {
            var salesPlaceId = extractField(salesPlace, SalesPlaceDto::getId);
            var oilTypeId = extractField(oilType, OilTypeDto::getId);
            var producerId = extractField(producer, CounterpartyDto::getId);
            var tankerId = extractField(tanker, TankerDto::getId);
            var routeTelegramNumberSplit = StringUtils.split(
                    strip(routeTelegramNumber), Constants.STRING_FILTER_MULTIPLE_VALUES_SPLITTER_REGEX);

            return FullRegisterShipmentsDataSearchCriteria.builder()
                    .sincePeriod(sincePeriod)
                    .tillPeriod(tillPeriod)
                    .salesPlaceId(salesPlaceId)
                    .oilTypeId(oilTypeId)
                    .producerId(producerId)
                    .tankerId(tankerId)
                    .routeTelegramNumbers(routeTelegramNumberSplit)
                    .username(username)
                    .build();
        }
    }
}
