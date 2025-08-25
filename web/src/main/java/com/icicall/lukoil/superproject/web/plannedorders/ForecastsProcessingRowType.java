package com.icicall.lukoil.superproject.web.plannedorders;

import com.icicall.lukoil.superproject.common.web.plannedorders.SalesPlaceDirection;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Getter
public enum ForecastsProcessingRowType {
    PRODUCT("", "product-row", null, null),
    PRODUCER("", "producer-row", null, null),
    DEPARTURE_POINT("", "departure-point-row", null, null),
    SALES_PLACE("", "", null, null),
    SUMMARY_HEADER("summary", "summary-row", null, null),
    TOTAL_SUPPLIES("totalSupplies", "total-supplies-row", null, null),
    TOTAL_RUSSIAN_REFINERIES("totalRussianRefineries", "total-row", SalesPlaceDirection.FACTORY_RUS, 1),
    TOTAL_RUS("totalRus", "total-row", SalesPlaceDirection.RUS, 2),
    SALES_AREA_TOTAL("totalInBrackets", "", null, null),
    TOTAL_CIS("totalCIS", "total-row", SalesPlaceDirection.CIS, 3),
    TOTAL_EXPORT("totalExport", "total-row", SalesPlaceDirection.EXPORT, 5),
    TOTAL_OTHER("totalOther", "total-row", SalesPlaceDirection.OTHERS, 5),
    TOTAL_EXCHANGE_RESOURCE("totalExchangeResource", "exchange-resource-row", null, null),
    EXCHANGE_RESOURCE("", "", null, null);

    String bundleKey;
    String style;
    SalesPlaceDirection salesPlaceDirection;
    Integer directionSortNumber;

    public static List<ForecastsProcessingRowType> getSortedDirectionalTypes() {
        return Arrays.stream(values())
                .filter(type -> type.getSalesPlaceDirection() != null)
                .sorted(Comparator.comparing(ForecastsProcessingRowType::getDirectionSortNumber))
                .toList();
    }
}
