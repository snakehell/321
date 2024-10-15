package com.icicall.lukoil.superproject.web.downloadreports.contractenforcement;

import com.icicall.ideal.portal.spring.core.account.WorkplaceFilter;
import com.icicall.ideal.portal.spring.core.user.User;
import com.icicall.ideal.portal.spring.web.account.workplacesettings.WorkplaceSettingsHolder;
import com.icicall.lukoil.superproject.application.counterparties.CounterpartyService;
import com.icicall.lukoil.superproject.application.downloadreports.DownloadReportService;
import com.icicall.lukoil.superproject.application.responsiblepersons.ResponsiblePersonsService;
import com.icicall.lukoil.superproject.common.responsiblepersons.PrintedFormAuthority;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.downloadreports.contractenforcement.ContractEnforcementPrintedForm;
import com.icicall.lukoil.superproject.common.web.downloadreports.contractenforcement.ContractEnforcementSearchCriteria;
import com.icicall.lukoil.superproject.common.web.responsiblepersons.ResponsiblePersonDto;
import com.icicall.lukoil.superproject.common.web.responsiblepersons.ResponsiblePersonsSearchCriteria;
import com.icicall.lukoil.superproject.common.web.responsiblepersons.authorities.AuthorityDto;
import com.icicall.lukoil.superproject.web.utils.ToastAssistant;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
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

import static com.icicall.lukoil.superproject.common.KsssCodeConstants.Counterparties.LUKOIL_COUNTERPARTY_CODE;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ContractEnforcementReportManager {
    final DownloadReportService downloadReportService;
    final ResponsiblePersonsService responsiblePersonsService;
    final CounterpartyService counterpartyService;
    final ContractEnforcementExcelExporter excelExporter;
    final ResourceBundle messagesBundle;
    @Getter
    final Filters filters;

    @Getter
    final List<ResponsiblePersonDto> responsiblePersons = new ArrayList<>();

    @Getter
    @Setter
    ResponsiblePersonDto responsiblePerson;

    CounterpartyDto lukoilCounterparty;

    ContractEnforcementPrintedForm finalPrintedForm;

    @PostConstruct
    private void prepare() {
        responsiblePersons.addAll(responsiblePersonsService.getAll(ResponsiblePersonsSearchCriteria.builder()
                .printedFormAuthority(PrintedFormAuthority.CONTRACTS_FULFILLMENT_RESPONSIBLE)
                .build()));

        responsiblePerson = responsiblePersons.stream()
                .filter(r -> r.getAuthorities()
                        .stream()
                        .anyMatch(AuthorityDto::getByDefault))
                .findFirst()
                .orElse(null);

        lukoilCounterparty = counterpartyService.getByCode(LUKOIL_COUNTERPARTY_CODE);
    }

    public void prepareReport() {
        filters.save();

        ContractEnforcementPrintedForm printedForm =
                downloadReportService.getContractEnforcementReport(filters.toSearchCriteria());

        if (printedForm.isEmpty()) {
            String message = messagesBundle.getString("resultsNotFound");
            ToastAssistant.showError(message);
            return;
        }

        finalPrintedForm = ContractEnforcementPrintedForm.builder()
                .period(printedForm.getPeriod())
                .lukoilCounterparty(lukoilCounterparty)
                .responsiblePerson(responsiblePerson)
                .contracts(printedForm.getContracts())
                .transportTypes(printedForm.getTransportTypes())
                .countryCustomerCompliance(printedForm.getCountryCustomerCompliance())
                .portCountryCompliance(printedForm.getPortCountryCompliance())
                .build();

        clickHiddenDownloadButton();
    }

    private void clickHiddenDownloadButton() {
        var script = "document.getElementById('hiddenDownloadButton').click()";
        Ajax.oncomplete(script);
    }

    public void downloadReport() throws IOException {
        if (finalPrintedForm != null) {
            excelExporter.downloadReport(finalPrintedForm, filters.getPeriod());
        }
        finalPrintedForm = null;
    }

    @Component
    @ViewScoped
    @Getter
    @Setter
    @FieldDefaults(level = AccessLevel.PRIVATE)
    public static class Filters implements Serializable {
        final WorkplaceSettingsHolder workplaceSettings;
        final WorkplaceFilter<YearMonth> periodFilter;

        final String username;
        YearMonth period;

        public Filters(WorkplaceSettingsHolder workplaceSettings,
                       User currentUser) {
            this.workplaceSettings = workplaceSettings;
            this.username = currentUser.getUsername();

            periodFilter = WorkplaceFilter.ofYearMonth("periodFilter");

            setFiltersValues();
        }

        private void setFiltersValues() {
            period = workplaceSettings.getFilterValue(periodFilter)
                    .orElseGet(YearMonth::now);
        }

        void save() {
            workplaceSettings.setFilterValue(periodFilter, period);
            workplaceSettings.save();
        }

        public ContractEnforcementSearchCriteria toSearchCriteria() {
            return new ContractEnforcementSearchCriteria(period, username);
        }
    }
}
