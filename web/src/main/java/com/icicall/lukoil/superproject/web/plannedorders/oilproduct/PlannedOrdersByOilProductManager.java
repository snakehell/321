package com.icicall.lukoil.superproject.web.plannedorders.oilproduct;

import com.icicall.ideal.portal.spring.core.user.User;
import com.icicall.ideal.portal.spring.web.account.workplacesettings.WorkplaceSettingsHolder;
import com.icicall.ideal.portal.spring.web.user.AccessLevels;
import com.icicall.lukoil.superproject.application.cargoflows.CargoFlowService;
import com.icicall.lukoil.superproject.application.counterparties.CounterpartyService;
import com.icicall.lukoil.superproject.application.externalencodingdictionaries.ExternalEncodingDictionaryService;
import com.icicall.lukoil.superproject.application.plannedorders.PlannedOrderService;
import com.icicall.lukoil.superproject.common.externalencoding.ExternalDescriptionsMatchingHelper;
import com.icicall.lukoil.superproject.common.web.cargoflows.CargoFlowDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.externalencodingdictionaries.ExternalEncodingDictionaryDocumentType;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeDto;
import com.icicall.lukoil.superproject.common.web.plannedorders.CargoFlowsForDestinationPointsMatchingParam;
import com.icicall.lukoil.superproject.common.web.plannedorders.ItemType;
import com.icicall.lukoil.superproject.common.web.plannedorders.OrderItemData;
import com.icicall.lukoil.superproject.common.web.plannedorders.PlannedOrderItemDto;
import com.icicall.lukoil.superproject.common.web.plannedorders.ProducerRouteNodeDto;
import com.icicall.lukoil.superproject.common.web.plannedorders.SettingDto;
import com.icicall.lukoil.superproject.common.web.plannedorders.SettingSalesPlaceDto;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import com.icicall.lukoil.superproject.common.web.salesplaces.SalesPlaceDto;
import com.icicall.lukoil.superproject.web.downloadreports.plannedorders.PlannedOrderExcelExporter;
import com.icicall.lukoil.superproject.web.downloadreports.plannedorders.PlannedOrderOilProductPrintedFormMapper;
import com.icicall.lukoil.superproject.web.downloadreports.plannedorders.PlannedOrderOilProductPrintedFormValuesHolder;
import com.icicall.lukoil.superproject.web.plannedorders.PlannedOrderCopyStrategy;
import com.icicall.lukoil.superproject.web.plannedorders.PlannedOrdersManager;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import javax.faces.view.ViewScoped;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static com.icicall.lukoil.superproject.common.web.externalencodingdictionaries.ExternalEncodingDictionaryBelonging.TN;
import static com.icicall.lukoil.superproject.common.web.externalencodingdictionaries.ExternalEncodingDictionaryDocumentType.PRODUCT;
import static com.icicall.lukoil.superproject.common.web.externalencodingdictionaries.ExternalEncodingDictionaryDocumentType.ROUTE_NODE;
import static com.icicall.lukoil.superproject.common.web.externalencodingdictionaries.ExternalEncodingDictionaryDocumentType.SALES_PLACE;
import static com.icicall.lukoil.superproject.common.web.plannedorders.ItemType.ACCEPTANCE_OGL;
import static com.icicall.lukoil.superproject.common.web.plannedorders.ItemType.DELIVERY;
import static com.icicall.lukoil.superproject.common.web.plannedorders.ItemType.MOBILE_LEFTOVERS;
import static com.icicall.lukoil.superproject.common.web.plannedorders.ItemType.START_OF_THE_PERIOD_REMAINS;
import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractField;
import static com.icicall.lukoil.superproject.web.plannedorders.PlannedOrderUtils.showMessages;
import static java.util.Comparator.naturalOrder;
import static java.util.Comparator.nullsLast;

@Component
@ViewScoped
@FieldDefaults(level = AccessLevel.PRIVATE)
public class PlannedOrdersByOilProductManager extends PlannedOrdersManager {

    final PlannedOrderOilProductPrintedFormMapper printedFormMapper;

    @Getter
    List<PlannedOrderByOilProductReportDto> reports = new ArrayList<>();

