package com.icicall.lukoil.superproject.web.plannedorders;

import com.icicall.ideal.idealfaces.components.datatable.ColumnModel;
import com.icicall.ideal.idealfaces.components.settingstemplates.IFilters;
import com.icicall.ideal.portal.spring.core.account.WorkplaceFilter;
import com.icicall.ideal.portal.spring.core.user.User;
import com.icicall.ideal.portal.spring.web.account.workplacesettings.WorkplaceSettingsHolder;
import com.icicall.ideal.portal.spring.web.layout.LocaleController;
import com.icicall.lukoil.superproject.application.cargoflows.CargoFlowService;
import com.icicall.lukoil.superproject.application.common.RequestResult;
import com.icicall.lukoil.superproject.application.planbatches.PlanBatchesPlanningDataQuery;
import com.icicall.lukoil.superproject.application.plannedorders.PlannedOrderService;
import com.icicall.lukoil.superproject.common.web.cargoflows.CargoFlowDto;
import com.icicall.lukoil.superproject.common.web.cargoflows.CargoFlowSearchCriteria;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeDto;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchPlanningDataDto;
import com.icicall.lukoil.superproject.common.web.plannedorders.ItemType;
import com.icicall.lukoil.superproject.common.web.plannedorders.PlannedOrderDto;
import com.icicall.lukoil.superproject.common.web.plannedorders.PlannedOrderItemDto;
import com.icicall.lukoil.superproject.common.web.plannedorders.PlannedOrderStatus;
import com.icicall.lukoil.superproject.common.web.plannedorders.PlannedOrderType;
import com.icicall.lukoil.superproject.common.web.plannedorders.PlannedOrdersSearchCriteria;
import com.icicall.lukoil.superproject.common.web.plannedorders.ProducerRouteNodeDto;
import com.icicall.lukoil.superproject.common.web.plannedorders.ProducerRouteNodeGroupKey;
import com.icicall.lukoil.superproject.common.web.plannedorders.SalesPlaceDirection;
import com.icicall.lukoil.superproject.common.web.plannedorders.SettingDto;
import com.icicall.lukoil.superproject.common.web.plannedorders.SettingSalesPlaceDto;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import com.icicall.lukoil.superproject.common.web.salesplaces.SalesPlaceDto;
import com.icicall.lukoil.superproject.web.converters.filterconverters.IntegerFilterConverter;
import com.icicall.lukoil.superproject.web.utils.FormatUtils;
import com.icicall.lukoil.superproject.web.utils.ToastAssistant;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.omnifaces.util.Faces;
import org.omnifaces.util.Messages;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import javax.faces.view.ViewScoped;
import java.io.Serializable;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.common.web.plannedorders.ItemType.DELIVERY;
import static com.icicall.lukoil.superproject.common.web.plannedorders.ItemType.MOBILE_OIL;
import static com.icicall.lukoil.superproject.common.web.plannedorders.ItemType.ORDINARY;
import static com.icicall.lukoil.superproject.common.web.plannedorders.ItemType.START_OF_THE_PERIOD_REMAINS;
import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractField;
import static java.math.BigDecimal.ZERO;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class PlannedOrdersManager implements Serializable {
    final ResourceBundle messagesBundle;

    final PlannedOrderService plannedOrderService;

    final CargoFlowService cargoFlowService;

    final LocaleController localeController;

    final User currentUser;

    final PlanBatchesPlanningDataQuery planBatchesPlanningDataQuery;

    List<CargoFlowDto> cargoFlows = new ArrayList<>();

    //// TODO: 14.01.2025 Переделать, когда будет доступны корректировки
    @Getter
    List<Integer> versions = List.of(0);

    Map<ProducerRouteNodeDto, List<PlanBatchPlanningDataDto>> planBatches = new HashMap<>();
    Map<ProducerRouteNodeDto, List<PlanBatchPlanningDataDto>> previousPlanBatches = new HashMap<>();

    @Getter
    PlannedOrderDto chosenPlannedOrder;

    PlannedOrderDto previousPlannedOrder;

    @Getter
    List<PlannedOrderReportDto> reports = new ArrayList<>();

    @Getter
    Map<SalesPlaceDirection, Set<ColumnModel>> columns = new HashMap<>();

    @Getter
    final Filters filters;

    @Getter
    boolean editMode;

    @Getter
    boolean viewIsCreated;

    public void update() {
        viewIsCreated = true;

        clearData();
        fillPreviousPlannedOrder();

        chosenPlannedOrder = plannedOrderService.find(filters.toSearchCriteria()).orElse(null);
        if (chosenPlannedOrder != null) {
            initiateMainTable();
        }

        editMode = resolveEditMode();
        filters.save();
    }

    public void onPeriodChange() {
        editMode = false;
        viewIsCreated = false;

        clearData();
    }

    public void exitWithoutSaving() {
        editMode = false;
    }

    public PlannedOrderDto editPlannedOrder() {
        fillItemsData();

        return chosenPlannedOrder;
    }

    public PlannedOrderDto createPlannedOrder() {
        update();

        chosenPlannedOrder = previousPlannedOrder == null
                ? createNewPlannedOrder()
                : copyPlannedOrder(previousPlannedOrder);

        return chosenPlannedOrder;
    }

    public boolean isPlannedOrderExists() {
        return chosenPlannedOrder != null && chosenPlannedOrder.isInitiated();
    }

    public boolean isEditable() {
        return isPlannedOrderExists()
                && !editMode
                && isLastVersionOpen();
    }

    public int getColumnAmount(SalesPlaceDirection direction) {
        int totalColumnNumber = 1;

        return columns.containsKey(direction)
                ? columns.get(direction).size() + totalColumnNumber
                : 0;
    }

    private void clearData() {
        reports.clear();
        planBatches.clear();
        previousPlanBatches.clear();
        columns.clear();
        cargoFlows.clear();

        chosenPlannedOrder = null;
    }

    private void fillPreviousPlannedOrder() {
        val searchCriteria = PlannedOrdersSearchCriteria.builder()
                .type(PlannedOrderType.MONTH)
                .period(filters.getPeriod().minusMonths(1))
                .cargoType(CargoType.OIL)
                .build();

        previousPlannedOrder = plannedOrderService.find(searchCriteria).orElse(null);
    }

    private void initiateMainTable() {
        reports.clear();

        fillCargoFlows();
        fillPlanBatches();
        initiateReports();
        addNewColumns();
        sortReports();
    }

    public void initiateMainTableAfterCreation() {
        editMode = true;
        initiateMainTable();
    }

    public void initiateMainTableAfterEdit() {
        planBatches.clear();
        previousPlanBatches.clear();
        fillCargoFlows();
        fillPlanBatches();
        updateReports();
        addNewColumns();
        removeUnselectedProducerRouteNodes();
        removeUnselectedSalesPlaces();
        sortReports();
    }

    private void updateReports() {
        Map<ProducerRouteNodeDto, List<PlannedOrderItemDto>> existingItemsValues = new HashMap<>();

        for (var setting : chosenPlannedOrder.getSettings()) {
            setting.getProducerRouteNodes().forEach(
                    producerRouteNode -> updateReport(existingItemsValues, setting, producerRouteNode));
        }
    }

    private void updateReport(Map<ProducerRouteNodeDto, List<PlannedOrderItemDto>> existingItemsValues,
                              SettingDto setting,
                              ProducerRouteNodeDto producerRouteNode) {
        Optional<PlannedOrderReportDto> existingReport = reports.stream()
                .filter(r -> Objects.equals(r.getProducerRouteNode(), producerRouteNode))
                .findFirst();

        if (existingReport.isPresent()) {
            updateExistingReport(setting, producerRouteNode, existingReport.get());
        } else {
            val report = buildReportDto(producerRouteNode, existingItemsValues, setting);
            reports.add(report);
        }
    }

    private void updateExistingReport(SettingDto setting,
                                      ProducerRouteNodeDto producerRouteNode,
                                      PlannedOrderReportDto report) {
        val itemsBySalesPlaceGroup = report.getItemsBySalesPlaceGroup();

        setting.getGroupedSalesPlaces()
                .forEach(groupedSalesPlace -> {
                    val items = itemsBySalesPlaceGroup.values()
                            .stream()
                            .flatMap(Collection::stream)
                            .collect(Collectors.toList());

                    val foundSalesPlaceOpt = findExistingSalesPlace(items, groupedSalesPlace);

                    if (foundSalesPlaceOpt.isEmpty()) {
                        val item = buildOrdinaryItem(groupedSalesPlace, producerRouteNode, setting);
                        itemsBySalesPlaceGroup.computeIfAbsent(groupedSalesPlace.getDirection(), n -> new ArrayList<>())
                                .add(item);
                    } else {
                        val foundSalesPlace = foundSalesPlaceOpt.get();
                        itemsBySalesPlaceGroup.get(foundSalesPlace.getDirection()).remove(foundSalesPlace);
                        foundSalesPlace.setDirection(groupedSalesPlace.getDirection());
                        itemsBySalesPlaceGroup.get(foundSalesPlace.getDirection()).add(foundSalesPlace);
                    }
                });
        report.setProducerRouteNode(producerRouteNode);
    }

    private boolean resolveEditMode() {
        return editMode
                && chosenPlannedOrder != null
                && (chosenPlannedOrder.getId() != null || chosenPlannedOrder.isInitiated());
    }

    private void fillCargoFlows() {
        cargoFlows.clear();

        cargoFlows = cargoFlowService.getAll(
                CargoFlowSearchCriteria.builder()
                        .transportable(true)
                        .active(true)
                        .cargoType(chosenPlannedOrder.getCargoType())
                        .build());
    }

    private void fillPlanBatches() {
        if (chosenPlannedOrder != null) {
            planBatches = findPlanBatches(chosenPlannedOrder);
        }

        if (previousPlannedOrder != null) {
            previousPlanBatches = findPlanBatches(previousPlannedOrder);
        }
    }

    private Map<ProducerRouteNodeDto, List<PlanBatchPlanningDataDto>> findPlanBatches(PlannedOrderDto plannedOrder) {
        Map<ProducerRouteNodeDto, List<PlanBatchPlanningDataDto>> planBatches = new HashMap<>();
        List<CounterpartyDto> producers = extractFieldValues(plannedOrder, ProducerRouteNodeDto::getProducer);
        List<RouteNodeDto> departurePoints = extractFieldValues(plannedOrder, ProducerRouteNodeDto::getDeparturePoint);

        List<PlanBatchPlanningDataDto> allPlanBatches = planBatchesPlanningDataQuery.perform(
                plannedOrder.getPeriod(), departurePoints, producers, currentUser.getUsername());

        allPlanBatches.forEach(p -> {
            val producerRouteNode = ProducerRouteNodeDto.builder()
                    .producer(p.getProducer())
                    .departurePoint(p.getDeparturePoint())
                    .build();
            planBatches.computeIfAbsent(producerRouteNode, k -> new ArrayList<>()).add(p);
        });

        return planBatches;
    }

    private <T> List<T> extractFieldValues(PlannedOrderDto plannedOrder,
                                           Function<ProducerRouteNodeDto, T> valueMapFunction) {
        return plannedOrder.getSettings()
                .stream()
                .map(SettingDto::getProducerRouteNodes)
                .flatMap(Collection::stream)
                .map(valueMapFunction)
                .collect(Collectors.toList());
    }

    private void initiateReports() {
        Map<ProducerRouteNodeDto, List<PlannedOrderItemDto>> existingItems = new HashMap<>();

        fillItemsWithPlannedOrderData(existingItems);

        extractReports(existingItems);
        chosenPlannedOrder.setInitiated(true);
    }

    private void extractReports(Map<ProducerRouteNodeDto, List<PlannedOrderItemDto>> existingItems) {
        for (var setting : chosenPlannedOrder.getSettings()) {
            setting.getProducerRouteNodes()
                    .forEach(producerRouteNode -> {
                        val report = buildReportDto(producerRouteNode, existingItems, setting);

                        reports.add(report);
                    });
        }
    }

    private void fillItemsWithPlannedOrderData(Map<ProducerRouteNodeDto, List<PlannedOrderItemDto>> items) {
        chosenPlannedOrder.getPlannedOrderItems()
                .forEach(item -> {
                    val producerRouteNode = ProducerRouteNodeDto.builder()
                            .producer(item.getProducer())
                            .departurePoint(item.getDeparturePoint())
                            .build();

                    item.setAmount(item.getAmount());
                    item.setCellState(existsInCargoFlows(item));

                    items.computeIfAbsent(producerRouteNode, k -> new ArrayList<>()).add(item);
                });
    }

    private ProducerRouteNodeDto buildProducerRouteNode(SettingDto setting, ProducerRouteNodeDto producerRouteNode) {
        val producerRouteNodeFromSetting = findProducerRouteNodeFromSetting(setting, producerRouteNode);

        ProducerRouteNodeGroupKey groupKey = new ProducerRouteNodeGroupKey(
                producerRouteNodeFromSetting.getProducer(),
                producerRouteNodeFromSetting.getSortNumber(),
                false);

        producerRouteNodeFromSetting.setGroupKey(groupKey);

        return producerRouteNodeFromSetting;
    }

    private ProducerRouteNodeDto findProducerRouteNodeFromSetting(SettingDto setting,
                                                                  ProducerRouteNodeDto producerRouteNode) {
        return setting.getProducerRouteNodes()
                .stream()
                .filter(p -> Objects.equals(p, producerRouteNode))
                .findFirst()
                .orElse(null);
    }

    private PlannedOrderReportDto buildReportDto(ProducerRouteNodeDto producerRouteNode,
                                                 Map<ProducerRouteNodeDto, List<PlannedOrderItemDto>> existingItems,
                                                 SettingDto setting) {
        val reportBuilder = PlannedOrderReportDto.builder();

        reportBuilder.producerRouteNode(buildProducerRouteNode(setting, producerRouteNode));
        reportBuilder.period(chosenPlannedOrder.getPeriod());
        reportBuilder.delivery(buildDifferentItem(existingItems, producerRouteNode, DELIVERY, setting.getProduct()));
        reportBuilder.mobileOil(buildDifferentItem(existingItems, producerRouteNode, MOBILE_OIL, setting.getProduct()));
        reportBuilder.startOfThePeriodRemains(buildDifferentItem(
                existingItems, producerRouteNode, START_OF_THE_PERIOD_REMAINS, setting.getProduct()));

        reportBuilder.planBatchVolume(
                planBatches.getOrDefault(producerRouteNode, Collections.emptyList())
                        .stream()
                        .map(PlanBatchPlanningDataDto::getAmount)
                        .filter(Objects::nonNull)
                        .map(a -> a.setScale(0, RoundingMode.HALF_UP))
                        .reduce(BigDecimal::add)
                        .orElse(null));

        Map<SalesPlaceDirection, List<PlannedOrderItemDto>> itemsBySalesPlaceGroup = new HashMap<>();

        setting.getGroupedSalesPlaces()
                .stream()
                .map(salesPlace -> buildOrdinaryItem(producerRouteNode, existingItems, setting, salesPlace))
                .forEach(b -> itemsBySalesPlaceGroup.computeIfAbsent(b.getDirection(), k -> new ArrayList<>()).add(b));

        reportBuilder.itemsBySalesPlaceGroup(itemsBySalesPlaceGroup);

        return reportBuilder.build();
    }

    private void addNewColumns() {
        columns.clear();

        chosenPlannedOrder.getSettings()
                .forEach(s -> s.getGroupedSalesPlaces()
                        .forEach(salesPlace -> {
                            columns.computeIfAbsent(
                                    salesPlace.getDirection(), n -> new HashSet<>()).add(buildColumnModel(salesPlace));
                        }));
    }

    private ColumnModel buildColumnModel(SettingSalesPlaceDto groupedSalesPlace) {
        return ColumnModel.builder()
                .header(groupedSalesPlace.getSalesPlace().getName())
                .property(String.valueOf(groupedSalesPlace.getSalesPlace().getId()))
                .build();
    }

    private void removeUnselectedSalesPlaces() {
        reports.stream()
                .map(PlannedOrderReportDto::getItemsBySalesPlaceGroup)
                .map(Map::values)
                .flatMap(Collection::stream)
                .forEach(l -> {
                    var toDelete = l.stream()
                            .filter(this::containedInSettings)
                            .collect(Collectors.toSet());
                    l.removeAll(toDelete);
                });
    }

    private void removeUnselectedProducerRouteNodes() {
        val toDelete = reports.stream()
                .filter(Objects::nonNull)
                .filter(r -> containedInSettings(r.getProducerRouteNode()))
                .collect(Collectors.toSet());
        reports.removeAll(toDelete);
    }

    private boolean containedInSettings(PlannedOrderItemDto item) {
        return chosenPlannedOrder.getSettings()
                .stream()
                .filter(Objects::nonNull)
                .map(SettingDto::getGroupedSalesPlaces)
                .flatMap(Collection::stream)
                .filter(SettingSalesPlaceDto::isSelected)
                .noneMatch(p -> Objects.equals(p.getSalesPlace(), item.getSalesPlace()));
    }

    private boolean containedInSettings(ProducerRouteNodeDto producerRouteNode) {
        return chosenPlannedOrder.getSettings()
                .stream()
                .map(SettingDto::getProducerRouteNodes)
                .flatMap(Collection::stream)
                .filter(ProducerRouteNodeDto::isSelected)
                .noneMatch(p -> Objects.equals(p, producerRouteNode));
    }

    private Optional<PlannedOrderItemDto> findExistingSalesPlace(List<PlannedOrderItemDto> existingGroupItems,
                                                                 SettingSalesPlaceDto groupedSalesPlace) {
        return existingGroupItems.stream()
                .filter(e -> Objects.equals(e.getSalesPlace(), groupedSalesPlace.getSalesPlace()))
                .findAny();
    }

    public String getPeriodName() {
        val locale = localeController.getLocale();

        return FormatUtils.getLocalizedYearMonth(filters.getPeriod(), locale);
    }

    public void edit() {
        update();
        editMode = true;
    }

    public void save() {
        fillItemsData();

        if (isRequiredAmountNotFilled()) {
            String message = "allChangeAndStartOfThePeriodRemainsItemsAmountShouldBeFilled";

            ToastAssistant.showError(messagesBundle.getString(message));
            Faces.validationFailed();
            return;
        }

        RequestResult<PlannedOrderDto> result = plannedOrderService.save(chosenPlannedOrder);

        if (result.isFailure()) {
            val messages = Objects.requireNonNullElse(result.getMessages(), List.<String>of())
                    .stream()
                    .filter(StringUtils::hasText)
                    .collect(Collectors.joining("<br/>"));
            ToastAssistant.showError(messagesBundle.getString(messages));
            Messages.addGlobalError(messages);
            return;
        }

        editMode = false;
        update();
    }

    private void sortReports() {
        reports = reports.stream()
                .sorted(Comparator.comparing(PlannedOrderReportDto::getProducerRouteNode))
                .collect(Collectors.toList());
    }

    private boolean isRequiredAmountNotFilled() {
        return chosenPlannedOrder.getPlannedOrderItems()
                .stream()
                .filter(item -> item.getType() == DELIVERY || item.getType() == START_OF_THE_PERIOD_REMAINS)
                .anyMatch(item -> item.getAmount() == null);
    }

    private void fillItemsData() {
        List<PlannedOrderItemDto> items = new ArrayList<>();

        reports.forEach(p -> {
            if (p.getDelivery() != null) {
                val amount = extractField(p.getDelivery(), PlannedOrderItemDto::getAmount);
                p.getDelivery().setAmount(amount);
                items.add(p.getDelivery());
            }

            if (p.getMobileOil() != null) {
                val amount = extractField(p.getMobileOil(), PlannedOrderItemDto::getAmount);
                p.getMobileOil().setAmount(amount);
                items.add(p.getMobileOil());
            }

            if (p.getStartOfThePeriodRemains() != null) {
                val amount = extractField(p.getStartOfThePeriodRemains(),
                        PlannedOrderItemDto::getAmount);
                p.getStartOfThePeriodRemains().setAmount(amount);
                items.add(p.getStartOfThePeriodRemains());
            }

            p.getItemsBySalesPlaceGroup().values()
                    .stream()
                    .filter(Objects::nonNull)
                    .flatMap(Collection::stream)
                    .filter(item -> item.getAmount() != null)
                    .forEach(items::add);
        });

        chosenPlannedOrder.setPlannedOrderItems(items);
    }

    private PlannedOrderDto copyPlannedOrder(PlannedOrderDto plannedOrder) {
        return PlannedOrderDto.builder()
                .cargoType(plannedOrder.getCargoType())
                .type(plannedOrder.getType())
                .status(plannedOrder.getStatus())
                .period(filters.getPeriod())
                .settings(copySettings(plannedOrder))
                .changeNumber(0)
                .build();
    }

    private List<SettingDto> copySettings(PlannedOrderDto plannedOrder) {
        return plannedOrder.getSettings()
                .stream()
                .map(SettingDto::copySetting)
                .collect(Collectors.toList());
    }

    private PlannedOrderDto createNewPlannedOrder() {
        return PlannedOrderDto.builder()
                .cargoType(CargoType.OIL)
                .type(PlannedOrderType.MONTH)
                .status(PlannedOrderStatus.OPEN)
                .period(filters.getPeriod())
                .build();
    }

    private boolean isLastVersionOpen() {
        // пока не доступны корректировки, всегда возвращаем true
        return true;
    }

    private boolean existsInCargoFlows(PlannedOrderItemDto item) {
        return cargoFlows.stream()
                .anyMatch(c -> Objects.equals(item.getProducer(), c.getProducer())
                        && Objects.equals(item.getDeparturePoint(), c.getDeparturePoint())
                        && Objects.equals(item.getSalesPlace(), c.getSalesPlace()));
    }

    private PlannedOrderItemDto buildItem(ItemType type,
                                         ProducerRouteNodeDto producerRouteNode,
                                         BigDecimal amount,
                                         MaterialTechnicalResourceNodeDto product) {
        return PlannedOrderItemDto.builder()
                .producer(producerRouteNode.getProducer())
                .departurePoint(producerRouteNode.getDeparturePoint())
                .type(type)
                .product(product)
                .amount(amount)
                .build();
    }

    private PlannedOrderItemDto buildItem(ItemType type,
                                         ProducerRouteNodeDto producerRouteNode,
                                         MaterialTechnicalResourceNodeDto product) {

        return PlannedOrderItemDto.builder()
                .producer(producerRouteNode.getProducer())
                .departurePoint(producerRouteNode.getDeparturePoint())
                .type(type)
                .product(product)
                .build();
    }

    private PlannedOrderItemDto buildOrdinaryItem(ProducerRouteNodeDto producerRouteNode,
                                                  Map<ProducerRouteNodeDto, List<PlannedOrderItemDto>> existingItems,
                                                  SettingDto setting,
                                                  SettingSalesPlaceDto groupedSalesPlace) {
        if (!existingItems.containsKey(producerRouteNode)) {
            return buildOrdinaryItem(groupedSalesPlace, producerRouteNode, setting);
        }

        return existingItems.get(producerRouteNode)
                .stream()
                .filter(item -> item.getType() == ORDINARY)
                .filter(item -> Objects.equals(item.getSalesPlace(), groupedSalesPlace.getSalesPlace()))
                .findFirst()
                .orElse(buildOrdinaryItem(groupedSalesPlace, producerRouteNode, setting));
    }

    private PlannedOrderItemDto buildOrdinaryItem(SettingSalesPlaceDto settingSalesPlace,
                                                  ProducerRouteNodeDto producerRouteNode,
                                                  SettingDto setting) {
        val item = PlannedOrderItemDto.builder()
                .type(ORDINARY)
                .salesPlace(settingSalesPlace.getSalesPlace())
                .producer(producerRouteNode.getProducer())
                .departurePoint(producerRouteNode.getDeparturePoint())
                .product(setting.getProduct())
                .direction(settingSalesPlace.getDirection())
                .build();

        item.setCellState(existsInCargoFlows(item));

        return item;
    }

    private PlannedOrderItemDto buildDifferentItem(Map<ProducerRouteNodeDto, List<PlannedOrderItemDto>> existingItems,
                                                   ProducerRouteNodeDto producerRouteNode,
                                                   ItemType type,
                                                   MaterialTechnicalResourceNodeDto product) {
        boolean itemExists = existingItems.containsKey(producerRouteNode);
        BigDecimal amount = chosenPlannedOrder.getId() == null
                && type == START_OF_THE_PERIOD_REMAINS
                        ? getStartOfThePeriodRemainsInitialAmount(producerRouteNode, product)
                        : null;

        return itemExists
                ? existingItems.get(producerRouteNode)
                    .stream()
                    .filter(item -> item.getType() == type)
                    .findFirst()
                    .orElse(buildItem(type, producerRouteNode, product))
                : buildItem(type, producerRouteNode, amount, product);
    }

    private BigDecimal getStartOfThePeriodRemainsInitialAmount(ProducerRouteNodeDto producerRouteNode,
                                                               MaterialTechnicalResourceNodeDto product) {
        // TODO: 04.12.2024 реализацию необходимо немного изменить при появлении возможности корректировки

        if (previousPlannedOrder == null
                || !containsProducerRouteNode(previousPlannedOrder, producerRouteNode, product)) {
            return null;
        }

        BigDecimal planBatchVolume = previousPlanBatches.getOrDefault(producerRouteNode, Collections.emptyList())
                .stream()
                .map(PlanBatchPlanningDataDto::getAmount)
                .filter(Objects::nonNull)
                .map(a -> a.setScale(0, RoundingMode.HALF_UP))
                .reduce(BigDecimal::add)
                .orElse(ZERO);

        BigDecimal startOfThePeriodRemains = previousPlannedOrder.getPlannedOrderItems()
                .stream()
                .filter(p -> Objects.equals(p.getProducer(), producerRouteNode.getProducer())
                        && Objects.equals(p.getDeparturePoint(), producerRouteNode.getDeparturePoint()))
                .filter(p -> p.getType() == START_OF_THE_PERIOD_REMAINS)
                .map(PlannedOrderItemDto::getAmount)
                .filter(Objects::nonNull)
                .map(a -> a.setScale(0, RoundingMode.HALF_UP))
                .reduce(BigDecimal::add)
                .orElse(ZERO);

        BigDecimal change = previousPlannedOrder.getPlannedOrderItems()
                .stream()
                .filter(p -> Objects.equals(p.getProducer(), producerRouteNode.getProducer())
                        && Objects.equals(p.getDeparturePoint(), producerRouteNode.getDeparturePoint()))
                .filter(p -> p.getType() == DELIVERY)
                .map(PlannedOrderItemDto::getAmount)
                .filter(Objects::nonNull)
                .map(a -> a.setScale(0, RoundingMode.HALF_UP))
                .reduce(BigDecimal::add)
                .orElse(ZERO);

        return startOfThePeriodRemains
                .add(change)
                .subtract(planBatchVolume);
    }

    private boolean containsProducerRouteNode(PlannedOrderDto plannedOrder,
                                              ProducerRouteNodeDto producerRouteNode,
                                              MaterialTechnicalResourceNodeDto product) {
        return plannedOrder.getSettings()
                .stream()
                .filter(s -> Objects.equals(s.getProduct(), product))
                .map(SettingDto::getProducerRouteNodes)
                .flatMap(Collection::stream)
                .anyMatch(p -> Objects.equals(p, producerRouteNode));
    }

    private SalesPlaceDto getSalesPlaceById(String id) {
        if (id == null || chosenPlannedOrder == null
                || chosenPlannedOrder.getSettings() == null
                || chosenPlannedOrder.getSettings().isEmpty()) {
            return null;
        }

        return chosenPlannedOrder.getSettings()
                .stream()
                .map(SettingDto::getGroupedSalesPlaces)
                .flatMap(Collection::stream)
                .map(SettingSalesPlaceDto::getSalesPlace)
                .filter(r -> Objects.equals(r.getId(), UUID.fromString(id)))
                .findAny()
                .orElse(null);
    }

    public BigDecimal getFormalizedBy(CounterpartyDto producer) {
        return getSumByProducer(producer, PlannedOrderReportDto::getPlanBatchVolume);
    }

    public BigDecimal getFormalized() {
        return getFormalizedBy(null);
    }

    public BigDecimal getAvailableResourcesBy(CounterpartyDto producer) {
        return getSumByProducer(producer, PlannedOrderReportDto::getAvailableResources);
    }

    public BigDecimal getAvailableResources() {
        return getAvailableResourcesBy(null);
    }

    public BigDecimal getMobileOilBy(CounterpartyDto producer) {
        return reports.stream()
                .filter(report -> producersEqual(report, producer))
                .map(PlannedOrderReportDto::getMobileOil)
                .filter(Objects::nonNull)
                .map(PlannedOrderItemDto::getAmount)
                .filter(Objects::nonNull)
                .map(a -> a.setScale(0, RoundingMode.HALF_UP))
                .reduce(BigDecimal::add)
                .orElse(null);
    }

    public BigDecimal getMobileOil() {
        return getMobileOilBy(null);
    }

    public BigDecimal getStartOfThePeriodRemainsBy(CounterpartyDto producer) {
        return getAmountByProducer(producer, PlannedOrderReportDto::getStartOfThePeriodRemains);
    }

    public BigDecimal getStartOfThePeriodRemains() {
        return getStartOfThePeriodRemainsBy(null);
    }

    public BigDecimal getDeliveryBy(CounterpartyDto producer) {
        return getAmountByProducer(producer, PlannedOrderReportDto::getDelivery);
    }

    public BigDecimal getDelivery() {
        return getDeliveryBy(null);
    }

    /**
     * Метод для подсчета суммы объемов для колонок, где объемы заполняются.
     * @param producer Производитель, для которого рассчитывается значение.
     * @param mapFunction Функция преоброзования в необходимый вид элементов заявки.
     */
    private BigDecimal getAmountByProducer(CounterpartyDto producer,
                                           Function<PlannedOrderReportDto, PlannedOrderItemDto> mapFunction) {
        return reports.stream()
                .filter(report -> producersEqual(report, producer))
                .map(mapFunction)
                .filter(Objects::nonNull)
                .map(PlannedOrderItemDto::getAmount)
                .filter(Objects::nonNull)
                .map(a -> a.setScale(0, RoundingMode.HALF_UP))
                .reduce(BigDecimal::add)
                .orElse(null);
    }

    private boolean producersEqual(PlannedOrderReportDto report, CounterpartyDto producer) {
        CounterpartyDto reportProducer = extractField(report.getProducerRouteNode(), ProducerRouteNodeDto::getProducer);

        return producer == null || Objects.equals(reportProducer, producer);
    }

    public BigDecimal getEndOfThePeriodRemainsBy(CounterpartyDto producer) {
        return getSumByProducer(producer, PlannedOrderReportDto::getEndOfThePeriodRemains);
    }

    public BigDecimal getEndOfThePeriodRemains() {
        return getEndOfThePeriodRemainsBy(null);
    }

    /**
     * Метод для подсчета суммы объемов для колонок, где объемы не заполняются,а рассчитываются по формулам.
     * @param producer Производитель, для которого рассчитывается значение.
     * @param mapFunction Функция преоброзования в рассчитываемый объем.
     */
    private BigDecimal getSumByProducer(CounterpartyDto producer,
                                        Function<PlannedOrderReportDto, BigDecimal> mapFunction) {
        return reports.stream()
                .filter(report -> producersEqual(report, producer))
                .map(mapFunction)
                .filter(Objects::nonNull)
                .map(a -> a.setScale(0, RoundingMode.HALF_UP))
                .reduce(BigDecimal::add)
                .orElse(null);
    }

    public BigDecimal getDistributedBy(CounterpartyDto producer) {
        return getSumByProducer(producer, PlannedOrderReportDto::getDistributed);
    }

    public BigDecimal getDistributed() {
        return getDistributedBy(null);
    }

    public PlannedOrderItemDto findItem(PlannedOrderReportDto report,
                                        String salesPlaceId,
                                        SalesPlaceDirection direction) {
        SalesPlaceDto salesPlace = getSalesPlaceById(salesPlaceId);

        if (salesPlace == null) {
            return null;
        }

        return report.findItem(salesPlace, direction);
    }

    public BigDecimal getSalesPlaceColumnSumByProducer(CounterpartyDto producer,
                                                       String salesPlaceId,
                                                       SalesPlaceDirection direction) {
        return reports.stream()
                .filter(p -> Objects.equals(p.getProducerRouteNode().getProducer(), producer))
                .map(p -> p.getItemsBy(direction))
                .flatMap(Collection::stream)
                .filter(p -> Objects.equals(p.getSalesPlace().getId(), UUID.fromString(salesPlaceId)))
                .map(PlannedOrderItemDto::getAmount)
                .filter(Objects::nonNull)
                .map(a -> a.setScale(0, RoundingMode.HALF_UP))
                .reduce(BigDecimal::add)
                .orElse(null);
    }

    public BigDecimal getSalesPlaceGroupColumnSumByProducer(CounterpartyDto producer, SalesPlaceDirection direction) {
        return reports.stream()
                .filter(p -> Objects.equals(p.getProducerRouteNode().getProducer(), producer))
                .map(p -> p.getItemsBy(direction))
                .filter(Objects::nonNull)
                .flatMap(Collection::stream)
                .map(PlannedOrderItemDto::getAmount)
                .filter(Objects::nonNull)
                .map(a -> a.setScale(0, RoundingMode.HALF_UP))
                .reduce(BigDecimal::add)
                .orElse(null);
    }

    public BigDecimal getSalesPlaceColumnSum(String salesPlaceId, SalesPlaceDirection direction) {
        return reports.stream()
                .map(p -> p.getItemsBy(direction))
                .filter(Objects::nonNull)
                .flatMap(Collection::stream)
                .filter(p -> Objects.equals(p.getSalesPlace().getId(), UUID.fromString(salesPlaceId)))
                .map(PlannedOrderItemDto::getAmount)
                .filter(Objects::nonNull)
                .map(a -> a.setScale(0, RoundingMode.HALF_UP))
                .reduce(BigDecimal::add)
                .orElse(null);
    }

    public BigDecimal getSalesPlaceGroupColumnSum(SalesPlaceDirection direction) {
        return reports.stream()
                .map(p -> p.getItemsBy(direction))
                .filter(Objects::nonNull)
                .flatMap(Collection::stream)
                .map(PlannedOrderItemDto::getAmount)
                .filter(Objects::nonNull)
                .map(a -> a.setScale(0, RoundingMode.HALF_UP))
                .reduce(BigDecimal::add)
                .orElse(null);
    }

    @Component
    @ViewScoped
    @Getter
    @Setter
    @FieldDefaults(level = AccessLevel.PRIVATE)
    public static class Filters implements IFilters, Serializable {
        final WorkplaceSettingsHolder workplaceSettings;

        final WorkplaceFilter<YearMonth> periodFilter;
        final WorkplaceFilter<Integer> versionFilter;

        YearMonth period;
        Integer version;

        public Filters(WorkplaceSettingsHolder workplaceSettings,
                       IntegerFilterConverter integerFilterConverter) {
            this.workplaceSettings = workplaceSettings;

            periodFilter = WorkplaceFilter.ofYearMonth("periodFilter");
            versionFilter = new WorkplaceFilter<>("versionFilter", integerFilterConverter);

            setFiltersValues();
        }

        public void setFiltersValues() {
            period = workplaceSettings.getFilterValue(periodFilter)
                    .orElseGet(YearMonth::now);
            version = workplaceSettings.getFilterValue(versionFilter)
                    .orElse(0);
        }

        public void save() {
            workplaceSettings.setFilterValue(periodFilter, period);
            workplaceSettings.setFilterValue(versionFilter, version);
            workplaceSettings.save();
        }

        @Override
        public void clear() {
            period = YearMonth.now();
            version = 0;
        }

        public PlannedOrdersSearchCriteria toSearchCriteria() {
            return PlannedOrdersSearchCriteria.builder()
                    .version(version)
                    .cargoType(CargoType.OIL)
                    .type(PlannedOrderType.MONTH)
                    .period(period)
                    .build();
        }
    }
}
