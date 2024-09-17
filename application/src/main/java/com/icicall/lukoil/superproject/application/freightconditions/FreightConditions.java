package com.icicall.lukoil.superproject.application.freightconditions;

import com.icicall.lukoil.superproject.common.web.freightconditions.FreightConditionsSearchCriteria;
import com.icicall.lukoil.superproject.domain.main.freightconditions.FreightCondition;
import lombok.NonNull;

import javax.validation.constraints.NotBlank;
import java.util.List;
import java.util.UUID;

public interface FreightConditions {

    List<FreightCondition> getAll(@NonNull FreightConditionsSearchCriteria searchCriteria);

    FreightCondition get(@NonNull UUID id);

    boolean isNameUsed(@NonNull UUID excludedId, @NotBlank String name);

    void remove(@NonNull UUID id);

    void add(FreightCondition freightCondition);
}
