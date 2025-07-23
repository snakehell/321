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
import com.icicall.lukoil.superproject.web.converters.filterconverters.CounterpartiesFilterConverter;
import com.icicall.lukoil.superproject.web.converters.filterconverters.SalesPlaceFilterConverter;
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
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collection;
import java.util.ResourceBundle;
import java.util.UUID;

import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractIds;
import static com.icicall.lukoil.superproject.common.web.utils.StringUtils.strip;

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
        if (filters.getMonthSince().isAfter(filters.getMonthTill())) {
            String message = messagesBundle.getString("sincePeriodAfterTillPeriod");
            ToastAssistant.showError(message);
            return false;
        }

        if (ChronoUnit.MONTHS.between(filters.getMonthSince(), filters.getMonthTill()) > 11) {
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
        final WorkplaceFilter<SalesPlaceDto> salesPlaceFilter;
        final WorkplaceFilter<String> enlargedDirectionNameTemplateFilter;

        final String username;
        YearMonth monthSince;
        YearMonth monthTill;
        Collection<CounterpartyDto> producers;
        Market market;
        SalesPlaceDto salesPlace;
        String enlargedDirectionNameTemplate;

        public Filters(WorkplaceSettingsHolder workplaceSettings,
                       User currentUser,
                       CounterpartiesFilterConverter counterpartiesFilterConverter,
                       SalesPlaceFilterConverter salesPlaceFilterConverter) {
            this.workplaceSettings = workplaceSettings;
            this.username = currentUser.getUsername();

            monthSinceFilter = WorkplaceFilter.ofYearMonth("monthSinceFilter");
            monthTillFilter = WorkplaceFilter.ofYearMonth("monthTillFilter");
            producersFilter = new WorkplaceFilter<>("producersFilter", counterpartiesFilterConverter);
            marketFilter = WorkplaceFilter.ofEnum("marketFilter", Market.class);
            salesPlaceFilter = new WorkplaceFilter<>("salesPlaceFilter", salesPlaceFilterConverter);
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
            salesPlace = workplaceSettings.getFilterValue(salesPlaceFilter)
                    .orElse(null);
            enlargedDirectionNameTemplate = workplaceSettings.getFilterValue(enlargedDirectionNameTemplateFilter)
                    .orElse(null);
        }

        void save() {
            workplaceSettings.setFilterValue(monthSinceFilter, monthSince);
            workplaceSettings.setFilterValue(monthTillFilter, monthTill);
            workplaceSettings.setFilterValue(producersFilter, producers);
            workplaceSettings.setFilterValue(marketFilter, market);
            workplaceSettings.setFilterValue(salesPlaceFilter, salesPlace);
            workplaceSettings.setFilterValue(enlargedDirectionNameTemplateFilter, enlargedDirectionNameTemplate);
            workplaceSettings.save();
        }

        public PipeOilSuppliesSearchCriteria toSearchCriteria() {
            UUID salesPlaceId = salesPlace != null
                    ? salesPlace.getId()
                    : null;

            return PipeOilSuppliesSearchCriteria.builder()
                    .monthSince(monthSince)
                    .monthTill(monthTill)
                    .producerIds(extractIds(producers))
                    .market(market)
                    .salesPlaceId(salesPlaceId)
                    .enlargedDirectionNameTemplate(strip(enlargedDirectionNameTemplate))
                    .username(username)
                    .build();
        }
    }
}
