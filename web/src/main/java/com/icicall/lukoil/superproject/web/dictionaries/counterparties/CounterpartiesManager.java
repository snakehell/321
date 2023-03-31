package com.icicall.lukoil.superproject.web.dictionaries.counterparties;

import com.icicall.lukoil.superproject.application.counterparties.CounterpartyService;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartySearchCriteria;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.faces.view.ViewScoped;
import java.io.Serializable;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class CounterpartiesManager implements Serializable {

    final CounterpartyService counterpartyService;
    @Getter
    final Filters filters;

    @Getter
    List<CounterpartyDto> items = Collections.emptyList();

    @PostConstruct
    public void update() {
        items = counterpartyService.getAll(filters.toSearchCriteria());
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

        public CounterpartySearchCriteria toSearchCriteria() {
            return CounterpartySearchCriteria.builder()
                    .nameTemplate(template)
                    .code(code)
                    .build();
        }
    }
}