    public PlannedOrdersByOilProductManager(ResourceBundle messagesBundle,
                                            PlannedOrderService plannedOrderService,
                                            ResourceBundle applicationBundle,
                                            CounterpartyService counterpartyService,
                                            PlannedOrderCopyStrategy plannedOrderCopyStrategy,
                                            ExternalEncodingDictionaryService externalEncodingDictionaryService,
                                            PlannedOrderOilProductPrintedFormMapper printedFormMapper,
                                            PlannedOrderExcelExporter excelExporter,
                                            AccessLevels accessLevels,
                                            Filters filters,
                                            CargoFlowService cargoFlowService,
                                            ResourceBundle plannedOrdersBundle) {
        super(counterpartyService,
                cargoFlowService,
                messagesBundle,
                applicationBundle,
                plannedOrdersBundle,
                plannedOrderCopyStrategy,
                plannedOrderService,
                externalEncodingDictionaryService,
                excelExporter,
                accessLevels,
                filters);
        this.printedFormMapper = printedFormMapper;
    }

    @Override
    protected void clearCache() {
        reports.clear();
        cargoFlows.clear();
    }

    @Override
    protected void initiateMainTable() {
        reports.clear();

        fillCargoFlows();
        initiateReports();
        sortReports();
    }

    @Override
    public void initiateMainTableAfterEdit() {
        updateReports();
        fillCargoFlows();
        removeUnselectedProducts();
        removeUnselectedSalesPlaces();
        sortReports();
    }

    @Override
    protected List<String> getColumnsClassesForKeyboardNavigation() {
        return Arrays.asList(
                "start-of-the-period-remains-amount",
                "mobile-leftovers-amount",
                "acceptance-ogl-amount",
                "delivery-amount"
        );
    }

    @Override
    protected void updateReports() {
        List<PlannedOrderItemDto> existingItems = new ArrayList<>();

        for (var setting : chosenPlannedOrder.getSettings()) {
            updateReport(existingItems, setting);
        }
    }

    @Override
    protected boolean isItemDisabled(PlannedOrderItemDto item) {
        return !existsInCargoFlows(item)
                && cargoFlows.stream()
                    .noneMatch(c -> c.hasProductMatching(p -> Objects.equals(p, item.getProduct())));
    }

    private void updateReport(List<PlannedOrderItemDto> existingItems,
                              SettingDto setting) {
        Optional<PlannedOrderByOilProductReportDto> existingReport = reports.stream()
                .filter(r -> Objects.equals(r.getProduct(), setting.getProduct()))
                .findFirst();

        if (existingReport.isPresent()) {
            updateExistingReport(setting, existingReport.get());
        } else {
            val report = buildReportDto(existingItems, setting);
            if (!CollectionUtils.isEmpty(report.getRows())) {
                reports.add(report);
            }
        }
    }

    private void updateExistingReport(SettingDto setting, PlannedOrderByOilProductReportDto existingReport) {
        val reports = existingReport.getRows();
        existingReport.setSortNumber(setting.getSortNumber());

        for (val producerRouteNode : setting.getProducerRouteNodes()) {
            producerRouteNode.getGroupedSalesPlaces()
                    .forEach(salesPlace -> {
                        val reportExists = reports.stream()
                                .anyMatch(r -> Objects.equals(producerRouteNode, r.getProducerRouteNode())
                                        && Objects.equals(salesPlace, r.getDestinationPoint()));
                        if (!reportExists) {
                            reports.add(buildRow(Collections.emptyList(), salesPlace, setting));
                        }
                    });
        }
    }

    private void removeUnselectedProducts() {
        reports.removeIf(r -> isNotContainedInSettings(r.getProduct()));
    }

    private void removeUnselectedSalesPlaces() {
        reports.forEach(report -> report.getRows()
                .removeIf(r -> isNotContainedInSettings(
                        report.getProduct(),
                        r.getDestinationPoint(),
                        r.getProducerRouteNode())));
    }

    private boolean isNotContainedInSettings(MaterialTechnicalResourceNodeDto product) {
        return chosenPlannedOrder.getSettings()
                .stream()
                .filter(s -> Objects.equals(s.getProduct(), product))
                .map(SettingDto::getGroupedSalesPlaces)
                .flatMap(Collection::stream)
                .noneMatch(SettingSalesPlaceDto::isSelected);
    }

    private boolean isNotContainedInSettings(MaterialTechnicalResourceNodeDto product,
                                             SettingSalesPlaceDto salesPlace,
                                             ProducerRouteNodeDto producerRouteNode) {
        return chosenPlannedOrder.getSettings()
                .stream()
                .filter(s -> Objects.equals(s.getProduct(), product))
                .map(SettingDto::getGroupedSalesPlaces)
                .flatMap(Collection::stream)
                .filter(s -> Objects.equals(salesPlace, s))
                .filter(SettingSalesPlaceDto::isSelected)
                .noneMatch(s -> Objects.equals(producerRouteNode, s.getProducerRouteNode()));
    }

    private void initiateReports() {
        fillExistingItemsWithPreviousValues();
        extractReports(List.copyOf(chosenPlannedOrder.getPlannedOrderItems()));

        chosenPlannedOrder.setInitiated(true);
    }

