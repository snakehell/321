package com.icicall.lukoil.superproject.web.downloadreports.briefregistershipmentdata;

import com.icicall.ideal.portal.spring.core.account.WorkplaceFilter;
import com.icicall.ideal.portal.spring.core.user.User;
import com.icicall.ideal.portal.spring.web.account.workplacesettings.WorkplaceSettingsHolder;
import com.icicall.lukoil.superproject.application.downloadreports.DownloadReportService;
import com.icicall.lukoil.superproject.common.web.downloadreports.briefregistershipmentdata.BriefRegisterShipmentDataPrintedForm;
import com.icicall.lukoil.superproject.common.web.downloadreports.briefregistershipmentdata.BriefRegisterShipmentDataSearchCriteria;
import com.icicall.lukoil.superproject.common.web.utils.StringUtils;
import com.icicall.lukoil.superproject.web.utils.ToastAssistant;
import com.icicall.lukoil.superproject.web.validators.PeriodValidator;
import lombok.AccessLevel;
import lombok.Getter;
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
import java.util.ResourceBundle;

import static com.icicall.lukoil.superproject.web.utils.Constants.STANDARD_PERIOD_LIMIT;
import static java.text.MessageFormat.format;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class BriefRegisterShipmentDataReportManager {
    final DownloadReportService downloadReportService;
    final BriefRegisterShipmentDataExcelExporter excelExporter;
    final ResourceBundle messagesBundle;
    @Getter
    final Filters filters;

    BriefRegisterShipmentDataPrintedForm printedForm;

    public void prepareReport() {
        filters.save();

        if (!isValid()) {
            return;
        }

        printedForm = downloadReportService.getBriefRegisterShipmentDataReport(filters.toSearchCriteria());

        if (CollectionUtils.isEmpty(printedForm.getBriefRegisterPipeShipmentDataPrintedForms())
                && CollectionUtils.isEmpty(printedForm.getBriefRegisterWaterShipmentDataPrintedForms())) {
            String message = messagesBundle.getString("resultsNotFound");
            ToastAssistant.showError(message);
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
        if (printedForm != null) {
            excelExporter.downloadReport(printedForm, filters.getSincePeriod(), filters.getTillPeriod());
        }
        printedForm = null;
    }

    @Component
    @ViewScoped
    @Getter
    @Setter
    @FieldDefaults(level = AccessLevel.PRIVATE)
    public static class Filters implements Serializable {
        final WorkplaceSettingsHolder workplaceSettings;
        final WorkplaceFilter<YearMonth> sincePeriodFilter;
        final WorkplaceFilter<YearMonth> tillPeriodFilter;

        final String username;
        YearMonth sincePeriod;
        YearMonth tillPeriod;

        @Autowired
        public Filters(WorkplaceSettingsHolder workplaceSettings, User currentUser) {
            this.workplaceSettings = workplaceSettings;
            this.username = currentUser.getUsername();

            sincePeriodFilter = WorkplaceFilter.ofYearMonth("sincePeriodFilter");
            tillPeriodFilter =  WorkplaceFilter.ofYearMonth("tillPeriodFilter");

            setFiltersValues();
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

        public BriefRegisterShipmentDataSearchCriteria toSearchCriteria() {
            return new BriefRegisterShipmentDataSearchCriteria(sincePeriod, tillPeriod, username);
        }
    }
}
