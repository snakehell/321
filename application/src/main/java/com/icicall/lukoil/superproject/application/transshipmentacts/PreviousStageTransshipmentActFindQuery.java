package com.icicall.lukoil.superproject.application.transshipmentacts;

import com.icicall.lukoil.superproject.common.integration.transshipmentacts.PreviousStageTransshipmentActData;
import lombok.NonNull;

import java.util.Optional;
import java.util.UUID;

public interface PreviousStageTransshipmentActFindQuery {

    Optional<PreviousStageTransshipmentActData> perform(@NonNull UUID transshipmentActPositionId);
}