    private void fillExistingItemsWithPreviousValues() {
        chosenPlannedOrder.getPlannedOrderItems()
                .forEach(item -> {
                    item.setPreviousItem(getPreviousItem(item));
                    item.setDisabled(isItemDisabled(item));
                });
    }

    private void extractReports(List<PlannedOrderItemDto> existingReports) {
        chosenPlannedOrder.getSettings()
                .forEach(setting -> {
                    val report = buildReportDto(existingReports, setting);

                    if (!CollectionUtils.isEmpty(report.getRows())) {
                        reports.add(report);
                    }
                });
    }

    private PlannedOrderByOilProductReportDto buildReportDto(List<PlannedOrderItemDto> existingReports,
                                                             SettingDto setting) {
        val reportBuilder = PlannedOrderByOilProductReportDto.builder();

        reportBuilder.product(setting.getProduct());
        reportBuilder.sortNumber(setting.getSortNumber());
        reportBuilder.rows(buildRows(existingReports, setting));

        return reportBuilder.build();
    }

    private List<PlannedOrderByOilProductReportDto.Row> buildRows(List<PlannedOrderItemDto> existingReports,
                                                                  SettingDto setting) {

        return setting.getGroupedSalesPlaces()
                .stream()
                .map(salesPlace -> buildRow(existingReports, salesPlace, setting))
                .collect(Collectors.toList());
    }

    private PlannedOrderByOilProductReportDto.Row buildRow(List<PlannedOrderItemDto> existingReports,
                                                           SettingSalesPlaceDto salesPlace,
                                                           SettingDto setting) {
        val newReportBuilder = PlannedOrderByOilProductReportDto.Row.builder()
                .producerRouteNode(salesPlace.getProducerRouteNode());

        newReportBuilder.destinationPoint(salesPlace);
        newReportBuilder.acceptanceOgl(
                getReportItem(existingReports,
                        salesPlace,
                        setting.getProduct(),
                        ACCEPTANCE_OGL,
                        p -> p.getType() ==  ACCEPTANCE_OGL));
        newReportBuilder.mobileLeftovers(buildMobileLeftovers(existingReports, salesPlace, setting.getProduct()));
        newReportBuilder.startOfThePeriodRemains(buildStartOfThePeriodRemains(
                existingReports, salesPlace, setting.getProduct()));
        newReportBuilder.delivery(
                getReportItem(existingReports,
                        salesPlace,
                        setting.getProduct(),
                        DELIVERY,
                        p -> p.getType() ==  DELIVERY));

        return newReportBuilder.build();
    }

    private PlannedOrderItemDto buildStartOfThePeriodRemains(List<PlannedOrderItemDto> existingReports,
                                                             SettingSalesPlaceDto salesPlace,
                                                             MaterialTechnicalResourceNodeDto product) {
        return findReportItem(existingReports, salesPlace, product, p -> p.getType() == START_OF_THE_PERIOD_REMAINS)
                .orElseGet(() -> {
                    BigDecimal amount = chosenPlannedOrder.getId() == null && chosenPlannedOrder.isFirstVersion()
                            ? getStartOfThePeriodInitialAmount(product, salesPlace)
                            : null;

                    return buildItem(START_OF_THE_PERIOD_REMAINS, amount, product, salesPlace);
                });
    }

    private PlannedOrderItemDto buildMobileLeftovers(List<PlannedOrderItemDto> existingReports,
                                                     SettingSalesPlaceDto salesPlace,
                                                     MaterialTechnicalResourceNodeDto product) {
        return findReportItem(existingReports, salesPlace, product, p -> p.getType() == MOBILE_LEFTOVERS)
                .orElseGet(() -> {
                    BigDecimal amount = chosenPlannedOrder.getId() == null && chosenPlannedOrder.isFirstVersion()
                            ? getMobileLeftoversInitialAmount(salesPlace, product)
                            : null;

                    return buildItem(MOBILE_LEFTOVERS, amount, product, salesPlace);
                });
    }

    private BigDecimal getMobileLeftoversInitialAmount(SettingSalesPlaceDto salesPlace,
                                                       MaterialTechnicalResourceNodeDto product) {
        return Optional.ofNullable(lastPeriodPlannedOrder)
                .flatMap(po -> findReportItem(
                            List.copyOf(po.getPlannedOrderItems()),
                            salesPlace, product,
                            p -> p.getType() ==  MOBILE_LEFTOVERS))
                .map(PlannedOrderItemDto::getAmount)
                .orElse(null);
    }

