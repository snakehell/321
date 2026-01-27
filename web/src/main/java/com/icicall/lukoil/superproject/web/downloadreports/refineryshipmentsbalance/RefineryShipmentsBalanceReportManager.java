package com.icicall.lukoil.superproject.web.downloadreports.refineryshipmentsbalance;

import com.icicall.ideal.portal.spring.core.account.WorkplaceFilter;
import com.icicall.ideal.portal.spring.core.user.User;
import com.icicall.ideal.portal.spring.web.account.workplacesettings.WorkplaceSettingsHolder;
import com.icicall.lukoil.superproject.application.downloadreports.DownloadReportService;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.downloadreports.refineryshipmentsbalance.RefineryShipmentsBalancePrintedForm;
import com.icicall.lukoil.superproject.common.web.downloadreports.refineryshipmentsbalance.RefineryShipmentsBalanceSearchCriteria;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import com.icicall.lukoil.superproject.common.web.utils.StringUtils;
import com.icicall.lukoil.superproject.web.converters.filterconverters.CounterpartiesFilterConverter;
import com.icicall.lukoil.superproject.web.converters.filterconverters.RouteNodeFilterConverter;
import com.icicall.lukoil.superproject.web.utils.ToastAssistant;
import com.icicall.lukoil.superproject.web.validators.PeriodValidator;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.omnifaces.util.Ajax;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import javax.faces.view.ViewScoped;
import java.io.IOException;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.ResourceBundle;

import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractIds;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class RefineryShipmentsBalanceReportManager {
    DownloadReportService downloadReportService;
    RefineryShipmentsBalanceExcelExporter excelExporter;
    ResourceBundle messagesBundle;
    ResourceBundle downloadReportBundle;
    @Getter
    Filters filters;

    @NonFinal
    RefineryShipmentsBalancePrintedForm printedForm;

    public void prepareReport() {
        filters.save();

        if (!isValid()) {
            return;
        }

        printedForm = downloadReportService
                .getRefineryShipmentsBalanceReport(filters.toSearchCriteria(), downloadReportBundle);

        if (CollectionUtils.isEmpty(printedForm.getProducers())) {
            String message = messagesBundle.getString("resultsNotFound");
            ToastAssistant.showError(message);
            return;
        }

        clickHiddenDownloadButton();
    }

    private boolean isValid() {
        String periodValidationMessage = PeriodValidator.isSinceAfterTill(filters.getSinceDate(), filters.getTillDate())
                ? "invalidSinceDateAfterTill"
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
        final WorkplaceFilter<LocalDate> sinceDateFilter;
        final WorkplaceFilter<LocalDate> tillDateFilter;
        final WorkplaceFilter<LocalDate> balanceDateFilter;
        final WorkplaceFilter<RouteNodeDto> transshipmentPointFilter;
        final WorkplaceFilter<Collection<CounterpartyDto>> refineriesFilter;

        final User currentUser;

        LocalDate sinceDate;
        LocalDate tillDate;
        LocalDate balanceDate;
        RouteNodeDto transshipmentPoint;
        Collection<CounterpartyDto> refineries;

        public Filters(WorkplaceSettingsHolder workplaceSettings,
                       User currentUser,
                       RouteNodeFilterConverter routeNodeFilterConverter,
                       CounterpartiesFilterConverter counterpartiesFilterConverter) {
            this.workplaceSettings = workplaceSettings;
            this.currentUser = currentUser;

            sinceDateFilter = WorkplaceFilter.ofLocalDate("sinceDateFilter");
            tillDateFilter = WorkplaceFilter.ofLocalDate("tillDateFilter");
            balanceDateFilter = WorkplaceFilter.ofLocalDate("balanceDateFilter");
            transshipmentPointFilter = new WorkplaceFilter<>("transshipmentPointFilter", routeNodeFilterConverter);
            refineriesFilter = new WorkplaceFilter<>("refineriesFilter", counterpartiesFilterConverter);

            setFiltersValues();
        }

        private void setFiltersValues() {
            sinceDate = workplaceSettings.getFilterValue(sinceDateFilter)
                    .orElseGet(LocalDate::now);
            tillDate = workplaceSettings.getFilterValue(tillDateFilter)
                    .orElseGet(LocalDate::now);
            balanceDate = workplaceSettings.getFilterValue(balanceDateFilter)
                    .orElseGet(LocalDate::now);
            transshipmentPoint = workplaceSettings.getFilterValue(transshipmentPointFilter)
                    .orElse(null);
            refineries = new ArrayList<>(workplaceSettings.getFilterValue(refineriesFilter)
                    .orElseGet(ArrayList::new));
        }

        void save() {
            workplaceSettings.setFilterValue(sinceDateFilter, sinceDate);
            workplaceSettings.setFilterValue(tillDateFilter, tillDate);
            workplaceSettings.setFilterValue(balanceDateFilter, balanceDate);
            workplaceSettings.setFilterValue(transshipmentPointFilter, transshipmentPoint);
            workplaceSettings.setFilterValue(refineriesFilter, refineries);
            workplaceSettings.save();
        }

        public RefineryShipmentsBalanceSearchCriteria toSearchCriteria() {
            return RefineryShipmentsBalanceSearchCriteria.builder()
                    .sinceDate(sinceDate)
                    .tillDate(tillDate)
                    .balanceDate(balanceDate)
                    .transshipmentPointId(transshipmentPoint.getId())
                    .refineryIds(extractIds(refineries))
                    .username(currentUser.getUsername())
                    .build();
        }
    }
}
