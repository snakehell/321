package com.icicall.lukoil.superproject.web.plannedorders;

import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.Value;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.Map;

@Value
@Builder
public class ForecastsProcessingRowItem {
    String name;
    @Getter(AccessLevel.NONE)
    Map<YearMonth, BigDecimal> amounts;
    @Getter(AccessLevel.NONE)
    ForecastsProcessingRowType type;
    BigDecimal amount;

    public String getRowStyleClass() {
        return type.getStyle();
    }

    public BigDecimal getPartitionAmount(YearMonth partitionStart) {
        return amounts.getOrDefault(partitionStart, BigDecimal.ZERO);
    }

    public boolean isSummaryHeader() {
        return type == ForecastsProcessingRowType.SUMMARY_HEADER;
    }
}