    private PlannedOrderItemDto getReportItem(List<PlannedOrderItemDto> existingReports,
                                              SettingSalesPlaceDto salesPlace,
                                              MaterialTechnicalResourceNodeDto product,
                                              ItemType type,
                                              Predicate<PlannedOrderItemDto> filter) {
        return findReportItem(existingReports, salesPlace, product, filter)
                .orElseGet(() -> buildItem(type, product, salesPlace));
    }

    private Optional<PlannedOrderItemDto> findReportItem(List<PlannedOrderItemDto> existingReports,
                                                         SettingSalesPlaceDto salesPlace,
                                                         MaterialTechnicalResourceNodeDto product,
                                                         Predicate<PlannedOrderItemDto> reportTypeFilter) {
        return existingReports.stream()
                .filter(report -> Objects.equals(report.getProduct(), product))
                .filter(r -> Objects.equals(
                            r.getDeparturePoint(), salesPlace.getProducerRouteNode().getDeparturePoint())
                        && Objects.equals(r.getProducer(), salesPlace.getProducerRouteNode().getProducer())
                        && Objects.equals(r.getSalesPlace(), salesPlace.getSalesPlace()))
                .filter(reportTypeFilter)
                .findFirst();
    }

    private BigDecimal getStartOfThePeriodInitialAmount(MaterialTechnicalResourceNodeDto product,
                                                        SettingSalesPlaceDto salesPlace) {
        if (lastPeriodPlannedOrder == null) {
            return null;
        }

        val existingReports = lastPeriodPlannedOrder.getPlannedOrderItems();

        boolean exists = getSuitableReports(existingReports, product, salesPlace)
                .findFirst()
                .isPresent();

        if (!exists) {
            return null;
        }

        val startOfThePeriodRemainsAmount = getRowAmount(
                existingReports, product, salesPlace, r -> r.getType() == START_OF_THE_PERIOD_REMAINS);
        val acceptanceOglAmount = getRowAmount(
                existingReports, product, salesPlace, r -> r.getType() == ACCEPTANCE_OGL);
        val deliveryAmount = getRowAmount(existingReports, product, salesPlace, r -> r.getType() == DELIVERY);

        return startOfThePeriodRemainsAmount
                .add(acceptanceOglAmount)
                .subtract(deliveryAmount);
    }

    private BigDecimal getRowAmount(List<PlannedOrderItemDto> existingReports,
                                    MaterialTechnicalResourceNodeDto product,
                                    SettingSalesPlaceDto salesPlace,
                                    Predicate<PlannedOrderItemDto> amountTypeFilter) {
        return getSuitableReports(existingReports, product, salesPlace)
                .filter(amountTypeFilter)
                .map(PlannedOrderItemDto::getAmount)
                .filter(Objects::nonNull)
                .findFirst()
                .orElse(BigDecimal.ZERO);
    }

    private Stream<PlannedOrderItemDto> getSuitableReports(List<PlannedOrderItemDto> existingReports,
                                                           MaterialTechnicalResourceNodeDto product,
                                                           SettingSalesPlaceDto salesPlace) {
        return existingReports.stream()
                .filter(report -> Objects.equals(report.getProduct(), product))
                .filter(r -> Objects.equals(
                        r.getDeparturePoint(), salesPlace.getProducerRouteNode().getDeparturePoint())
                        && Objects.equals(r.getProducer(), salesPlace.getProducerRouteNode().getProducer())
                        && Objects.equals(r.getSalesPlace(), salesPlace.getSalesPlace()));
    }

    private PlannedOrderItemDto buildItem(ItemType type,
                                          BigDecimal amount,
                                          MaterialTechnicalResourceNodeDto product,
                                          SettingSalesPlaceDto salesPlace) {
        val item = PlannedOrderItemDto.builder()
                .producer(salesPlace.getProducerRouteNode().getProducer())
                .departurePoint(salesPlace.getProducerRouteNode().getDeparturePoint())
                .type(type)
                .salesPlace(salesPlace.getSalesPlace())
                .product(product)
                .amount(amount)
                .build();

        item.setPreviousItem(getPreviousItem(item));
        item.setDisabled(isItemDisabled(item));

        return item;
    }

    private PlannedOrderItemDto buildItem(ItemType type,
                                          MaterialTechnicalResourceNodeDto product,
                                          SettingSalesPlaceDto salesPlace) {
        return buildItem(type, null, product, salesPlace);
    }

    @Override
    protected OrderItemData buildPreviousItem(PlannedOrderItemDto p) {
        return OrderItemData.builder()
                .amount(p.getAmount())
                .build();
    }

