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
import com.icicall.lukoil.superproject.common.web.utils.StringUtils;
import com.icicall.lukoil.superproject.web.converters.filterconverters.CounterpartiesFilterConverter;
import com.icicall.lukoil.superproject.web.converters.filterconverters.RouteNodeFilterConverter;
import com.icicall.lukoil.superproject.web.shipmentconditions.ShipmentConditions;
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

import javax.faces.view.ViewScoped;
import java.io.IOException;
import java.io.Serializable;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Collection;
import java.util.ResourceBundle;

import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractField;
import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractIds;
import static com.icicall.lukoil.superproject.web.utils.Constants.STANDARD_PERIOD_LIMIT;
import static java.text.MessageFormat.format;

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
        String periodValidationMessage =
                PeriodValidator.isSinceAfterTill(filters.getSincePeriod(), filters.getTillPeriod())
                        ? "sincePeriodAfterTillPeriod"
                        : null;

        if (!StringUtils.isBlank(periodValidationMessage)) {
            ToastAssistant.showError(messagesBundle.getString(periodValidationMessage));
            return false;
        }

        String periodDurationValidationMessage =
                PeriodValidator.isExceedsMaxMonths(filters.getSincePeriod(),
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
        final WorkplaceFilter<RouteNodeDto> terminalFilter;
        final WorkplaceFilter<Collection<CounterpartyDto>> refineriesFilter;

        final String username;
        YearMonth sincePeriod;
        YearMonth tillPeriod;
        RouteNodeDto terminal;
        Collection<CounterpartyDto> refineries;

        public Filters(WorkplaceSettingsHolder workplaceSettings,
                       User currentUser,
                       RouteNodeFilterConverter routeNodeFilterConverter,
                       CounterpartiesFilterConverter counterpartiesFilterConverter) {
            this.workplaceSettings = workplaceSettings;
            this.username = currentUser.getUsername();

            sincePeriodFilter = WorkplaceFilter.ofYearMonth("sincePeriodFilter");
            tillPeriodFilter =  WorkplaceFilter.ofYearMonth("tillPeriodFilter");
            terminalFilter = new WorkplaceFilter<>("terminalFilter", routeNodeFilterConverter);
            refineriesFilter = new WorkplaceFilter<>("refineriesFilter", counterpartiesFilterConverter);

            setFiltersValues();
        }

        private void setFiltersValues() {
            sincePeriod = workplaceSettings.getFilterValue(sincePeriodFilter)
                    .orElseGet(YearMonth::now);
            tillPeriod = workplaceSettings.getFilterValue(tillPeriodFilter)
                    .orElseGet(YearMonth::now);
            terminal = workplaceSettings.getFilterValue(terminalFilter)
                    .orElse(null);
            refineries = new ArrayList<>(workplaceSettings.getFilterValue(refineriesFilter)
                    .orElseGet(ArrayList::new));
        }

        void save() {
            workplaceSettings.setFilterValue(sincePeriodFilter, sincePeriod);
            workplaceSettings.setFilterValue(tillPeriodFilter, tillPeriod);
            workplaceSettings.setFilterValue(terminalFilter, terminal);
            workplaceSettings.setFilterValue(refineriesFilter, refineries);
            workplaceSettings.save();
        }

        public TankerShipmentsSearchCriteria toSearchCriteria() {
            return TankerShipmentsSearchCriteria.builder()
                    .sincePeriod(sincePeriod)
                    .tillPeriod(tillPeriod)
                    .terminalId(extractField(terminal, RouteNodeDto::getId))
                    .refineryIds(extractIds(refineries))
                    .username(username)
                    .build();
        }
    }
}
