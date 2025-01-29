package com.icicall.lukoil.superproject.common.web.planbatches;

import lombok.val;

import java.math.BigDecimal;
import java.math.RoundingMode;

import static com.icicall.lukoil.superproject.common.utils.Constants.HUNDRED;

public interface PipeTransportation {
    /**
     * Голова - количество на входе в трубу.
     */
    BigDecimal getQuantityIn();

    /**
     * Хвост - количество, слитое из трубы.
     */
    BigDecimal getQuantityOut();

    /**
     * Расч. коэффициент потерь.
     */
    default BigDecimal getLossCoefficient() {
        val quantityIn = getQuantityIn();
        val quantityOut = getQuantityOut();

        if (getQuantityIn() == null || getQuantityOut() == null || quantityIn.signum() == 0) {
            return null;
        }

        if (quantityOut.signum() == 0) {
            return HUNDRED;
        }

        return HUNDRED.subtract(
                quantityOut.divide(quantityIn, 6, RoundingMode.HALF_UP)
                        .movePointRight(2));
    }
}
