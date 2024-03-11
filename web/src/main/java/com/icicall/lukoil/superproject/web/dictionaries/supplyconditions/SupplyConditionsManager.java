package com.icicall.lukoil.superproject.web.dictionaries.supplyconditions;

import com.icicall.lukoil.superproject.application.supplyconditions.SupplyConditionService;
import com.icicall.lukoil.superproject.common.web.supplyconditions.SupplyConditionDto;
import com.icicall.lukoil.superproject.common.web.supplyconditions.SupplyConditionSearchCriteria;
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

import static com.icicall.lukoil.superproject.common.web.utils.StringUtils.strip;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class SupplyConditionsManager implements Serializable {
    final SupplyConditionService supplyConditionService;

    @Getter
    final Filters filters;

    @Getter
    List<SupplyConditionDto> items = Collections.emptyList();

    @PostConstruct
    public void init() {
        update();
    }

    public void update() {
        items = supplyConditionService.getAll(filters.toSearchCriteria());
    }

    public SupplyConditionDto get(@NonNull UUID id) {
        return supplyConditionService.get(id);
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

        public SupplyConditionSearchCriteria toSearchCriteria() {
            return SupplyConditionSearchCriteria.builder()
                    .nameTemplate(strip(template))
                    .code(strip(code))
                    .build();
        }
    }
}
