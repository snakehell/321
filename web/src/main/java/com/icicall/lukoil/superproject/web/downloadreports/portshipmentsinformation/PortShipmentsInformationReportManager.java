package com.icicall.lukoil.superproject.web.downloadreports.portshipmentsinformation;

import com.icicall.ideal.idealfaces.util.Toasts;
import com.icicall.ideal.portal.spring.core.account.WorkplaceFilter;
import com.icicall.ideal.portal.spring.web.account.workplacesettings.WorkplaceSettingsHolder;
import com.icicall.lukoil.superproject.application.downloadreports.DownloadReportService;
import com.icicall.lukoil.superproject.common.web.downloadreports.portshipmentsinformation.PortShipmentsInformationPrintedForm;
import com.icicall.lukoil.superproject.common.web.downloadreports.portshipmentsinformation.PortShipmentsInformationSearchCriteria;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.omnifaces.util.Ajax;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import javax.faces.view.ViewScoped;
import java.io.IOException;
import java.io.Serializable;
import java.time.YearMonth;
import java.util.List;
import java.util.ResourceBundle;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class PortShipmentsInformationReportManager {
    final DownloadReportService downloadReportService;
    final PortShipmentsInformationExcelExporter excelExporter;
    final ResourceBundle messagesBundle;
    @Getter
    final Filters filters;

    List<PortShipmentsInformationPrintedForm> printedForm;

    public void prepareReport() {
        filters.save();

        if (!isValid()) {
            return;
        }

        printedForm = downloadReportService.getPortShipmentsInformationReport(filters.toSearchCriteria());

        if (CollectionUtils.isEmpty(printedForm)) {
            String message = messagesBundle.getString("resultsNotFound");
            Toasts.showError(message);
            return;
        }

        clickHiddenDownloadButton();
    }

    private boolean isValid() {
        if (filters.sincePeriod.isAfter(filters.tillPeriod)) {
            String message = messagesBundle.getString("sincePeriodAfterTillPeriod");
            Toasts.showError(message);
            return false;
        }
        return true;
    }

    private void clickHiddenDownloadButton() {
        var script = "document.getElementById('hiddenDownloadButton').click()";
        Ajax.oncomplete(script);
    }

    public void downloadReport() throws IOException {
        excelExporter.downloadReport(printedForm, filters.sincePeriod, filters.tillPeriod);
    }

    @Component
    @ViewScoped
    @Getter
    @Setter
    @NoArgsConstructor
    @FieldDefaults(level = AccessLevel.PRIVATE)
    public static class Filters implements Serializable {
        WorkplaceSettingsHolder workplaceSettings;
        WorkplaceFilter<YearMonth> sincePeriodFilter;
        WorkplaceFilter<YearMonth> tillPeriodFilter;

        YearMonth sincePeriod;
        YearMonth tillPeriod;

        @Autowired
        public Filters(WorkplaceSettingsHolder workplaceSettings) {
            this.workplaceSettings = workplaceSettings;

            createFilters();
            setFiltersValues();
        }

        private void createFilters() {
            sincePeriodFilter = WorkplaceFilter.ofYearMonth("sincePeriodFilter");
            tillPeriodFilter =  WorkplaceFilter.ofYearMonth("tillPeriodFilter");
        }

        private void setFiltersValues() {
            sincePeriod = workplaceSettings.getFilterValue(sincePeriodFilter)
                    .orElse(YearMonth.now());
            tillPeriod = workplaceSettings.getFilterValue(tillPeriodFilter)
                    .orElse(YearMonth.now());
        }

        void save() {
            workplaceSettings.setFilterValue(sincePeriodFilter, sincePeriod);
            workplaceSettings.setFilterValue(tillPeriodFilter, tillPeriod);
            workplaceSettings.save();
        }

        public PortShipmentsInformationSearchCriteria toSearchCriteria() {
            return PortShipmentsInformationSearchCriteria.builder()
                    .sincePeriod(sincePeriod)
                    .tillPeriod(tillPeriod)
                    .build();
        }
    }
}
