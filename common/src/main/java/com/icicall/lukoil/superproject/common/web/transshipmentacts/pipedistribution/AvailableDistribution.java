package com.icicall.lukoil.superproject.common.web.transshipmentacts.pipedistribution;

import lombok.AccessLevel;
import lombok.Builder;
import lombok.Data;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;
import java.util.UUID;

@Data
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class AvailableDistribution {
    UUID actId;
    BigDecimal volume;
    Type type;

    public enum Type {
        /**
         * Доступно к распределению на голове.
         */
        HEAD,
        /**
         * Доступно к распределению на хвосте.
         */
        TAIL
    }
}
