package com.icicall.lukoil.superproject.web.downloadreports.tankershipments;

import com.icicall.ideal.portal.spring.core.account.WorkplaceFilter;
import com.icicall.ideal.portal.spring.core.user.User;
import com.icicall.ideal.portal.spring.web.account.workplacesettings.WorkplaceSettingsHolder;
import com.icicall.lukoil.superproject.application.downloadreports.DownloadReportService;
import com.icicall.lukoil.superproject.common.KsssCodeConstants;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.downloadreports.tankershipments.TankerShipmentsPrintedForm;
import com.icicall.lukoil.superproject.common.web.downloadreports.tankershipments.TankerShipmentsSearchCriteria;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import com.icicall.lukoil.superproject.common.web.shipmentconditions.ShipmentConditionDto;
import com.icicall.lukoil.superproject.web.converters.CounterpartyFilterConverter;
import com.icicall.lukoil.superproject.web.converters.RouteNodeFilterConverter;
import com.icicall.lukoil.superproject.web.shipmentconditions.ShipmentConditions;
import com.icicall.lukoil.superproject.web.utils.ToastAssistant;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.omnifaces.util.Ajax;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;
import java.io.IOException;
import java.io.Serializable;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.ResourceBundle;

import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractField;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TankerShipmentsReportManager {
    DownloadReportService downloadReportService;
    TankerShipmentsExcelExporter excelExporter;
    ShipmentConditions shipmentConditions;
    ResourceBundle messagesBundle;
    @Getter
    Filters filters;

    @NonFinal
    TankerShipmentsPrintedForm printedForm;

    public ShipmentConditionDto getSeaShipmentCondition() {
        return shipmentConditions.getByCode(KsssCodeConstants.ShipmentCondition.SEA);
    }

    public void prepareReport() {
        filters.save();

        if (!isValid()) {
            return;
        }

        printedForm = downloadReportService.getTankerShipmentsReport(filters.toSearchCriteria());

        if (printedForm == null) {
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

        if (ChronoUnit.MONTHS.between(filters.sincePeriod, filters.tillPeriod) > 11) {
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
        excelExporter.downloadReport(printedForm, filters.sincePeriod, filters.tillPeriod);
    }

    @Component
    @ViewScoped
    @Getter
    @Setter
    @FieldDefaults(level = AccessLevel.PRIVATE)
    public static class Filters implements Serializable {
        WorkplaceSettingsHolder workplaceSettings;
        WorkplaceFilter<YearMonth> sincePeriodFilter;
        WorkplaceFilter<YearMonth> tillPeriodFilter;
        WorkplaceFilter<RouteNodeDto> terminalFilter;
        WorkplaceFilter<CounterpartyDto> refineryFilter;

        final String username;
        YearMonth sincePeriod;
        YearMonth tillPeriod;
        RouteNodeDto terminal;
        CounterpartyDto refinery;

        public Filters(WorkplaceSettingsHolder workplaceSettings,
                       User currentUser,
                       RouteNodeFilterConverter routeNodeFilterConverter,
                       CounterpartyFilterConverter counterpartyFilterConverter) {
            this.workplaceSettings = workplaceSettings;
            this.username = currentUser.getUsername();

            createFilters(routeNodeFilterConverter, counterpartyFilterConverter);
            setFiltersValues();
        }

        private void createFilters(RouteNodeFilterConverter routeNodeFilterConverter,
                                   CounterpartyFilterConverter counterpartyFilterConverter) {
            sincePeriodFilter = WorkplaceFilter.ofYearMonth("sincePeriodFilter");
            tillPeriodFilter =  WorkplaceFilter.ofYearMonth("tillPeriodFilter");
            terminalFilter = new WorkplaceFilter<>("terminalFilter", routeNodeFilterConverter);
            refineryFilter = new WorkplaceFilter<>("refineryFilter", counterpartyFilterConverter);
        }

        private void setFiltersValues() {
            sincePeriod = workplaceSettings.getFilterValue(sincePeriodFilter)
                    .orElseGet(YearMonth::now);
            tillPeriod = workplaceSettings.getFilterValue(tillPeriodFilter)
                    .orElseGet(YearMonth::now);
            terminal = workplaceSettings.getFilterValue(terminalFilter)
                    .orElse(null);
            refinery = workplaceSettings.getFilterValue(refineryFilter)
                    .orElse(null);
        }

        void save() {
            workplaceSettings.setFilterValue(sincePeriodFilter, sincePeriod);
            workplaceSettings.setFilterValue(tillPeriodFilter, tillPeriod);
            workplaceSettings.setFilterValue(terminalFilter, terminal);
            workplaceSettings.setFilterValue(refineryFilter, refinery);
            workplaceSettings.save();
        }

        public TankerShipmentsSearchCriteria toSearchCriteria() {
            return TankerShipmentsSearchCriteria.builder()
                    .sincePeriod(sincePeriod)
                    .tillPeriod(tillPeriod)
                    .terminalId(extractField(terminal, RouteNodeDto::getId))
                    .refineryId(extractField(refinery, CounterpartyDto::getId))
                    .username(username)
                    .build();
        }
    }
}
