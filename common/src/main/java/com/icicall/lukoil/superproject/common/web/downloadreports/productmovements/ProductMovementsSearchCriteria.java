package com.icicall.lukoil.superproject.common.web.downloadreports.productmovements;

import lombok.Value;

import java.time.YearMonth;

@Value
public class ProductMovementsSearchCriteria {
    YearMonth month;
    String username;
}