    @Override
    protected boolean isRequiredAmountType(PlannedOrderItemDto item) {
        return item.getType() == DELIVERY
                || item.getType() == START_OF_THE_PERIOD_REMAINS
                || item.getType() == MOBILE_LEFTOVERS
                || item.getType() == ACCEPTANCE_OGL;
    }

    @Override
    protected String resolveItemTypeBundleKey(PlannedOrderItemDto item) {
        return switch (item.getType()) {
            case DELIVERY -> "delivery";
            case START_OF_THE_PERIOD_REMAINS -> "startOfThePeriodRemainsOilProduct";
            case MOBILE_LEFTOVERS -> "mobileLeftovers";
            case ACCEPTANCE_OGL -> "acceptanceOgl";
            default -> "";
        };
    }

    @Override
    protected String getEmptyAmountValidationMessage() {
        return messagesBundle.getString("allItemsAmountShouldBeFilled");
    }

    @Override
    public void prepareReport() {
        Set<MaterialTechnicalResourceNodeDto> products = reports.stream()
                .map(PlannedOrderByOilProductReportDto::getProduct)
                .collect(Collectors.toSet());

        Set<SalesPlaceDto> salesPlaces = reports.stream()
                .map(PlannedOrderByOilProductReportDto::getRows)
                .flatMap(Collection::stream)
                .map(PlannedOrderByOilProductReportDto.Row::getDestinationPoint)
                .map(SettingSalesPlaceDto::getSalesPlace)
                .collect(Collectors.toCollection(HashSet::new));

        Set<RouteNodeDto> destinationPoints = new HashSet<>();
        Set<CargoFlowDto> oneMatchDestinationPointCargoFlows = new HashSet<>();
        Map<SalesPlaceDto, RouteNodeDto> destinationPointsMap = new HashMap<>();
        List<CargoFlowsForDestinationPointsMatchingParam> params = reports.stream()
                .map(PlannedOrderByOilProductReportDto::getRows)
                .flatMap(Collection::stream)
                .map(r -> CargoFlowsForDestinationPointsMatchingParam.builder()
                        .producerId(r.getProducerRouteNode().getProducer().getId())
                        .departurePointId(r.getProducerRouteNode().getDeparturePoint().getId())
                        .salesPlaceId(r.getDestinationPoint().getSalesPlace().getId())
                        .build())
                .toList();

        Collection<CargoFlowDto> cargoFlows = plannedOrderService.getCargoFlowsForDestinationPointsMatching(params);

        reports.stream()
                .map(PlannedOrderByOilProductReportDto::getRows)
                .flatMap(Collection::stream)
                .forEach(r -> {
                    List<CargoFlowDto> cargoFlowCandidates = cargoFlows.stream()
                            .filter(c -> c.getSalesPlace().equals(r.getDestinationPoint().getSalesPlace()))
                            .filter(c -> c.getProducer().equals(r.getProducerRouteNode().getProducer()))
                            .filter(c -> c.getDeparturePoint().equals(r.getProducerRouteNode().getDeparturePoint()))
                            .toList();

                    List<RouteNodeDto> destinationPointCandidates = cargoFlowCandidates.stream()
                            .map(CargoFlowDto::getDestinationPoint)
                            .distinct()
                            .toList();

                    if (destinationPointCandidates.size() == 1) {
                        destinationPoints.addAll(destinationPointCandidates);
                        oneMatchDestinationPointCargoFlows.addAll(cargoFlowCandidates);
                        destinationPointsMap.put(
                                r.getDestinationPoint().getSalesPlace(), destinationPointCandidates.get(0));
                    }
                });

        Set<RouteNodeDto> departurePoints = reports.stream()
                .map(PlannedOrderByOilProductReportDto::getRows)
                .flatMap(Collection::stream)
                .map(PlannedOrderByOilProductReportDto.Row::getProducerRouteNode)
                .map(ProducerRouteNodeDto::getDeparturePoint)
                .collect(Collectors.toSet());

        Map<ExternalEncodingDictionaryDocumentType, Set<String>> codesByType =
                new EnumMap<>(ExternalEncodingDictionaryDocumentType.class);

        codesByType.put(PRODUCT,
                products.stream()
                        .map(MaterialTechnicalResourceNodeDto::getCode)
                        .collect(Collectors.toSet()));

        codesByType.put(ROUTE_NODE,
                Stream.of(destinationPoints, departurePoints)
                        .flatMap(Collection::stream)
                        .map(RouteNodeDto::getCode)
                        .collect(Collectors.toSet()));

        codesByType.put(SALES_PLACE,
                salesPlaces.stream()
                        .map(SalesPlaceDto::getCode)
                        .collect(Collectors.toSet()));

        val descriptions = externalEncodingDictionaryService.buildExternalDescriptions(codesByType, TN);
        val matchingHelper = new ExternalDescriptionsMatchingHelper(descriptions);

        matchingHelper.handleMappingConflicts(
                products,
                MaterialTechnicalResourceNodeDto::getCode,
                MaterialTechnicalResourceNodeDto::getName,
                PRODUCT,
                noMatches -> showMessages(noMatches, messagesBundle, "productsWithoutExternalEncoding"),
                multiples -> showMessages(multiples, messagesBundle, "productsWithMultipleExternalEncoding"));

        matchingHelper.handleMappingConflicts(
                departurePoints,
                RouteNodeDto::getCode,
                RouteNodeDto::getName,
                ROUTE_NODE,
                noMatches -> showMessages(noMatches, messagesBundle, "departurePointsWithoutExternalEncoding"),
                multiples -> showMessages(multiples, messagesBundle,  "departurePointsWithMultipleExternalEncoding"));

        matchingHelper.handleMappingConflicts(
                destinationPoints,
                RouteNodeDto::getCode,
                RouteNodeDto::getName,
                ROUTE_NODE,
                noMatches -> showMessages(noMatches, messagesBundle, "destinationPointsWithoutExternalEncoding"),
                multiples -> showMessages(multiples, messagesBundle, "destinationPointsWithMultipleExternalEncoding"));

        Set<RouteNodeDto> oneMatchDestinationPoints = destinationPoints.stream()
                .filter(d -> matchingHelper.getDescription(d, RouteNodeDto::getCode, ROUTE_NODE).isPresent())
                .collect(Collectors.toSet());

        salesPlaces.removeIf(s -> oneMatchDestinationPointCargoFlows.stream()
                .anyMatch(c -> c.getSalesPlace().equals(s)
                        && oneMatchDestinationPoints.contains(c.getDestinationPoint())));

        matchingHelper.handleMappingConflicts(
                salesPlaces,
                SalesPlaceDto::getCode,
                SalesPlaceDto::getName,
                SALES_PLACE,
                noMatches -> showMessages(noMatches, messagesBundle, "salesPlacesWithoutExternalEncoding"),
                multiples -> showMessages(multiples, messagesBundle, "salesPlacesWithMultipleExternalEncoding"));

        printedForm = printedFormMapper.mapToPrintedForm(PlannedOrderOilProductPrintedFormValuesHolder.of(
                chosenPlannedOrder, reports, matchingHelper, destinationPointsMap));
        clickHiddenDownloadButton();
    }

