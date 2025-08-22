package com.icicall.lukoil.superproject.common;

public interface HistoricallyNamed {
    boolean isFoundByHistoryName();

    default String getHistoricStyleClass() {
        return isFoundByHistoryName()
                ? "highlight-history"
                : "";
    }
}
