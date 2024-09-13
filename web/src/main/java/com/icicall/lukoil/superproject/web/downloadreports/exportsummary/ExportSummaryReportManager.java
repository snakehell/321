package com.icicall.lukoil.superproject.web.downloadreports.exportsummary;

import com.icicall.ideal.portal.spring.core.account.WorkplaceFilter;
import com.icicall.ideal.portal.spring.core.user.User;
import com.icicall.ideal.portal.spring.web.account.workplacesettings.WorkplaceSettingsHolder;
import com.icicall.lukoil.superproject.application.downloadreports.DownloadReportService;
import com.icicall.lukoil.superproject.application.responsiblepersons.ResponsiblePersonsService;
import com.icicall.lukoil.superproject.common.responsiblepersons.PrintedFormAuthority;
import com.icicall.lukoil.superproject.common.web.downloadreports.exportsummary.ExportSummaryPrintedForm;
import com.icicall.lukoil.superproject.common.web.downloadreports.exportsummary.ExportSummarySearchCriteria;
import com.icicall.lukoil.superproject.common.web.responsiblepersons.ResponsiblePersonDto;
import com.icicall.lukoil.superproject.common.web.responsiblepersons.ResponsiblePersonsSearchCriteria;
import com.icicall.lukoil.superproject.web.converters.filterconverters.ResponsiblePersonFilterConverter;
import com.icicall.lukoil.superproject.web.utils.ToastAssistant;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import org.apache.commons.collections.CollectionUtils;
import org.omnifaces.util.Ajax;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.faces.view.ViewScoped;
import java.io.IOException;
import java.io.Serializable;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ExportSummaryReportManager {
    DownloadReportService downloadReportService;
    ResponsiblePersonsService responsiblePersonsService;
    ExportSummaryExcelExporter excelExporter;
    ResourceBundle messagesBundle;
    @Getter
    Filters filters;

    @Getter
    List<ResponsiblePersonDto> responsibles = new ArrayList<>();
    @Getter
    List<ResponsiblePersonDto> executives = new ArrayList<>();

    @NonFinal
    ExportSummaryPrintedForm printedForm;

    @PostConstruct
    private void prepare() {
        responsibles.addAll(responsiblePersonsService.getAll(ResponsiblePersonsSearchCriteria.builder()
                .printedFormAuthority(PrintedFormAuthority.EXPORT_SUMMARY_RESPONSIBLE)
                .build()));
        if (!responsibles.contains(filters.getResponsible())) {
            filters.setResponsible(null);
        }

        executives.addAll(responsiblePersonsService.getAll(ResponsiblePersonsSearchCriteria.builder()
                .printedFormAuthority(PrintedFormAuthority.EXPORT_SUMMARY_EXECUTIVE)
                .build()));

        if (!executives.contains(filters.getExecutive())) {
            filters.setExecutive(null);
        }
    }

    public void prepareReport() {
        filters.save();
        val deals = downloadReportService.getExportSummaryReport(filters.toSearchCriteria());

        if (CollectionUtils.isEmpty(deals)) {
            String message = messagesBundle.getString("resultsNotFound");
            ToastAssistant.showError(message);
            return;
        }

        printedForm = ExportSummaryPrintedForm.builder()
                .dataPeriod(filters.getMonth())
                .responsible(filters.getResponsible())
                .executive(filters.getExecutive())
                .deals(deals)
                .build();

        clickHiddenDownloadButton();
    }

    private void clickHiddenDownloadButton() {
        var script = "document.getElementById('hiddenDownloadButton').click()";
        Ajax.oncomplete(script);
    }

    public void downloadReport() throws IOException {
        if (printedForm != null) {
            excelExporter.downloadReport(printedForm, filters.toSearchCriteria());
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
        final WorkplaceFilter<YearMonth> monthFilter;
        final WorkplaceFilter<ResponsiblePersonDto> responsibleFilter;
        final WorkplaceFilter<ResponsiblePersonDto> executiveFilter;

        final String userId;
        final String userName;
        YearMonth month;
        ResponsiblePersonDto responsible;
        ResponsiblePersonDto executive;

        public Filters(WorkplaceSettingsHolder workplaceSettings,
                       User currentUser,
                       ResponsiblePersonFilterConverter responsiblePersonFilterConverter) {
            this.workplaceSettings = workplaceSettings;
            this.userId = currentUser.getId();
            this.userName = currentUser.getUsername();

            monthFilter = WorkplaceFilter.ofYearMonth("monthFilter");
            responsibleFilter = new WorkplaceFilter<>("responsibleFilter", responsiblePersonFilterConverter);
            executiveFilter = new WorkplaceFilter<>("executiveFilter", responsiblePersonFilterConverter);

            setFiltersValues();
        }

        private void setFiltersValues() {
            month = workplaceSettings.getFilterValue(monthFilter).orElseGet(YearMonth::now);
            responsible = workplaceSettings.getFilterValue(responsibleFilter).orElse(null);
            executive = workplaceSettings.getFilterValue(executiveFilter).orElse(null);
        }

        void save() {
            workplaceSettings.setFilterValue(monthFilter, month);
            workplaceSettings.setFilterValue(responsibleFilter, responsible);
            workplaceSettings.setFilterValue(executiveFilter, executive);
            workplaceSettings.save();
        }

        public ExportSummarySearchCriteria toSearchCriteria() {
            return new ExportSummarySearchCriteria(month, userName);
        }
    }
}
