package com.icicall.lukoil.superproject.web.plannedorders;

import com.icicall.lukoil.superproject.application.externalencodingdictionaries.ExternalEncodingDictionaryService;
import com.icicall.lukoil.superproject.common.externalencoding.ExternalDescriptionsMatchingHelper;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.counterparties.Role;
import com.icicall.lukoil.superproject.common.web.externalencodingdictionaries.ExternalEncodingDictionaryDocumentType;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeDto;
import com.icicall.lukoil.superproject.common.web.plannedorders.ItemType;
import com.icicall.lukoil.superproject.common.web.plannedorders.PartitionAmountDto;
import com.icicall.lukoil.superproject.common.web.plannedorders.PlannedOrderDto;
import com.icicall.lukoil.superproject.common.web.plannedorders.PlannedOrderItemDto;
import com.icicall.lukoil.superproject.common.web.plannedorders.PlanningPeriodType;
import com.icicall.lukoil.superproject.common.web.plannedorders.ProducerRouteNodeDto;
import com.icicall.lukoil.superproject.common.web.plannedorders.SalesPlaceDirection;
import com.icicall.lukoil.superproject.common.web.plannedorders.SettingDto;
import com.icicall.lukoil.superproject.common.web.plannedorders.SettingSalesPlaceDto;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import com.icicall.lukoil.superproject.common.web.salesplaces.SalesPlaceDto;
import com.icicall.lukoil.superproject.common.web.utils.StringUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.common.web.externalencodingdictionaries.ExternalEncodingDictionaryBelonging.TN;
import static com.icicall.lukoil.superproject.common.web.externalencodingdictionaries.ExternalEncodingDictionaryDocumentType.ROUTE_NODE;
import static com.icicall.lukoil.superproject.common.web.externalencodingdictionaries.ExternalEncodingDictionaryDocumentType.SALES_PLACE;
import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractField;
import static com.icicall.lukoil.superproject.web.plannedorders.ForecastsProcessingRowType.getSortedDirectionalTypes;

@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
class ForecastsProcessingRowsConverter {
    ResourceBundle forecastsProcessingBundle;
    ExternalEncodingDictionaryService externalEncodingDictionaryService;

    List<ForecastsProcessingRowItem> convert(PlannedOrderDto plannedOrder) {

        List<ForecastsProcessingRowItem> result = new ArrayList<>();
        List<PlannedOrderItemDto> orderItems = plannedOrder.getPlannedOrderItems();
        Map<ExternalEncodingDictionaryDocumentType, Set<String>> codesByType =
                new EnumMap<>(ExternalEncodingDictionaryDocumentType.class);

        codesByType.put(ROUTE_NODE,
                orderItems.stream()
                        .map(PlannedOrderItemDto::getDeparturePoint)
                        .filter(Objects::nonNull)
                        .map(RouteNodeDto::getCode)
                        .collect(Collectors.toSet()));

        codesByType.put(SALES_PLACE,
                orderItems.stream()
                        .map(PlannedOrderItemDto::getSalesPlace)
                        .filter(Objects::nonNull)
                        .map(SalesPlaceDto::getCode)
                        .collect(Collectors.toSet()));

        val descriptions = externalEncodingDictionaryService.buildExternalDescriptions(codesByType, TN);
        val matchingHelper = new ExternalDescriptionsMatchingHelper(descriptions);

        Map<ItemType, List<PlannedOrderItemDto>> groupedItems = orderItems.stream()
                .collect(Collectors.groupingBy(PlannedOrderItemDto::getType));
        List<SettingDto> settings = plannedOrder.getSettings();

        processItems(groupedItems.getOrDefault(ItemType.ORDINARY, Collections.emptyList()),
                result,
                settings,
                matchingHelper,
                plannedOrder.getCargoType());

        processItems(groupedItems.getOrDefault(ItemType.THIRD_PARTY_RESOURCE, Collections.emptyList()),
                result,
                settings,
                matchingHelper,
                plannedOrder.getCargoType());

        addSummaryRows(orderItems, result, plannedOrder.getType(), matchingHelper);

        processExchangeRows(groupedItems.getOrDefault(ItemType.EXCHANGE_RESOURCE, Collections.emptyList()),
                result,
                settings,
                matchingHelper);

        return result;
    }

