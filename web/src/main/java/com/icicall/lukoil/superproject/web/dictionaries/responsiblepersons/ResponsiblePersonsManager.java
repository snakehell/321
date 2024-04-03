package com.icicall.lukoil.superproject.web.dictionaries.responsiblepersons;

import com.icicall.lukoil.superproject.application.responsiblepersons.ResponsiblePersonsService;
import com.icicall.lukoil.superproject.common.responsiblepersons.PrintedFormAuthority;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.responsiblepersons.ResponsiblePersonDto;
import com.icicall.lukoil.superproject.common.web.responsiblepersons.ResponsiblePersonReportDto;
import com.icicall.lukoil.superproject.common.web.responsiblepersons.ResponsiblePersonsSearchCriteria;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.faces.view.ViewScoped;
import java.io.Serializable;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

import static com.icicall.lukoil.superproject.common.web.utils.StringUtils.strip;
import static java.util.Comparator.naturalOrder;
import static java.util.Comparator.nullsLast;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ResponsiblePersonsManager implements Serializable {

    final ResponsiblePersonsService responsiblePersonsService;

    @Getter
    final Filters filters;

    @Getter
    List<ResponsiblePersonReportDto> items = Collections.emptyList();

    @PostConstruct
    public void init() {
        update();
    }

    public void update() {
        items = responsiblePersonsService.getReports(filters.toSearchCriteria());
        sortItems();
    }

    public ResponsiblePersonDto get(@NonNull UUID id) {
        return responsiblePersonsService.get(id);
    }

    public ResponsiblePersonDto create() {
        return ResponsiblePersonDto.builder()
                .build();
    }

    private void sortItems() {
        items.sort(Comparator.comparing(ResponsiblePersonReportDto::getLastName, nullsLast(naturalOrder()))
                .thenComparing(ResponsiblePersonReportDto::getName, nullsLast(naturalOrder()))
                .thenComparing(ResponsiblePersonReportDto::getId, nullsLast(naturalOrder())));
    }

    public Long getItemsAmount() {
        return items.stream()
                .distinct()
                .count();
    }

    @Component
    @ViewScoped
    @Getter
    @Setter
    @FieldDefaults(level = AccessLevel.PRIVATE)
    public static class Filters implements Serializable {
        String template;
        CounterpartyDto counterparty;
        List<PrintedFormAuthority> printedFormAuthorities;

        public ResponsiblePersonsSearchCriteria toSearchCriteria() {
            UUID counterpartyId = counterparty != null
                    ? counterparty.getId()
                    : null;

            return ResponsiblePersonsSearchCriteria.builder()
                    .template(strip(template))
                    .counterpartyId(counterpartyId)
                    .printedFormAuthorities(printedFormAuthorities)
                    .build();
        }
    }
}
