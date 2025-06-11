package com.icicall.lukoil.superproject.web.downloadreports.plannedorders;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class PlannedOrderPrintedFormUtils {

    public static String getBulletPoint(int position) {
        final String asterisk = "*";
        return asterisk.repeat(position);
    }
}
