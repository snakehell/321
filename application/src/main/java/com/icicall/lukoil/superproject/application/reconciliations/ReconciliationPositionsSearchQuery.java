package com.icicall.lukoil.superproject.application.reconciliations;

import com.icicall.lukoil.superproject.common.integration.reconciliations.ReconciliationActDto;
import com.icicall.lukoil.superproject.common.integration.requests.DataFlow;

import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.List;

public interface ReconciliationPositionsSearchQuery {

    List<ReconciliationActDto> perform(@NotNull LocalDateTime since,
                                       @NotNull LocalDateTime till,
                                       @NotNull DataFlow dataFlow);
}
