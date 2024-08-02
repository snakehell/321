package com.icicall.lukoil.superproject.web.downloadreports.refineryshipmentsbalance;

import com.icicall.ideal.portal.spring.core.account.WorkplaceFilter;
import com.icicall.ideal.portal.spring.core.user.User;
import com.icicall.ideal.portal.spring.web.account.workplacesettings.WorkplaceSettingsHolder;
import com.icicall.lukoil.superproject.application.downloadreports.DownloadReportService;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.downloadreports.refineryshipmentsbalance.RefineryShipmentsBalancePrintedForm;
import com.icicall.lukoil.superproject.common.web.downloadreports.refineryshipmentsbalance.RefineryShipmentsBalanceSearchCriteria;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import com.icicall.lukoil.superproject.web.converters.CounterpartyFilterConverter;
import com.icicall.lukoil.superproject.web.converters.RouteNodeFilterConverter;
import com.icicall.lukoil.superproject.web.utils.ToastAssistant;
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
import java.util.ResourceBundle;

import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractField;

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
        if (filters.getSinceDate().isAfter(filters.tillDate)) {
            String message = messagesBundle.getString("invalidSinceDateAfterTill");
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
        excelExporter.downloadReport(printedForm, filters.toSearchCriteria());
    }

    @Component
    @ViewScoped
    @Getter
    @Setter
    @FieldDefaults(level = AccessLevel.PRIVATE)
    public static class Filters implements Serializable {
        WorkplaceSettingsHolder workplaceSettings;
        WorkplaceFilter<LocalDate> sinceDateFilter;
        WorkplaceFilter<LocalDate> tillDateFilter;
        WorkplaceFilter<LocalDate> balanceDateFilter;
        WorkplaceFilter<RouteNodeDto> transshipmentPointFilter;
        WorkplaceFilter<CounterpartyDto> refineryFilter;

        final User currentUser;

        LocalDate sinceDate;
        LocalDate tillDate;
        LocalDate balanceDate;
        RouteNodeDto transshipmentPoint;
        CounterpartyDto refinery;

        public Filters(WorkplaceSettingsHolder workplaceSettings,
                       User currentUser,
                       RouteNodeFilterConverter routeNodeFilterConverter,
                       CounterpartyFilterConverter counterpartyFilterConverter) {
            this.workplaceSettings = workplaceSettings;
            this.currentUser = currentUser;

            createFilters(routeNodeFilterConverter, counterpartyFilterConverter);
            setFiltersValues();
        }

        private void createFilters(RouteNodeFilterConverter routeNodeFilterConverter,
                                   CounterpartyFilterConverter counterpartyFilterConverter) {
            sinceDateFilter = WorkplaceFilter.ofLocalDate("sinceDateFilter");
            tillDateFilter = WorkplaceFilter.ofLocalDate("tillDateFilter");
            balanceDateFilter = WorkplaceFilter.ofLocalDate("balanceDateFilter");
            transshipmentPointFilter = new WorkplaceFilter<>("transshipmentPointFilter", routeNodeFilterConverter);
            refineryFilter = new WorkplaceFilter<>("refineryFilter", counterpartyFilterConverter);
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
            refinery = workplaceSettings.getFilterValue(refineryFilter)
                    .orElse(null);
        }

        void save() {
            workplaceSettings.setFilterValue(sinceDateFilter, sinceDate);
            workplaceSettings.setFilterValue(tillDateFilter, tillDate);
            workplaceSettings.setFilterValue(balanceDateFilter, balanceDate);
            workplaceSettings.setFilterValue(transshipmentPointFilter, transshipmentPoint);
            workplaceSettings.setFilterValue(refineryFilter, refinery);
            workplaceSettings.save();
        }

        public RefineryShipmentsBalanceSearchCriteria toSearchCriteria() {
            return RefineryShipmentsBalanceSearchCriteria.builder()
                    .sinceDate(sinceDate)
                    .tillDate(tillDate)
                    .balanceDate(balanceDate)
                    .transshipmentPointId(transshipmentPoint.getId())
                    .refineryId(extractField(refinery, CounterpartyDto::getId))
                    .username(currentUser.getUsername())
                    .build();
        }
    }
}
