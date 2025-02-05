package com.icicall.lukoil.superproject.application.transshipmentacts;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.Optional;

public interface PlanBatchReceiptVolumeCalculationQuery {
    Optional<BigDecimal> perform(@NotNull Integer planBatchId);
}
