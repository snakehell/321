package com.icicall.lukoil.superproject.web.downloadreports.masstransferact;

import com.icicall.ideal.portal.spring.core.account.WorkplaceFilter;
import com.icicall.ideal.portal.spring.core.user.User;
import com.icicall.ideal.portal.spring.core.user.UserService;
import com.icicall.ideal.portal.spring.web.account.workplacesettings.WorkplaceSettingsHolder;
import com.icicall.lukoil.superproject.application.downloadreports.DownloadReportService;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.downloadreports.masstransferact.MassTransferActPrintedForm;
import com.icicall.lukoil.superproject.common.web.downloadreports.masstransferact.MassTransferActSearchCriteria;
import com.icicall.lukoil.superproject.common.web.enums.TransneftParticipation;
import com.icicall.lukoil.superproject.common.web.userpresentation.LocalUserPresentation;
import com.icicall.lukoil.superproject.web.converters.CounterpartyFilterConverter;
import com.icicall.lukoil.superproject.web.converters.TransneftParticipationFilterConverter;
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
import java.util.ResourceBundle;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class MassTransferActReportManager {
    DownloadReportService downloadReportService;
    MassTransferActExcelExporter excelExporter;
    ResourceBundle messagesBundle;
    @Getter
    Filters filters;

    @NonFinal
    MassTransferActPrintedForm printedForm;

    public void prepareReport() {
        filters.save();

        printedForm = downloadReportService.getMassTransferActReport(filters.toSearchCriteria());

        if (CollectionUtils.isEmpty(printedForm.getPositions())) {
            String message = messagesBundle.getString("resultsNotFound");
            ToastAssistant.showError(message);
            return;
        }

        clickHiddenDownloadButton();
    }

    private void clickHiddenDownloadButton() {
        var script = "document.getElementById('hiddenDownloadButton').click()";
        Ajax.oncomplete(script);
    }

    public void downloadReport() throws IOException {
        excelExporter.downloadReport(printedForm, filters.month);
    }

    @Component
    @ViewScoped
    @Getter
    @Setter
    @FieldDefaults(level = AccessLevel.PRIVATE)
    public static class Filters implements Serializable {
        final String username;
        final WorkplaceSettingsHolder workplaceSettings;

        WorkplaceFilter<YearMonth> monthFilter;
        WorkplaceFilter<CounterpartyDto> producerFilter;
        WorkplaceFilter<TransneftParticipation> transneftParticipationFilter;

        YearMonth month;
        CounterpartyDto producer;
        TransneftParticipation transneftParticipation;
        LocalUserPresentation localUserPresentation;

        public Filters(WorkplaceSettingsHolder workplaceSettings,
                       CounterpartyFilterConverter counterpartyFilterConverter,
                       TransneftParticipationFilterConverter transneftParticipationFilterConverter,
                       User currentUser,
                       UserService userService) {
            this.workplaceSettings = workplaceSettings;
            this.localUserPresentation = buildUserPresentation(currentUser, userService);
            this.username = currentUser.getUsername();

            createFilters(counterpartyFilterConverter,
                    transneftParticipationFilterConverter);
            setFiltersValues();
        }

        private LocalUserPresentation buildUserPresentation(User currentUser, UserService userService) {
            User user = userService.build(currentUser.getId(), true);

            return LocalUserPresentation.builder()
                    .firstName(user.getFirstName())
                    .lastName(user.getLastName())
                    .middleName(user.getMiddleName())
                    .phoneNumber(user.getEnclosedInformation().getPhone())
                    .build();
        }

        private void createFilters(CounterpartyFilterConverter counterpartyFilterConverter,
                                   TransneftParticipationFilterConverter transneftParticipationFilterConverter) {
            monthFilter = WorkplaceFilter.ofYearMonth("monthFilter");
            producerFilter = new WorkplaceFilter<>("producerFilter", counterpartyFilterConverter);
            transneftParticipationFilter = new WorkplaceFilter<>("transneftParticipationFilter",
                    transneftParticipationFilterConverter);
        }

        private void setFiltersValues() {
            month = workplaceSettings.getFilterValue(monthFilter)
                    .orElseGet(YearMonth::now);
            producer = workplaceSettings.getFilterValue(producerFilter)
                    .orElse(null);
            transneftParticipation = workplaceSettings.getFilterValue(transneftParticipationFilter)
                    .orElse(TransneftParticipation.WITH_PARTICIPATION);
        }

        void save() {
            workplaceSettings.setFilterValue(monthFilter, month);
            workplaceSettings.setFilterValue(producerFilter, producer);
            workplaceSettings.setFilterValue(transneftParticipationFilter, transneftParticipation);
            workplaceSettings.save();
        }

        public MassTransferActSearchCriteria toSearchCriteria() {
            return MassTransferActSearchCriteria.builder()
                    .username(username)
                    .month(month)
                    .producer(producer)
                    .transneftParticipation(transneftParticipation)
                    .localUserPresentation(localUserPresentation)
                    .build();
        }
    }
}
