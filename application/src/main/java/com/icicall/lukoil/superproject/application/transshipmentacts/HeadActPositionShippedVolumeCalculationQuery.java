package com.icicall.lukoil.superproject.application.transshipmentacts;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.UUID;

public interface HeadActPositionShippedVolumeCalculationQuery {
    BigDecimal perform(@NotNull UUID headActId);
}
