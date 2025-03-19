package com.icicall.lukoil.superproject.common.web.transshipmentacts;

import lombok.Value;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Предназначен для хранения объемов последующих документов для акта.
 */
@Value
public class TransshipmentActNextStageAmount {
    /**
     * Объем последующих актов перевалки.
     */
    BigDecimal actVolume;
    /**
     * Объем списаний по инвентаризации (к позициям акта).
     */
    BigDecimal shortageVolume;

    public static TransshipmentActNextStageAmount empty() {
        return new TransshipmentActNextStageAmount(BigDecimal.ZERO, BigDecimal.ZERO);
    }

    public BigDecimal getTotal() {
        return Objects.requireNonNullElse(actVolume, BigDecimal.ZERO)
                .add(Objects.requireNonNullElse(shortageVolume, BigDecimal.ZERO));
    }
}
