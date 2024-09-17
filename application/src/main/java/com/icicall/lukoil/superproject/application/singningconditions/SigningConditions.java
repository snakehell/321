package com.icicall.lukoil.superproject.application.singningconditions;

import com.icicall.lukoil.superproject.common.web.signingconditions.SigningConditionsSearchCriteria;
import com.icicall.lukoil.superproject.domain.main.signingconditions.SigningCondition;
import lombok.NonNull;

import javax.validation.constraints.NotBlank;
import java.util.List;
import java.util.UUID;

public interface SigningConditions {
    List<SigningCondition> getAll(@NonNull SigningConditionsSearchCriteria searchCriteria);

    SigningCondition get(@NonNull UUID id);

    boolean isNameUsed(@NonNull UUID excludedId, @NotBlank String name);

    void remove(@NonNull UUID id);

    void add(SigningCondition signingCondition);
}