    @Override
    protected void fillItemsData() {
        List<PlannedOrderItemDto> items = new ArrayList<>();

        reports.stream()
                .flatMap(r -> r.getRows().stream())
                .forEach(report -> {
                    addItems(items, report, PlannedOrderByOilProductReportDto.Row::getStartOfThePeriodRemains);
                    addItems(items, report, PlannedOrderByOilProductReportDto.Row::getMobileLeftovers);
                    addItems(items, report, PlannedOrderByOilProductReportDto.Row::getAcceptanceOgl);
                    addItems(items, report, PlannedOrderByOilProductReportDto.Row::getDelivery);
                });

        chosenPlannedOrder.setPlannedOrderItems(items);
    }

    private void addItems(List<PlannedOrderItemDto> items,
                          PlannedOrderByOilProductReportDto.Row row,
                          Function<PlannedOrderByOilProductReportDto.Row, PlannedOrderItemDto> amountGetter) {
        Optional.ofNullable(amountGetter.apply(row))
                .ifPresent(i -> {
                    i.setAmount(extractField(i, PlannedOrderItemDto::getAmount));
                    items.add(i);
                });
    }

    public BigDecimal getStartOfThePeriodRemains() {
        return getSum(
                null,
                null,
                r -> extractField(r.getStartOfThePeriodRemains(), PlannedOrderItemDto::getAmount));
    }

    public BigDecimal getMobileLeftovers() {
        return getSum(
                null,
                null,
                r -> extractField(r.getMobileLeftovers(), PlannedOrderItemDto::getAmount));
    }

    public BigDecimal getAcceptanceOgl() {
        return getSum(
                null,
                null,
                r -> extractField(r.getAcceptanceOgl(), PlannedOrderItemDto::getAmount));
    }

    public BigDecimal getDelivery() {
        return getSum(
                null,
                null,
                r -> extractField(r.getDelivery(), PlannedOrderItemDto::getAmount));
    }

    public BigDecimal getMobileLeftoverUsage() {
        return getSum(
                null,
                null,
                PlannedOrderByOilProductReportDto.Row::getMobileLeftoversUsage);
    }

    public BigDecimal getEndOfThePeriodRemains() {
        return getSum(
                null,
                null,
                PlannedOrderByOilProductReportDto.Row::getEndOfThePeriodRemains);
    }

