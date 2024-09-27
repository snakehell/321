package com.icicall.lukoil.superproject.common.web.downloadreports.barrelparameters;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

@AllArgsConstructor(access = AccessLevel.PRIVATE)
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Getter
public enum BarrelParametersPrintedFormType {
    PORT(0),
    PIPE(1),
    RAILWAY(2);

    /**
     * Порядковый номер листа документа Excel.
     */
    int sheetOrder;
}
