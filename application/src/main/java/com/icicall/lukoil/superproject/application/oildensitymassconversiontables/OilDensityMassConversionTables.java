package com.icicall.lukoil.superproject.application.oildensitymassconversiontables;

import com.icicall.lukoil.superproject.domain.main.oildensitymassconversiontables.OilDensityMassConversionTable;
import com.icicall.lukoil.superproject.domain.main.oildensitymassconversiontables.OilDensityMassConversionTablePosition;
import lombok.NonNull;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface OilDensityMassConversionTables {
    List<OilDensityMassConversionTable> getAll();

    Optional<OilDensityMassConversionTablePosition> findPosition(@NonNull String code, @NonNull BigDecimal density20);
}