    public BigDecimal getStartOfThePeriodRemainsByProduct(PlannedOrderByOilProductReportDto report) {
        return getSum(
                report.getProduct(),
                null,
                r -> extractField(r.getStartOfThePeriodRemains(), PlannedOrderItemDto::getAmount));
    }

    public BigDecimal getMobileLeftoversByProduct(PlannedOrderByOilProductReportDto report) {
        return getSum(
                report.getProduct(),
                null,
                r -> extractField(r.getMobileLeftovers(), PlannedOrderItemDto::getAmount));
    }

    public BigDecimal getAcceptanceOglByProduct(PlannedOrderByOilProductReportDto report) {
        return getSum(
                report.getProduct(),
                null,
                r -> extractField(r.getAcceptanceOgl(), PlannedOrderItemDto::getAmount));
    }

    public BigDecimal getDeliveryByProduct(PlannedOrderByOilProductReportDto report) {
        return getSum(
                report.getProduct(),
                null,
                r -> extractField(r.getDelivery(), PlannedOrderItemDto::getAmount));
    }

    public BigDecimal getMobileLeftoverUsageByProduct(PlannedOrderByOilProductReportDto report) {
        return getSum(
                report.getProduct(),
                null,
                PlannedOrderByOilProductReportDto.Row::getMobileLeftoversUsage);
    }

    public BigDecimal getEndOfThePeriodRemainsByProduct(PlannedOrderByOilProductReportDto report) {
        return getSum(
                report.getProduct(),
                null,
                PlannedOrderByOilProductReportDto.Row::getEndOfThePeriodRemains);
    }

    public BigDecimal getStartOfThePeriodRemainsByProducerRouteNode(PlannedOrderByOilProductReportDto report,
                                                                    ProducerRouteNodeDto producerRouteNode) {
        return getSum(
                report.getProduct(),
                producerRouteNode,
                r -> extractField(r.getStartOfThePeriodRemains(), PlannedOrderItemDto::getAmount));
    }

    public BigDecimal getMobileLeftoversByProducerRouteNode(PlannedOrderByOilProductReportDto report,
                                                            ProducerRouteNodeDto producerRouteNode) {
        return getSum(
                report.getProduct(),
                producerRouteNode,
                r -> extractField(r.getMobileLeftovers(), PlannedOrderItemDto::getAmount));
    }

    public BigDecimal getAcceptanceOglByProducerRouteNode(PlannedOrderByOilProductReportDto report,
                                                          ProducerRouteNodeDto producerRouteNode) {
        return getSum(
                report.getProduct(),
                producerRouteNode,
                r -> extractField(r.getAcceptanceOgl(), PlannedOrderItemDto::getAmount));
    }

    public BigDecimal getDeliveryByProducerRouteNode(PlannedOrderByOilProductReportDto report,
                                                     ProducerRouteNodeDto producerRouteNode) {
        return getSum(
                report.getProduct(),
                producerRouteNode,
                r -> extractField(r.getDelivery(), PlannedOrderItemDto::getAmount));
    }

    public BigDecimal getMobileLeftoverUsageByProducerRouteNode(PlannedOrderByOilProductReportDto report,
                                                                ProducerRouteNodeDto producerRouteNode) {
        return getSum(
                report.getProduct(),
                producerRouteNode,
                PlannedOrderByOilProductReportDto.Row::getMobileLeftoversUsage);
    }

    public BigDecimal getEndOfThePeriodRemainsByProducerRouteNode(PlannedOrderByOilProductReportDto report,
                                                                  ProducerRouteNodeDto producerRouteNode) {
        return getSum(
                report.getProduct(),
                producerRouteNode,
                PlannedOrderByOilProductReportDto.Row::getEndOfThePeriodRemains);
    }

    private BigDecimal getSum(MaterialTechnicalResourceNodeDto product,
                              ProducerRouteNodeDto producerRouteNode,
                              Function<PlannedOrderByOilProductReportDto.Row, BigDecimal> volumeExtractor) {

        return reports.stream()
                .filter(r -> product == null || Objects.equals(r.getProduct(), product))
                .map(PlannedOrderByOilProductReportDto::getRows)
                .flatMap(Collection::stream)
                .filter(r -> producerRouteNode == null || Objects.equals(r.getProducerRouteNode(), producerRouteNode))
                .map(volumeExtractor)
                .filter(Objects::nonNull)
                .reduce(BigDecimal::add)
                .orElse(null);
    }

