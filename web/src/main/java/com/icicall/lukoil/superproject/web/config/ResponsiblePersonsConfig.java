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
}