    private void processItems(List<PlannedOrderItemDto> items,
                              List<ForecastsProcessingRowItem> result,
                              List<SettingDto> settings,
                              ExternalDescriptionsMatchingHelper matchingHelper,
                              CargoType cargoType) {

        if (CollectionUtils.isEmpty(items)) {
            return;
        }

        Map<MaterialTechnicalResourceNodeDto, List<PlannedOrderItemDto>> itemsByProduct = items.stream()
                .collect(Collectors.groupingBy(PlannedOrderItemDto::getProduct));

        settings.stream()
                .sorted(Comparator.comparing(SettingDto::getSortNumber))
                .forEach(setting -> {
                    MaterialTechnicalResourceNodeDto product = setting.getProduct();
                    List<PlannedOrderItemDto> productItems = itemsByProduct.get(product);
                    if (cargoType != CargoType.OIL) {
                        result.add(createProductRow(product, productItems));
                    }
                    processProductItems(productItems, setting, result, matchingHelper);
                });
    }

    private void processExchangeRows(List<PlannedOrderItemDto> exchangeItems,
                                     List<ForecastsProcessingRowItem> result,
                                     List<SettingDto> settings,
                                     ExternalDescriptionsMatchingHelper matchingHelper) {

        if (CollectionUtils.isEmpty(exchangeItems)) {
            return;
        }
        result.add(createTotalRow(ForecastsProcessingRowType.TOTAL_EXCHANGE_RESOURCE, exchangeItems));

        Map<MaterialTechnicalResourceNodeDto, List<PlannedOrderItemDto>> itemsByProduct = exchangeItems.stream()
                .collect(Collectors.groupingBy(PlannedOrderItemDto::getProduct));

        settings.stream()
                .sorted(Comparator.comparing(SettingDto::getSortNumber))
                .map(SettingDto::getProduct)
                .forEach(product -> {
                    List<PlannedOrderItemDto> productItems = itemsByProduct.get(product);
                    if (productItems != null) {
                        result.add(createProductRow(product, productItems));
                        for (PlannedOrderItemDto item : productItems) {
                            result.add(createExchangeRow(item, matchingHelper));
                        }
                    }
                });
    }

    private ForecastsProcessingRowItem createExchangeRow(PlannedOrderItemDto item,
                                                         ExternalDescriptionsMatchingHelper matchingHelper) {

        return ForecastsProcessingRowItem.builder()
                .name(StringUtils.join(", ",
                        matchingHelper.getDescription(item.getDeparturePoint(),
                                        RouteNodeDto::getCode,
                                        ExternalEncodingDictionaryDocumentType.ROUTE_NODE)
                                .orElseGet(() -> item.getDeparturePoint().getName()), item.getProducer().getName()))
                .type(ForecastsProcessingRowType.EXCHANGE_RESOURCE)
                .amounts(buildAmountsMap(item.getAmounts()))
                .amount(item.getAmount())
                .build();
    }

    private ForecastsProcessingRowItem createProductRow(MaterialTechnicalResourceNodeDto product,
                                                        List<PlannedOrderItemDto> productItems) {
        return ForecastsProcessingRowItem.builder()
                .name(product.getName())
                .type(ForecastsProcessingRowType.PRODUCT)
                .amounts(buildAmountsMap(calculateMonthlyAmounts(productItems)))
                .amount(getTotalAmount(productItems))
                .build();
    }

    private void processProductItems(List<PlannedOrderItemDto> productItems,
                                     SettingDto setting,
                                     List<ForecastsProcessingRowItem> result,
                                     ExternalDescriptionsMatchingHelper matchingHelper) {

        Map<CounterpartyDto, List<PlannedOrderItemDto>> itemsByProducer = productItems.stream()
                .collect(Collectors.groupingBy(PlannedOrderItemDto::getProducer));

        setting.getProducerRouteNodes()
                .stream()
                .sorted(Comparator.comparing(ProducerRouteNodeDto::getSortNumber))
                .map(ProducerRouteNodeDto::getProducer)
                .distinct()
                .forEach(producer -> {
                    List<PlannedOrderItemDto> producerItems = itemsByProducer.get(producer);
                    if (producerItems != null) {
                        result.add(createProducerRow(producer, producerItems));
                        processProducerItems(producerItems, setting, result, producer, matchingHelper);
                    }
                });
    }

