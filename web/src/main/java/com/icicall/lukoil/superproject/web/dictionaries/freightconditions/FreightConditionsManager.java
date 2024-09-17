package com.icicall.lukoil.superproject.web.dictionaries.freightconditions;

import com.icicall.lukoil.superproject.application.freightconditions.FreightConditionsService;
import com.icicall.lukoil.superproject.common.web.freightconditions.FreightConditionDto;
import com.icicall.lukoil.superproject.common.web.freightconditions.FreightConditionReportDto;
import com.icicall.lukoil.superproject.common.web.freightconditions.FreightConditionsSearchCriteria;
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
import java.util.List;
import java.util.UUID;

import static com.icicall.lukoil.superproject.common.web.utils.StringUtils.strip;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class FreightConditionsManager {

    final FreightConditionsService service;

    @Getter
    final Filters filters;

    @Getter
    List<FreightConditionReportDto> items = Collections.emptyList();

    @PostConstruct
    public void update() {
        items = service.getReports(filters.toSearchCriteria());
    }

    public FreightConditionDto get(@NonNull UUID id) {
        return service.get(id);
    }

    public void remove(FreightConditionReportDto freightCondition) {
        service.remove(freightCondition.getId());
        update();
    }

    public FreightConditionDto create() {
        return FreightConditionDto.builder()
                .build();
    }

    @Component
    @ViewScoped
    @Getter
    @Setter
    @FieldDefaults(level = AccessLevel.PRIVATE)
    public static class Filters implements Serializable {
        String template;
        boolean showOnlyActive;

        public FreightConditionsSearchCriteria toSearchCriteria() {
            return FreightConditionsSearchCriteria.builder()
                    .nameTemplate(strip(template))
                    .showOnlyActive(showOnlyActive)
                    .build();
        }
    }
}
