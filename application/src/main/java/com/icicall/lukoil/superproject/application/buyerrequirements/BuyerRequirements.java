package com.icicall.lukoil.superproject.application.buyerrequirements;

import com.icicall.lukoil.superproject.common.web.buyerrequirements.BuyerRequirementSearchCriteria;
import com.icicall.lukoil.superproject.domain.main.buyerrequirements.BuyerRequirement;
import lombok.NonNull;

import javax.validation.constraints.NotBlank;
import java.util.List;
import java.util.UUID;

public interface BuyerRequirements {
    List<BuyerRequirement> getAll(@NonNull BuyerRequirementSearchCriteria searchCriteria);

    BuyerRequirement get(@NonNull UUID id);

    void remove(@NonNull UUID id);

    BuyerRequirement add(@NonNull BuyerRequirement buyerRequirement);

    boolean isNameUsed(@NonNull UUID excludeId, @NotBlank String name);
}
