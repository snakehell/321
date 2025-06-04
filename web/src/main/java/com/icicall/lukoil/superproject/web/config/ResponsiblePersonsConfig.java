package com.icicall.lukoil.superproject.web.config;

import com.icicall.lukoil.superproject.application.responsiblepersons.ResponsiblePersonsService;
import com.icicall.lukoil.superproject.common.responsiblepersons.PrintedFormAuthority;
import com.icicall.lukoil.superproject.common.web.responsiblepersons.ResponsiblePersonDto;
import com.icicall.lukoil.superproject.common.web.responsiblepersons.ResponsiblePersonsSearchCriteria;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.faces.view.ViewScoped;
import java.util.Collections;
import java.util.List;

@Configuration
@RequiredArgsConstructor
public class ResponsiblePersonsConfig {
    private final ResponsiblePersonsService responsiblePersonsService;

    @ViewScoped
    @Bean("loadingInstructionExecutives")
    public List<ResponsiblePersonDto> loadingInstructionSignatories() {
        return Collections.unmodifiableList(
                responsiblePersonsService.getAll(ResponsiblePersonsSearchCriteria.builder()
                        .printedFormAuthority(PrintedFormAuthority.LOADING_INSTRUCTION_SIGNATORY)
                        .build())
        );
    }

    @ViewScoped
    @Bean("loadingInstructionAddressees")
    public List<ResponsiblePersonDto> loadingInstructionAddressees() {
        return Collections.unmodifiableList(
                responsiblePersonsService.getAll(ResponsiblePersonsSearchCriteria.builder()
                        .printedFormAuthority(PrintedFormAuthority.LOADING_INSTRUCTION_ADDRESSEE)
                        .build())
        );
    }

    @ViewScoped
    @Bean("transportationOrderSignatories")
    public List<ResponsiblePersonDto> transportationOrderSignatories() {
        return Collections.unmodifiableList(
                responsiblePersonsService.getAll(ResponsiblePersonsSearchCriteria.builder()
                        .printedFormAuthority(PrintedFormAuthority.TRANSPORTATION_ORDER_SIGNATORY)
                        .build())
        );
    }

    @ViewScoped
    @Bean("refineryConfirmationSignatories")
    public List<ResponsiblePersonDto> refineryConfirmationSignatories() {
        return Collections.unmodifiableList(
                responsiblePersonsService.getAll(ResponsiblePersonsSearchCriteria.builder()
                        .printedFormAuthority(PrintedFormAuthority.REFINERY_CONFIRMATION_SIGNATORY)
                        .build())
        );
    }

    @ViewScoped
    @Bean("plannedOrderSignatories")
    public List<ResponsiblePersonDto> plannedOrderSignatories() {
        return Collections.unmodifiableList(
                responsiblePersonsService.getAll(ResponsiblePersonsSearchCriteria.builder()
                        .printedFormAuthority(PrintedFormAuthority.PLANNED_ORDER_SIGNATORY)
                        .build())
        );
    }

    @ViewScoped
    @Bean("plannedOrderExecutors")
    public List<ResponsiblePersonDto> plannedOrderExecutors() {
        return Collections.unmodifiableList(
                responsiblePersonsService.getAll(ResponsiblePersonsSearchCriteria.builder()
                        .printedFormAuthority(PrintedFormAuthority.PLANNED_ORDER_EXECUTIVE)
                        .loginFilled(true)
                        .build())
        );
    }
}