    private void sortReports() {
        reports.sort(Comparator.comparing(PlannedOrderByOilProductReportDto::getSortNumber, nullsLast(naturalOrder())));

        reports.forEach(r -> r.getRows()
                    .sort(Comparator.comparing((PlannedOrderByOilProductReportDto.Row report)
                                    -> report.getProducerRouteNode().getSortNumber(), nullsLast(naturalOrder()))
                            .thenComparing(report
                                    -> report.getDestinationPoint().getSortNumber(), nullsLast(naturalOrder()))));
    }

    public BigDecimal getAcceptanceOglPreviousValue() {
        return getSum(
                null,
                null,
                r -> extractField(r.getAcceptanceOgl(), PlannedOrderItemDto::getPreviousItemAmount));
    }

    public BigDecimal getAcceptanceOglDifference() {
        return getSum(
                null,
                null,
                r -> extractField(r.getAcceptanceOgl(), PlannedOrderItemDto::getAmountDifference));
    }

    public BigDecimal getDeliveryPreviousValue() {
        return getSum(
                null,
                null,
                r -> extractField(r.getDelivery(), PlannedOrderItemDto::getPreviousItemAmount));
    }

    public BigDecimal getDeliveryDifference() {
        return getSum(
                null,
                null,
                r -> extractField(r.getDelivery(), PlannedOrderItemDto::getAmountDifference));
    }

    public BigDecimal getAcceptanceOglPreviousValueByProduct(PlannedOrderByOilProductReportDto report) {
        return getSum(
                report.getProduct(),
                null,
                r -> extractField(r.getAcceptanceOgl(), PlannedOrderItemDto::getPreviousItemAmount));
    }

    public BigDecimal getAcceptanceOglDifferenceByProduct(PlannedOrderByOilProductReportDto report) {
        return getSum(
                report.getProduct(),
                null,
                r -> extractField(r.getAcceptanceOgl(), PlannedOrderItemDto::getAmountDifference));
    }

    public BigDecimal getDeliveryPreviousValueByProduct(PlannedOrderByOilProductReportDto report) {
        return getSum(
                report.getProduct(),
                null,
                r -> extractField(r.getDelivery(), PlannedOrderItemDto::getPreviousItemAmount));
    }

    public BigDecimal getDeliveryDifferenceByProduct(PlannedOrderByOilProductReportDto report) {
        return getSum(
                report.getProduct(),
                null,
                r -> extractField(r.getDelivery(), PlannedOrderItemDto::getAmountDifference));
    }

    public BigDecimal getAcceptanceOglPreviousValueByProducerRouteNode(PlannedOrderByOilProductReportDto report,
                                                                       ProducerRouteNodeDto producerRouteNode) {
        return getSum(
                report.getProduct(),
                producerRouteNode,
                r -> extractField(r.getAcceptanceOgl(), PlannedOrderItemDto::getPreviousItemAmount));
    }

    public BigDecimal getAcceptanceOglDifferenceByProducerRouteNode(PlannedOrderByOilProductReportDto report,
                                                                    ProducerRouteNodeDto producerRouteNode) {
        return getSum(
                report.getProduct(),
                producerRouteNode,
                r -> extractField(r.getAcceptanceOgl(), PlannedOrderItemDto::getAmountDifference));
    }

    public BigDecimal getDeliveryPreviousValueByProducerRouteNode(PlannedOrderByOilProductReportDto report,
                                                                  ProducerRouteNodeDto producerRouteNode) {
        return getSum(
                report.getProduct(),
                producerRouteNode,
                r -> extractField(r.getDelivery(), PlannedOrderItemDto::getPreviousItemAmount));
    }

    public BigDecimal getDeliveryDifferenceByProducerRouteNode(PlannedOrderByOilProductReportDto report,
                                                               ProducerRouteNodeDto producerRouteNode) {
        return getSum(
                report.getProduct(),
                producerRouteNode,
                r -> extractField(r.getDelivery(), PlannedOrderItemDto::getAmountDifference));
    }

    public int getHeaderTotalColSpan() {
        return filters.isCorrection()
                ? 12
                : 8;
    }

    public int getHeaderRowSpan() {
        return filters.isCorrection()
                ? 2
                : 1;
    }

    public int getHeaderColSpan() {
        return filters.isCorrection()
                ? 3
                : 1;
    }

    @Component
    @ViewScoped
    @Getter
    @Setter
    @FieldDefaults(level = AccessLevel.PRIVATE)
    public static class Filters extends PlannedOrdersManager.Filters {

        public Filters(WorkplaceSettingsHolder workplaceSettings,
                       PlannedOrderService plannedOrderService,
                       User currentUser) {
            super(workplaceSettings, plannedOrderService, currentUser, CargoType.OIL_PRODUCT);
        }
    }
}
