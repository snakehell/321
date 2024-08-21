package com.icicall.lukoil.superproject.common.web.downloadreports.oilquality;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

@AllArgsConstructor(access = AccessLevel.PRIVATE)
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Getter
public enum OilQualityType {
    BILL_OF_LADING(0, 16),
    ACT(1, 19),
    AGENT(2, 17);

    /**
     * Порядковый номер листа документа Excel.
     */
    int sheetOrder;

    /**
     * Фиксированное количество столбцов в листе документа Excel.
     */
    int columnsCount;
}
