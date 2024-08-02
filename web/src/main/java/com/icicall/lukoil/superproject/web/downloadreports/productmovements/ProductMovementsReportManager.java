package com.icicall.lukoil.superproject.web.downloadreports.productmovements;

import com.icicall.ideal.portal.spring.core.account.WorkplaceFilter;
import com.icicall.ideal.portal.spring.core.user.User;
import com.icicall.ideal.portal.spring.web.account.workplacesettings.WorkplaceSettingsHolder;
import com.icicall.lukoil.superproject.application.downloadreports.DownloadReportService;
import com.icicall.lukoil.superproject.common.web.downloadreports.productmovements.ProductMovementsPrintedForm;
import com.icicall.lukoil.superproject.common.web.downloadreports.productmovements.ProductMovementsSearchCriteria;
import com.icicall.lukoil.superproject.web.utils.ToastAssistant;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.omnifaces.util.Ajax;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;
import java.io.IOException;
import java.io.Serializable;
import java.time.YearMonth;
import java.util.ResourceBundle;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ProductMovementsReportManager {
    final DownloadReportService downloadReportService;
    final ProductMovementsExcelExporter excelExporter;
    final ResourceBundle messagesBundle;
    @Getter
    final Filters filters;

    ProductMovementsPrintedForm printedForm;

    public void prepareReport() {
        filters.save();

        printedForm = downloadReportService.getProductMovementsReport(filters.toSearchCriteria());

        if (printedForm == null) {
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
        excelExporter.downloadReport(printedForm);
    }

    @Component
    @ViewScoped
    @Getter
    @Setter
    @FieldDefaults(level = AccessLevel.PRIVATE)
    public static class Filters implements Serializable {
        WorkplaceSettingsHolder workplaceSettings;
        WorkplaceFilter<YearMonth> monthFilter;

        final String username;
        YearMonth month;

        public Filters(WorkplaceSettingsHolder workplaceSettings,
                       User currentUser) {
            this.workplaceSettings = workplaceSettings;
            this.username = currentUser.getUsername();

            createFilters();
            setFiltersValues();
        }

        private void createFilters() {
            monthFilter = WorkplaceFilter.ofYearMonth("monthFilter");
        }

        private void setFiltersValues() {
            month = workplaceSettings.getFilterValue(monthFilter)
                    .orElseGet(YearMonth::now);
        }

        void save() {
            workplaceSettings.setFilterValue(monthFilter, month);
            workplaceSettings.save();
        }

        public ProductMovementsSearchCriteria toSearchCriteria() {
            return new ProductMovementsSearchCriteria(month, username);
        }
    }
}
