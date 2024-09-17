package com.icicall.lukoil.superproject.web.signingconditions;

import com.icicall.lukoil.superproject.application.singningconditions.SigningConditionService;
import com.icicall.lukoil.superproject.common.web.signingconditions.SigningConditionDto;
import com.icicall.lukoil.superproject.common.web.signingconditions.SigningConditionReportDto;
import com.icicall.lukoil.superproject.common.web.signingconditions.SigningConditionsSearchCriteria;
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
public class SigningConditionsManager {

    final SigningConditionService service;

    @Getter
    final Filters filters;

    @Getter
    List<SigningConditionReportDto> items = Collections.emptyList();

    @PostConstruct
    public void update() {
        items = service.getReports(filters.toSearchCriteria());
    }

    public SigningConditionDto get(@NonNull UUID id) {
        return service.get(id);
    }

    public void remove(SigningConditionReportDto signingCondition) {
        service.remove(signingCondition.getId());
        update();
    }

    public SigningConditionDto create() {
        return SigningConditionDto.builder()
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

        public SigningConditionsSearchCriteria toSearchCriteria() {
            return SigningConditionsSearchCriteria.builder()
                    .nameTemplate(strip(template))
                    .showOnlyActive(showOnlyActive)
                    .build();
        }
    }
}