    private ForecastsProcessingRowItem createProducerRow(CounterpartyDto producer,
                                                         List<PlannedOrderItemDto> producerItems) {
        return ForecastsProcessingRowItem.builder()
                .name(producer.getName())
                .type(ForecastsProcessingRowType.PRODUCER)
                .amounts(buildAmountsMap(calculateMonthlyAmounts(producerItems)))
                .amount(getTotalAmount(producerItems))
                .build();
    }

    private void processProducerItems(List<PlannedOrderItemDto> producerItems,
                                      SettingDto setting,
                                      List<ForecastsProcessingRowItem> result,
                                      CounterpartyDto producer,
                                      ExternalDescriptionsMatchingHelper matchingHelper) {

        Map<Optional<RouteNodeDto>, List<PlannedOrderItemDto>> itemsByRouteNode = producerItems.stream()
                .collect(Collectors.groupingBy(item -> Optional.ofNullable(item.getDeparturePoint())));

        setting.getProducerRouteNodes()
                .stream()
                .filter(prn -> producer.equals(prn.getProducer()))
                .sorted(Comparator.comparing(ProducerRouteNodeDto::getSortNumber))
                .map(ProducerRouteNodeDto::getDeparturePoint)
                .distinct()
                .map(Optional::ofNullable)
                .forEach(routeNode -> {
                    List<PlannedOrderItemDto> routeNodeItems = itemsByRouteNode.get(routeNode);
                    routeNode.ifPresent(routeNodeDto ->
                            result.add(createRouteNodeRow(routeNodeDto, routeNodeItems, matchingHelper)));
                    processRouteNodeItems(routeNodeItems, setting, result, matchingHelper);
                });
    }

    private ForecastsProcessingRowItem createRouteNodeRow(RouteNodeDto routeNode,
                                                          List<PlannedOrderItemDto> routeNodeItems,
                                                          ExternalDescriptionsMatchingHelper matchingHelper) {

        return ForecastsProcessingRowItem.builder()
                .name(matchingHelper.getDescription(routeNode,
                                RouteNodeDto::getCode,
                                ExternalEncodingDictionaryDocumentType.ROUTE_NODE)
                        .orElseGet(routeNode::getName))
                .type(ForecastsProcessingRowType.DEPARTURE_POINT)
                .amounts(buildAmountsMap(calculateMonthlyAmounts(routeNodeItems)))
                .amount(getTotalAmount(routeNodeItems))
                .build();
    }

    private void processRouteNodeItems(List<PlannedOrderItemDto> routeNodeItems,
                                       SettingDto setting,
                                       List<ForecastsProcessingRowItem> result,
                                       ExternalDescriptionsMatchingHelper matchingHelper) {

        Map<SalesPlaceDto, List<PlannedOrderItemDto>> itemsBySalesPlace = routeNodeItems.stream()
                .collect(Collectors.groupingBy(PlannedOrderItemDto::getSalesPlace));

        setting.getGroupedSalesPlaces().stream()
                .sorted(Comparator.comparing(SettingSalesPlaceDto::getSortNumber))
                .forEach(settingSalesPlace -> {
                    List<PlannedOrderItemDto> salesPlaceItems =
                            itemsBySalesPlace.getOrDefault(settingSalesPlace.getSalesPlace(), Collections.emptyList())
                                    .stream()
                                    .filter(item -> item.getProducer().equals(
                                            settingSalesPlace.getProducerRouteNode().getProducer()))
                                    .filter(item -> Objects.equals(item.getDeparturePoint(),
                                            settingSalesPlace.getProducerRouteNode().getDeparturePoint()))
                                    .toList();

                    salesPlaceItems.forEach(item -> {
                        if (item.getSalesPlace() != null) {
                            result.add(ForecastsProcessingRowItem.builder()
                                    .name(matchingHelper.getDescription(settingSalesPlace.getSalesPlace(),
                                                    SalesPlaceDto::getCode,
                                                    ExternalEncodingDictionaryDocumentType.SALES_PLACE)
                                            .orElseGet(() -> settingSalesPlace.getSalesPlace().getFullName()))
                                    .amounts(buildAmountsMap(item.getAmounts()))
                                    .amount(item.getAmount())
                                    .type(ForecastsProcessingRowType.SALES_PLACE)
                                    .build());
                        }
                    });
                });
    }

