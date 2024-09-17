package com.icicall.lukoil.superproject.web.signingconditions;

import com.icicall.lukoil.superproject.application.singningconditions.SigningConditionService;
import com.icicall.lukoil.superproject.common.web.signingconditions.SigningConditionDto;
import com.icicall.lukoil.superproject.common.web.signingconditions.SigningConditionsSearchCriteria;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;
import java.util.Collections;
import java.util.List;

@Component
@ViewScoped
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AvailableSigningConditions {

    List<SigningConditionDto> values;

    public AvailableSigningConditions(SigningConditionService service) {
        values = service.getAll(SigningConditionsSearchCriteria.builder()
                .showOnlyActive(true)
                .build());
    }

    public List<SigningConditionDto> getValues() {
        return Collections.unmodifiableList(values);
    }

    public SigningConditionDto getDefaultValue() {
        return values.size() == 1
                ? values.get(0)
                : null;
    }
}
