package com.icicall.lukoil.superproject.web.plannedorders;

import com.icicall.lukoil.superproject.common.web.utils.BigDecimalUtils;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class PlannedOrderUtils {

    public static BooleanSupplier createChangeSupplier(Supplier<BigDecimal> currentSupplier,
                                                       Supplier<BigDecimal> previousSupplier) {

        return () -> !BigDecimalUtils.isEqual(currentSupplier.get(), previousSupplier.get(), true);
    }

    public static boolean isValueChanged(boolean correction, BooleanSupplier changed) {
        return correction && changed.getAsBoolean();
    }
}