    private void addSummaryRows(List<PlannedOrderItemDto> orderItems,
                                List<ForecastsProcessingRowItem> result,
                                PlanningPeriodType type,
                                ExternalDescriptionsMatchingHelper matchingHelper) {

        if (CollectionUtils.isEmpty(orderItems)) {
            return;
        }
        // Добавляем заголовок итогов
        result.add(ForecastsProcessingRowItem.builder()
                .name(forecastsProcessingBundle.getString(ForecastsProcessingRowType.SUMMARY_HEADER.getBundleKey()))
                .type(ForecastsProcessingRowType.SUMMARY_HEADER)
                .build());

        addTotalRows(orderItems, result, matchingHelper);
    }

    private void addTotalRows(List<PlannedOrderItemDto> orderItems,
                              List<ForecastsProcessingRowItem> result,
                              ExternalDescriptionsMatchingHelper matchingHelper) {

        List<PlannedOrderItemDto> nonThirdPartItems = orderItems.stream()
                .filter(item -> item.getType() != ItemType.THIRD_PARTY_RESOURCE)
                .toList();

        result.add(createTotalRow(ForecastsProcessingRowType.TOTAL_SUPPLIES, nonThirdPartItems));

        EnumMap<SalesPlaceDirection, List<PlannedOrderItemDto>> itemsByDirection = orderItems.stream()
                .filter(i -> i.getDirection() != null)
                .collect(Collectors.groupingBy(
                        PlannedOrderItemDto::getDirection,
                        () -> new EnumMap<>(SalesPlaceDirection.class),
                        Collectors.toList()
                ));

        getSortedDirectionalTypes().forEach(type -> {
            List<PlannedOrderItemDto> items = itemsByDirection.get(type.getSalesPlaceDirection());
            if (!CollectionUtils.isEmpty(items)) {
                processDirection(items, type, result, matchingHelper);
            }
        });
    }

    private void processDirection(List<PlannedOrderItemDto> directionItems,
                                  ForecastsProcessingRowType totalType,
                                  List<ForecastsProcessingRowItem> result,
                                  ExternalDescriptionsMatchingHelper matchingHelper) {

        if (totalType == ForecastsProcessingRowType.TOTAL_RUSSIAN_REFINERIES) {
            List<PlannedOrderItemDto> nonThirdPartyItems = directionItems.stream()
                    .filter(item -> item.getType() != ItemType.THIRD_PARTY_RESOURCE)
                    .toList();

            result.add(createTotalRow(totalType, nonThirdPartyItems));
            addRussianRefineriesDetails(directionItems, result, matchingHelper);
        } else {
            result.add(createTotalRow(totalType, directionItems));
            addSalesPlacesForDirection(directionItems, result, matchingHelper);
        }
    }

    private void addRussianRefineriesDetails(List<PlannedOrderItemDto> russianItems,
                                             List<ForecastsProcessingRowItem> result,
                                             ExternalDescriptionsMatchingHelper matchingHelper) {

        russianItems.stream()
                .collect(Collectors.groupingBy(
                        PlannedOrderItemDto::getSalesPlace,
                        () -> new TreeMap<>(createSalesPlaceComparator(matchingHelper)),
                        Collectors.toList()))
                .forEach((salesPlace, items) -> {
                    List<PlannedOrderItemDto> nonThirdPartyItems = items.stream()
                            .filter(item -> item.getType() != ItemType.THIRD_PARTY_RESOURCE)
                            .toList();

                    result.add(createSalesPlaceRow(salesPlace, nonThirdPartyItems, matchingHelper));

                    boolean containsThirdPartyResource = items.stream()
                            .anyMatch(i -> i.getType() == ItemType.THIRD_PARTY_RESOURCE);
                    if (containsThirdPartyResource) {
                        addTotalWithThirdPartyResources(salesPlace, items, result, matchingHelper);
                    }
                });
    }

    private Comparator<SalesPlaceDto> createSalesPlaceComparator(ExternalDescriptionsMatchingHelper matchingHelper) {
        return (salesPlace1, salesPlace2) -> {
            boolean isNpz1 = extractField(salesPlace1.getSubConsignee(), c -> c.hasRole(Role.NPZ), false);
            boolean isNpz2 = extractField(salesPlace2.getSubConsignee(), c -> c.hasRole(Role.NPZ), false);

            if (isNpz1 != isNpz2) {
                return isNpz1 ? -1 : 1;
            }

            String desc1 = matchingHelper.getDescription(salesPlace1,
                            SalesPlaceDto::getCode,
                            ExternalEncodingDictionaryDocumentType.SALES_PLACE)
                    .orElseGet(salesPlace1::getFullName);

            String desc2 = matchingHelper.getDescription(salesPlace2,
                            SalesPlaceDto::getCode,
                            ExternalEncodingDictionaryDocumentType.SALES_PLACE)
                    .orElseGet(salesPlace2::getFullName);

            return desc1.compareToIgnoreCase(desc2);
        };
    }

