package com.icicall.lukoil.superproject.application.transshipmentacts;

import com.icicall.lukoil.superproject.common.integration.transshipmentacts.PreviousStageDispatchTransshipmentActData;
import lombok.NonNull;

import java.util.Optional;
import java.util.UUID;

public interface PreviousStageDispatchTransshipmentActFindQuery {

    Optional<PreviousStageDispatchTransshipmentActData> perform(@NonNull UUID transshipmentActPositionId);
}
