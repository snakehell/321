package com.icicall.lukoil.superproject.web.dictionaries.counterparties;

import com.icicall.lukoil.superproject.application.counterparties.CounterpartyService;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyReportDto;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartySearchCriteria;
import com.icicall.lukoil.superproject.common.web.counterparties.Role;
import com.icicall.lukoil.superproject.web.utils.ToastAssistant;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import javax.faces.view.ViewScoped;
import java.io.Serializable;
import java.util.Collections;
import java.util.List;
import java.util.ResourceBundle;
import java.util.UUID;

import static com.icicall.lukoil.superproject.common.web.utils.StringUtils.strip;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class CounterpartiesManager implements Serializable {

    final CounterpartyService counterpartyService;
    final ResourceBundle messagesBundle;

    @Getter
    final Filters filters;

    @Getter
    List<CounterpartyReportDto> items = Collections.emptyList();

    public void update() {
        CounterpartySearchCriteria searchCriteria = filters.toSearchCriteria();

        if (!StringUtils.hasText(searchCriteria.getNameTemplate())
                && !StringUtils.hasText(searchCriteria.getCode())
                && CollectionUtils.isEmpty(searchCriteria.getRoles())) {
            ToastAssistant.showError(messagesBundle.getString("needAtLeastOneFieldForSearch"));
            return;
        }

        items = counterpartyService.getReports(filters.toSearchCriteria());
    }

    public CounterpartyDto get(@NonNull UUID id) {
        return counterpartyService.get(id);
    }

    @Component
    @ViewScoped
    @NoArgsConstructor
    @Getter
    @Setter
    @FieldDefaults(level = AccessLevel.PRIVATE)
    public static class Filters implements Serializable {
        String template;
        String code;
        List<Role> roles;
        boolean searchByActiveName = true;

        public CounterpartySearchCriteria toSearchCriteria() {
            return CounterpartySearchCriteria.builder()
                    .nameTemplate(strip(template))
                    .code(strip(code))
                    .roles(roles)
                    .searchByActiveName(searchByActiveName)
                    .build();
        }
    }
}
