package com.icicall.lukoil.superproject.web.downloadreports.planbatches.pipeoilsupplies;

import com.icicall.ideal.portal.spring.core.account.WorkplaceFilter;
import com.icicall.ideal.portal.spring.core.user.User;
import com.icicall.ideal.portal.spring.web.account.workplacesettings.WorkplaceSettingsHolder;
import com.icicall.lukoil.superproject.application.downloadreports.DownloadReportService;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.downloadreports.pipeoilsupplies.PipeOilSuppliesPrintedForm;
import com.icicall.lukoil.superproject.common.web.downloadreports.pipeoilsupplies.PipeOilSuppliesSearchCriteria;
import com.icicall.lukoil.superproject.common.web.enums.Market;
import com.icicall.lukoil.superproject.common.web.salesplaces.SalesPlaceDto;
import com.icicall.lukoil.superproject.common.web.utils.StringUtils;
import com.icicall.lukoil.superproject.web.converters.filterconverters.CounterpartiesFilterConverter;
import com.icicall.lukoil.superproject.web.converters.filterconverters.SalesPlacesFilterConverter;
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
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Collection;
import java.util.ResourceBundle;

import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractIds;
import static com.icicall.lukoil.superproject.common.web.utils.StringUtils.strip;
import static com.icicall.lukoil.superproject.web.utils.Constants.STANDARD_PERIOD_LIMIT;
import static java.text.MessageFormat.format;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PipeOilSuppliesReportManager {
    DownloadReportService downloadReportService;
    PipeOilSuppliesExcelExporter excelExporter;
    ResourceBundle messagesBundle;
    @Getter
    Filters filters;

    @NonFinal
    PipeOilSuppliesPrintedForm printedForm;

    public void prepareReport() {
        filters.save();

        if (!isValid()) {
            return;
        }

        printedForm = downloadReportService.getPipeOilSuppliesReport(filters.toSearchCriteria());

        if (CollectionUtils.isEmpty(printedForm.getPlanBatchItems())) {
            String message = messagesBundle.getString("resultsNotFound");
            ToastAssistant.showError(message);
            return;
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

        String periodDurationValidationMessage = PeriodValidator.isExceedsMaxMonths(filters.getMonthSince(),
                    filters.getMonthTill(),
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
            excelExporter.downloadReport(printedForm);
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
        final WorkplaceFilter<YearMonth> monthSinceFilter;
        final WorkplaceFilter<YearMonth> monthTillFilter;
        final WorkplaceFilter<Collection<CounterpartyDto>> producersFilter;
        final WorkplaceFilter<Market> marketFilter;
        final WorkplaceFilter<Collection<SalesPlaceDto>> salesPlacesFilter;
        final WorkplaceFilter<String> enlargedDirectionNameTemplateFilter;

        final String username;
        YearMonth monthSince;
        YearMonth monthTill;
        Collection<CounterpartyDto> producers;
        Market market;
        Collection<SalesPlaceDto> salesPlaces;
        String enlargedDirectionNameTemplate;

        public Filters(WorkplaceSettingsHolder workplaceSettings,
                       User currentUser,
                       CounterpartiesFilterConverter counterpartiesFilterConverter,
                       SalesPlacesFilterConverter salesPlacesFilterConverter) {
            this.workplaceSettings = workplaceSettings;
            this.username = currentUser.getUsername();

            monthSinceFilter = WorkplaceFilter.ofYearMonth("monthSinceFilter");
            monthTillFilter = WorkplaceFilter.ofYearMonth("monthTillFilter");
            producersFilter = new WorkplaceFilter<>("producersFilter", counterpartiesFilterConverter);
            marketFilter = WorkplaceFilter.ofEnum("marketFilter", Market.class);
            salesPlacesFilter = new WorkplaceFilter<>("salesPlacesFilter", salesPlacesFilterConverter);
            enlargedDirectionNameTemplateFilter = WorkplaceFilter.ofString("enlargedDirectionNameTemplateFilter");

            setFiltersValues();
        }

        private void setFiltersValues() {
            monthSince = workplaceSettings.getFilterValue(monthSinceFilter)
                    .orElseGet(YearMonth::now);
            monthTill = workplaceSettings.getFilterValue(monthTillFilter)
                    .orElseGet(YearMonth::now);
            producers = new ArrayList<>(workplaceSettings.getFilterValue(producersFilter)
                    .orElseGet(ArrayList::new));
            market = workplaceSettings.getFilterValue(marketFilter)
                    .orElse(null);
            salesPlaces = new ArrayList<>(workplaceSettings.getFilterValue(salesPlacesFilter)
                    .orElseGet(ArrayList::new));
            enlargedDirectionNameTemplate = workplaceSettings.getFilterValue(enlargedDirectionNameTemplateFilter)
                    .orElse(null);
        }

        void save() {
            workplaceSettings.setFilterValue(monthSinceFilter, monthSince);
            workplaceSettings.setFilterValue(monthTillFilter, monthTill);
            workplaceSettings.setFilterValue(producersFilter, producers);
            workplaceSettings.setFilterValue(marketFilter, market);
            workplaceSettings.setFilterValue(salesPlacesFilter, salesPlaces);
            workplaceSettings.setFilterValue(enlargedDirectionNameTemplateFilter, enlargedDirectionNameTemplate);
            workplaceSettings.save();
        }

        public PipeOilSuppliesSearchCriteria toSearchCriteria() {
            return PipeOilSuppliesSearchCriteria.builder()
                    .monthSince(monthSince)
                    .monthTill(monthTill)
                    .producerIds(extractIds(producers))
                    .market(market)
                    .salesPlacesIds(extractIds(salesPlaces))
                    .enlargedDirectionNameTemplate(strip(enlargedDirectionNameTemplate))
                    .username(username)
                    .build();
        }
    }
}
