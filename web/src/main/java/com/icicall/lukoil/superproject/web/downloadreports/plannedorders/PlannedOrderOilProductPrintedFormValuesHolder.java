package com.icicall.lukoil.superproject.web.downloadreports.plannedorders;

import com.icicall.lukoil.superproject.common.externalencoding.ExternalDescriptionsMatchingHelper;
import com.icicall.lukoil.superproject.common.web.plannedorders.PlannedOrderCommentDto;
import com.icicall.lukoil.superproject.common.web.plannedorders.PlannedOrderDto;
import com.icicall.lukoil.superproject.common.web.plannedorders.SettingSalesPlaceDto;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import com.icicall.lukoil.superproject.common.web.salesplaces.SalesPlaceDto;
import com.icicall.lukoil.superproject.web.plannedorders.oilproduct.PlannedOrderByOilProductReportDto;
import lombok.Value;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Value
public class PlannedOrderOilProductPrintedFormValuesHolder {
    PlannedOrderDto plannedOrder;
    Collection<PlannedOrderByOilProductReportDto> reports;
    Map<PlannedOrderCommentDto, Integer> starsCountMap;
    ExternalDescriptionsMatchingHelper matchingHelper;
    Map<SalesPlaceDto, RouteNodeDto> destinationPointsMap;

    public static PlannedOrderOilProductPrintedFormValuesHolder of(
            PlannedOrderDto plannedOrder,
            Collection<PlannedOrderByOilProductReportDto> reports,
            ExternalDescriptionsMatchingHelper matchingHelper,
            Map<SalesPlaceDto, RouteNodeDto> destinationPointsMap) {

        Map<PlannedOrderCommentDto, Integer> starsCountMap = calculateStarsCountMap(plannedOrder, reports);

        return new PlannedOrderOilProductPrintedFormValuesHolder(
                plannedOrder,
                reports,
                starsCountMap,
                matchingHelper,
                destinationPointsMap);
    }

    private static Map<PlannedOrderCommentDto, Integer> calculateStarsCountMap(
            PlannedOrderDto plannedOrder,
            Collection<PlannedOrderByOilProductReportDto> reports) {

        Map<PlannedOrderCommentDto, Integer> starsCountMap = new HashMap<>();
        Set<PlannedOrderCommentDto> linkedComments = reports
                .stream()
                .map(PlannedOrderByOilProductReportDto::getRows)
                .flatMap(Collection::stream)
                .map(PlannedOrderByOilProductReportDto.Row::getDestinationPoint)
                .map(SettingSalesPlaceDto::getComment)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        int counter = 1;
        for (PlannedOrderCommentDto comment : plannedOrder.getComments()) {
            if (linkedComments.contains(comment)) {
                starsCountMap.put(comment, counter++);
            }
        }

        return starsCountMap;
    }
}