    private void addSalesPlacesForDirection(List<PlannedOrderItemDto> directionItems,
                                            List<ForecastsProcessingRowItem> result,
                                            ExternalDescriptionsMatchingHelper matchingHelper) {

        directionItems.stream()
                .collect(Collectors.groupingBy(PlannedOrderItemDto::getSalesPlace))
                .entrySet().stream()
                .sorted(Comparator.comparing(entry -> matchingHelper.getDescription(entry.getKey(),
                                SalesPlaceDto::getCode,
                                ExternalEncodingDictionaryDocumentType.SALES_PLACE)
                        .orElseGet(() -> entry.getKey().getFullName())))
                .forEach(entry -> result.add(createSalesPlaceRow(entry.getKey(), entry.getValue(), matchingHelper)));
    }

    private ForecastsProcessingRowItem createSalesPlaceRow(SalesPlaceDto salesPlace,
                                                           List<PlannedOrderItemDto> items,
                                                           ExternalDescriptionsMatchingHelper matchingHelper) {

        return ForecastsProcessingRowItem.builder()
                .name(matchingHelper.getDescription(salesPlace,
                                SalesPlaceDto::getCode,
                                ExternalEncodingDictionaryDocumentType.SALES_PLACE)
                        .orElseGet(salesPlace::getFullName))
                .amounts(buildAmountsMap(calculateMonthlyAmounts(items)))
                .amount(getTotalAmount(items))
                .type(ForecastsProcessingRowType.SALES_PLACE)
                .build();
    }

    private void addTotalWithThirdPartyResources(SalesPlaceDto salesPlace,
                                                 List<PlannedOrderItemDto> items,
                                                 List<ForecastsProcessingRowItem> result,
                                                 ExternalDescriptionsMatchingHelper matchingHelper) {

        result.add(ForecastsProcessingRowItem.builder()
                .name(StringUtils.join(" ", matchingHelper.getDescription(salesPlace,
                                SalesPlaceDto::getCode,
                                ExternalEncodingDictionaryDocumentType.SALES_PLACE)
                        .orElseGet(salesPlace::getFullName), forecastsProcessingBundle.getString(
                                ForecastsProcessingRowType.SALES_AREA_TOTAL.getBundleKey())))
                .amounts(buildAmountsMap(calculateMonthlyAmounts(items)))
                .amount(getTotalAmount(items))
                .type(ForecastsProcessingRowType.SALES_AREA_TOTAL)
                .build());
    }

    private ForecastsProcessingRowItem createTotalRow(ForecastsProcessingRowType type,
                                                      List<PlannedOrderItemDto> items) {

        return ForecastsProcessingRowItem.builder()
                .name(forecastsProcessingBundle.getString(type.getBundleKey()))
                .type(type)
                .amounts(buildAmountsMap(calculateMonthlyAmounts(items)))
                .amount(getTotalAmount(items))
                .build();
    }

    private BigDecimal getTotalAmount(List<PlannedOrderItemDto> items) {
        return items.stream()
                .flatMap(item -> item.getAmounts().stream())
                .map(PartitionAmountDto::getAmount)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private Map<YearMonth, BigDecimal> buildAmountsMap(List<PartitionAmountDto> amounts) {
        return amounts.stream()
                .filter(Objects::nonNull)
                .collect(Collectors.toMap(PartitionAmountDto::getPartitionStart, PartitionAmountDto::getAmount));
    }

    private List<PartitionAmountDto> calculateMonthlyAmounts(List<PlannedOrderItemDto> items) {
        return items.stream()
                .flatMap(item -> item.getAmounts().stream())
                .filter(partitionAmount -> partitionAmount.getAmount() != null)
                .collect(Collectors.groupingBy(
                        PartitionAmountDto::getPartitionStart,
                        LinkedHashMap::new,
                        Collectors.reducing(BigDecimal.ZERO, PartitionAmountDto::getAmount, BigDecimal::add)))
                .entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .map(entry -> PartitionAmountDto.builder()
                        .partitionStart(entry.getKey())
                        .amount(entry.getValue())
                        .build())
                .collect(Collectors.toList());
    }
}
