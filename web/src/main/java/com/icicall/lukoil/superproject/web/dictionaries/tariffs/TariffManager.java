package com.icicall.lukoil.superproject.web.dictionaries.tariffs;

import com.icicall.ideal.idealfaces.util.Toasts;
import com.icicall.lukoil.superproject.application.currencies.CurrencyService;
import com.icicall.lukoil.superproject.application.tariffsections.TariffSectionService;
import com.icicall.lukoil.superproject.common.oiltypes.OilTypeDto;
import com.icicall.lukoil.superproject.common.utils.DateUtils;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.currencies.CurrencyDto;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeDto;
import com.icicall.lukoil.superproject.common.web.tariffs.TariffReportDto;
import com.icicall.lukoil.superproject.common.web.tariffs.TariffReportSearchCriteria;
import com.icicall.lukoil.superproject.common.web.tariffs.TariffsPrintedForm;
import com.icicall.lukoil.superproject.common.web.tariffsections.TariffSectionDto;
import com.icicall.lukoil.superproject.web.downloadreports.tariffs.TariffPrintedFormMapper;
import com.icicall.lukoil.superproject.web.downloadreports.tariffs.TariffsExcelExporter;
import com.icicall.lukoil.superproject.web.utils.AvailableCargoTypes;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.omnifaces.util.Ajax;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import javax.annotation.PostConstruct;
import javax.faces.view.ViewScoped;
import java.io.IOException;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.ResourceBundle;
import java.util.UUID;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.common.web.utils.StringUtils.strip;
import static java.util.Comparator.naturalOrder;
import static java.util.Comparator.reverseOrder;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TariffManager {
    final TariffSectionService tariffSectionService;
    final CurrencyService currencyService;
    final ResourceBundle messagesBundle;
    final TariffsExcelExporter excelExporter;
    final TariffPrintedFormMapper printedFormMapper;

    @Getter
    final Filters filters;

    @Getter
    List<TariffReportDto> items;

    List<TariffsPrintedForm> printedForms;

    @PostConstruct
    public void update() {
        items = tariffSectionService.getReports(filters.toSearchCriteria())
                .stream()
                .sorted(getTariffSectionComparator())
                .collect(Collectors.toList());
    }

    private Comparator<TariffReportDto> getTariffSectionComparator() {
        return Comparator.comparing(TariffReportDto::getName, naturalOrder())
                .thenComparing(TariffReportDto::getServiceTypeName, naturalOrder())
                .thenComparing(TariffReportDto::getStartDate, reverseOrder());
    }

    public void prepareReport() {
        if (items.isEmpty()) {
            String message = messagesBundle.getString("resultsNotFound");
            Toasts.showError(message);
            return;
        }

        printedForms = items.stream()
                .map(printedFormMapper::toPrintedForm)
                .sorted(Comparator.comparing(TariffsPrintedForm::getName, naturalOrder()))
                .collect(Collectors.toList());

        clickHiddenDownloadButton();
    }

    private void clickHiddenDownloadButton() {
        String query = "document.getElementById('hiddenTariffDownloadButton').click()";
        Ajax.oncomplete(query);
    }

    public void downloadReport() throws IOException {
        if (!CollectionUtils.isEmpty(printedForms)) {
            excelExporter.downloadReport(printedForms, filters.getSinceDate(), filters.getTillDate());
        }
        printedForms = Collections.emptyList();
    }

    public List<CurrencyDto> getCurrencies() {
        return currencyService.getAll();
    }

    public TariffSectionDto getTariffSection(UUID id) {
        return tariffSectionService.get(id);
    }

    @Component
    @ViewScoped
    @Getter
    @Setter
    @FieldDefaults(level = AccessLevel.PRIVATE)
    public static class Filters implements Serializable {
        CargoType cargoType;
        LocalDate sinceDate;
        LocalDate tillDate;
        String tariffSection;
        CounterpartyDto serviceProvider;
        MaterialTechnicalResourceNodeDto mtrNode;
        OilTypeDto oilType;
        CounterpartyDto manufacturer;
        Boolean active;

        public Filters(AvailableCargoTypes availableCargoTypes) {
            this.cargoType = availableCargoTypes.getValues()
                    .stream()
                    .findFirst()
                    .orElse(null);

            this.sinceDate = DateUtils.getStartOfCurrentMonth();
            this.tillDate = DateUtils.getEndOfCurrentMonth();

            this.active = true;
        }

        public TariffReportSearchCriteria toSearchCriteria() {
            return TariffReportSearchCriteria.builder()
                    .cargoType(cargoType)
                    .sinceDate(sinceDate)
                    .tillDate(tillDate)
                    .tariffSectionTemplate(strip(tariffSection))
                    .serviceProvider(serviceProvider)
                    .active(active)
                    .build();
        }
    }
}
