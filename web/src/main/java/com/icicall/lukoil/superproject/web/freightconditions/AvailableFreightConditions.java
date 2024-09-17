package com.icicall.lukoil.superproject.web.freightconditions;

import com.icicall.lukoil.superproject.application.freightconditions.FreightConditionsService;
import com.icicall.lukoil.superproject.common.web.freightconditions.FreightConditionDto;
import com.icicall.lukoil.superproject.common.web.freightconditions.FreightConditionsSearchCriteria;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;
import java.util.Collections;
import java.util.List;

@Component
@ViewScoped
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AvailableFreightConditions {

    List<FreightConditionDto> values;

    public AvailableFreightConditions(FreightConditionsService service) {
        values = service.getAll(FreightConditionsSearchCriteria.builder()
                .showOnlyActive(true)
                .build());
    }

    public List<FreightConditionDto> getValues() {
        return Collections.unmodifiableList(values);
    }

    public FreightConditionDto getDefaultValue() {
        return values.size() == 1
                ? values.get(0)
                : null;
    }
}
