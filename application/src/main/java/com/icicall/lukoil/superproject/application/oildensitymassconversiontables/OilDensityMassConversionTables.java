package com.icicall.lukoil.superproject.application.oildensitymassconversiontables;

import com.icicall.lukoil.superproject.domain.main.oildensitymassconversiontables.OilDensityMassConversionTablePosition;
import lombok.NonNull;

import java.math.BigDecimal;
import java.util.Optional;

public interface OilDensityMassConversionTables {
    Optional<OilDensityMassConversionTablePosition> findPosition(@NonNull String code, @NonNull BigDecimal density20);
}
