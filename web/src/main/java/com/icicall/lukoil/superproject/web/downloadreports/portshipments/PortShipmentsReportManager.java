package com.icicall.lukoil.superproject.web.downloadreports.portshipments;

import com.icicall.ideal.portal.spring.core.account.WorkplaceFilter;
import com.icicall.ideal.portal.spring.core.user.User;
import com.icicall.ideal.portal.spring.web.account.workplacesettings.WorkplaceSettingsHolder;
import com.icicall.lukoil.superproject.application.downloadreports.DownloadReportService;
import com.icicall.lukoil.superproject.common.web.downloadreports.portshipments.PortShipmentsPrintedForm;
import com.icicall.lukoil.superproject.common.web.downloadreports.portshipments.PortShipmentsSearchCriteria;
import com.icicall.lukoil.superproject.web.utils.ToastAssistant;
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
public class PortShipmentsReportManager {
    final DownloadReportService downloadReportService;
    final PortShipmentsExcelExporter excelExporter;
    final ResourceBundle messagesBundle;
    @Getter
    final Filters filters;

    List<PortShipmentsPrintedForm> printedForm;

    public void prepareReport() {
        filters.save();

        if (!isValid()) {
            return;
        }

        printedForm = downloadReportService.getPortShipmentsReport(filters.toSearchCriteria());

        if (CollectionUtils.isEmpty(printedForm)) {
            String message = messagesBundle.getString("resultsNotFound");
            ToastAssistant.showError(message);
            return;
        }

        clickHiddenDownloadButton();
    }

    private boolean isValid() {
        if (filters.sincePeriod.isAfter(filters.tillPeriod)) {
            String message = messagesBundle.getString("sincePeriodAfterTillPeriod");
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

        String username;
        YearMonth sincePeriod;
        YearMonth tillPeriod;

        @Autowired
        public Filters(WorkplaceSettingsHolder workplaceSettings,
                       User currentUser) {
            this.workplaceSettings = workplaceSettings;
            this.username = currentUser.getUsername();

            createFilters();
            setFiltersValues();
        }

        private void createFilters() {
            sincePeriodFilter = WorkplaceFilter.ofYearMonth("sincePeriodFilter");
            tillPeriodFilter =  WorkplaceFilter.ofYearMonth("tillPeriodFilter");
        }

        private void setFiltersValues() {
            sincePeriod = workplaceSettings.getFilterValue(sincePeriodFilter)
                    .orElseGet(YearMonth::now);
            tillPeriod = workplaceSettings.getFilterValue(tillPeriodFilter)
                    .orElseGet(YearMonth::now);
        }

        void save() {
            workplaceSettings.setFilterValue(sincePeriodFilter, sincePeriod);
            workplaceSettings.setFilterValue(tillPeriodFilter, tillPeriod);
            workplaceSettings.save();
        }

        public PortShipmentsSearchCriteria toSearchCriteria() {
            return PortShipmentsSearchCriteria.builder()
                    .sincePeriod(sincePeriod)
                    .tillPeriod(tillPeriod)
                    .username(username)
                    .build();
        }
    }
}
