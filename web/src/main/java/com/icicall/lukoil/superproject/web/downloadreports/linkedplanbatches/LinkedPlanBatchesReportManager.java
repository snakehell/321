package com.icicall.lukoil.superproject.web.downloadreports.linkedplanbatches;

import com.icicall.ideal.portal.spring.core.account.WorkplaceFilter;
import com.icicall.ideal.portal.spring.core.user.User;
import com.icicall.ideal.portal.spring.web.account.workplacesettings.WorkplaceSettingsHolder;
import com.icicall.lukoil.superproject.application.downloadreports.DownloadReportService;
import com.icicall.lukoil.superproject.common.web.downloadreports.linkedplanbatches.LinkedPlanBatchesPrintedForm;
import com.icicall.lukoil.superproject.common.web.downloadreports.linkedplanbatches.LinkedPlanBatchesSearchCriteria;
import com.icicall.lukoil.superproject.common.web.utils.StringUtils;
import com.icicall.lukoil.superproject.web.utils.ToastAssistant;
import com.icicall.lukoil.superproject.web.validators.PeriodValidator;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import org.omnifaces.util.Ajax;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import javax.faces.view.ViewScoped;
import java.io.IOException;
import java.io.Serializable;
import java.text.MessageFormat;
import java.time.YearMonth;
import java.util.HashSet;
import java.util.ResourceBundle;
import java.util.Set;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class LinkedPlanBatchesReportManager {
    DownloadReportService downloadReportService;
    LinkedPlanBatchesExcelExporter excelExporter;
    ResourceBundle messagesBundle;
    @Getter
    Filters filters;

    @NonFinal
    LinkedPlanBatchesPrintedForm printedForm;

    public void prepareReport() {
        filters.save();

        if (!isValid()) {
            return;
        }

        printedForm = downloadReportService.getLinkedPlanBatchesReport(filters.toSearchCriteria());

        if (CollectionUtils.isEmpty(printedForm.getPlanBatches())) {
            String message = messagesBundle.getString("resultsNotFound");
            ToastAssistant.showError(message);
            return;
        }

        if (printedForm.unknownServicesFound()) {
            val message = MessageFormat.format(
                    messagesBundle.getString("servicePaymentsKsssMappingNotFound"), formErrorDetails());
            ToastAssistant.showInfo(message);
        }

        clickHiddenDownloadButton();
    }

    private boolean isValid() {
        String periodValidationMessage =
                PeriodValidator.isSinceAfterTill(filters.getMonthSince(), filters.getMonthTill())
                        ? "sincePeriodAfterTillPeriod"
                        : null;

        if (!StringUtils.isBlank(periodValidationMessage)) {
            ToastAssistant.showError(messagesBundle.getString(periodValidationMessage));
            return false;
        }

        return true;
    }

    private void clickHiddenDownloadButton() {
        var script = "document.getElementById('hiddenDownloadButton').click()";
        Ajax.oncomplete(script);
    }

    public void downloadReport() throws IOException {
        if (printedForm != null) {
            excelExporter.downloadReport(printedForm);
        }
        printedForm = null;
    }

    private String formErrorDetails() {
        Set<String> set = new HashSet<>();

        printedForm.getPlanBatches()
                .stream()
                .filter(p -> !CollectionUtils.isEmpty(p.getUnknownServices()))
                .forEach(p -> set.addAll(p.getUnknownServices()));

        return String.join(", ", set);
    }

    @Component
    @ViewScoped
    @Getter
    @Setter
    @FieldDefaults(level = AccessLevel.PRIVATE)
    public static class Filters implements Serializable {
        final WorkplaceSettingsHolder workplaceSettings;
        final WorkplaceFilter<YearMonth> monthSinceFilter;
        final WorkplaceFilter<YearMonth> monthTillFilter;

        final String username;
        YearMonth monthSince;
        YearMonth monthTill;

        public Filters(WorkplaceSettingsHolder workplaceSettings,
                       User currentUser) {
            this.workplaceSettings = workplaceSettings;
            this.username = currentUser.getUsername();

            monthSinceFilter = WorkplaceFilter.ofYearMonth("monthSinceFilter");
            monthTillFilter = WorkplaceFilter.ofYearMonth("monthTillFilter");

            setFiltersValues();
        }

        private void setFiltersValues() {
            monthSince = workplaceSettings.getFilterValue(monthSinceFilter)
                    .orElseGet(YearMonth::now);
            monthTill = workplaceSettings.getFilterValue(monthTillFilter)
                    .orElseGet(YearMonth::now);
        }

        void save() {
            workplaceSettings.setFilterValue(monthSinceFilter, monthSince);
            workplaceSettings.setFilterValue(monthTillFilter, monthTill);
            workplaceSettings.save();
        }

        public LinkedPlanBatchesSearchCriteria toSearchCriteria() {
            return new LinkedPlanBatchesSearchCriteria(monthSince, monthTill, username);
        }
    }
}
