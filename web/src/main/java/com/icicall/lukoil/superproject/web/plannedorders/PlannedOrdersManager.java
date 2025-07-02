package com.icicall.lukoil.superproject.web.plannedorders;

import com.icicall.ideal.idealfaces.components.InspectionResult;
import com.icicall.ideal.idealfaces.components.datatable.ColumnModel;
import com.icicall.ideal.idealfaces.components.settingstemplates.IFilters;
import com.icicall.ideal.portal.spring.core.account.WorkplaceFilter;
import com.icicall.ideal.portal.spring.core.user.User;
import com.icicall.ideal.portal.spring.web.account.workplacesettings.WorkplaceSettingsHolder;
import com.icicall.lukoil.superproject.application.cargoflows.CargoFlowService;
import com.icicall.lukoil.superproject.application.common.RequestResult;
import com.icicall.lukoil.superproject.application.counterparties.CounterpartyService;
import com.icicall.lukoil.superproject.application.externalencodingdictionaries.ExternalEncodingDictionaryService;
import com.icicall.lukoil.superproject.application.planbatches.PlanBatchesPlanningDataQuery;
import com.icicall.lukoil.superproject.application.plannedorders.PlannedOrderService;
import com.icicall.lukoil.superproject.common.externalencoding.ExternalDescriptionsMatchingHelper;
import com.icicall.lukoil.superproject.common.web.cargoflows.CargoFlowDto;
import com.icicall.lukoil.superproject.common.web.cargoflows.CargoFlowSearchCriteria;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.externalencodingdictionaries.ExternalEncodingDictionaryDocumentType;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeDto;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchPlanningDataDto;
import com.icicall.lukoil.superproject.common.web.plannedorders.ItemType;
import com.icicall.lukoil.superproject.common.web.plannedorders.OrderItem;
import com.icicall.lukoil.superproject.common.web.plannedorders.OrderItemData;
import com.icicall.lukoil.superproject.common.web.plannedorders.PlannedOrderDto;
import com.icicall.lukoil.superproject.common.web.plannedorders.PlannedOrderItemDto;
import com.icicall.lukoil.superproject.common.web.plannedorders.PlannedOrderType;
import com.icicall.lukoil.superproject.common.web.plannedorders.PlannedOrdersSearchCriteria;
import com.icicall.lukoil.superproject.common.web.plannedorders.ProducerRouteNodeDto;
import com.icicall.lukoil.superproject.common.web.plannedorders.ProducerRouteNodeGroupKey;
import com.icicall.lukoil.superproject.common.web.plannedorders.SalesPlaceDirection;
import com.icicall.lukoil.superproject.common.web.plannedorders.SettingDto;
import com.icicall.lukoil.superproject.common.web.plannedorders.SettingSalesPlaceDto;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import com.icicall.lukoil.superproject.common.web.salesplaces.SalesPlaceDto;
import com.icicall.lukoil.superproject.web.downloadreports.plannedorders.PlannedOrderExcelExporter;
import com.icicall.lukoil.superproject.web.downloadreports.plannedorders.PlannedOrderOilPrintedForm;
import com.icicall.lukoil.superproject.web.downloadreports.plannedorders.PlannedOrderOilPrintedFormMapper;
import com.icicall.lukoil.superproject.web.downloadreports.plannedorders.PlannedOrderPrintedFormValuesHolder;
import com.icicall.lukoil.superproject.web.utils.ToastAssistant;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.omnifaces.util.Ajax;
import org.omnifaces.util.Faces;
import org.omnifaces.util.Messages;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import javax.faces.view.ViewScoped;
import java.io.IOException;
import java.io.Serializable;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.MessageFormat;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.Set;
import java.util.UUID;
import java.util.function.BooleanSupplier;
import java.util.function.Function;
import java.util.function.UnaryOperator;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static com.icicall.lukoil.superproject.common.KsssCodeConstants.Counterparties.LUKOIL_COUNTERPARTY_CODE;
import static com.icicall.lukoil.superproject.common.web.externalencodingdictionaries.ExternalEncodingDictionaryBelonging.TN;
import static com.icicall.lukoil.superproject.common.web.externalencodingdictionaries.ExternalEncodingDictionaryDocumentType.ROUTE_NODE;
import static com.icicall.lukoil.superproject.common.web.externalencodingdictionaries.ExternalEncodingDictionaryDocumentType.SALES_PLACE;
import static com.icicall.lukoil.superproject.common.web.plannedorders.ItemType.DELIVERY;
import static com.icicall.lukoil.superproject.common.web.plannedorders.ItemType.MOBILE_OIL;
import static com.icicall.lukoil.superproject.common.web.plannedorders.ItemType.ORDINARY;
import static com.icicall.lukoil.superproject.common.web.plannedorders.ItemType.START_OF_THE_PERIOD_REMAINS;
import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractField;
import static com.icicall.lukoil.superproject.web.plannedorders.PlannedOrderUtils.createChangeSupplier;
import static com.icicall.lukoil.superproject.web.plannedorders.PlannedOrderUtils.createSalesPlaceComparator;
import static com.icicall.lukoil.superproject.web.utils.Constants.COMMA;
import static com.icicall.lukoil.superproject.web.utils.Constants.LINE_BREAK;
import static java.math.BigDecimal.ZERO;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class PlannedOrdersManager implements Serializable {
    final ResourceBundle messagesBundle;

    final PlannedOrderService plannedOrderService;

    final CargoFlowService cargoFlowService;

    final CounterpartyService counterpartyService;

    final ExternalEncodingDictionaryService externalEncodingDictionaryService;

    final ResourceBundle applicationBundle;

    final PlannedOrderCopyStrategy plannedOrderCopyStrategy;

    final PlannedOrderHighlighter highlighter;

    final PlannedOrderOilPrintedFormMapper printedFormMapper;

    final PlannedOrderExcelExporter excelExporter;

    final User currentUser;

    final PlanBatchesPlanningDataQuery planBatchesPlanningDataQuery;

    List<CargoFlowDto> cargoFlows = new ArrayList<>();

    Map<ProducerRouteNodeDto, List<PlanBatchPlanningDataDto>> planBatches = new HashMap<>();
    Map<ProducerRouteNodeDto, List<PlanBatchPlanningDataDto>> lastPeriodPlanBatches = new HashMap<>();

    @Getter
    PlannedOrderDto chosenPlannedOrder;

    @Getter
    PlannedOrderDto previousPlannedOrder;

    PlannedOrderDto lastPeriodPlannedOrder;

    PlannedOrderOilPrintedForm printedForm;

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
        editMode = false;
        filters.handleVersions();
        fillPlannedOrders();

        if (chosenPlannedOrder != null) {
            initiateMainTable();
        }

        filters.save();
    }

    public void onPeriodChange() {
        onFiltersClear();

        filters.fillVersions();
    }

    public void onVersionChange() {
        onFiltersClear();
    }

    public void onFiltersClear() {
        viewIsCreated = false;

        clearData();
    }

    public void exitWithoutSaving() {
        editMode = false;

        filters.fillVersions();
        update();
    }

    public PlannedOrderDto editPlannedOrder() {
        fillItemsData();

        return chosenPlannedOrder;
    }

    public InspectionResult inspectBeforeCreation() {
        InspectionResult result = InspectionResult.createEmpty();
        update();

        if (chosenPlannedOrder != null) {
            result.addError(messagesBundle.getString("recordWithSuchPeriodAlreadyExists"));

            // Обновляем версию на случай, если существует не только первоначальная заявка, но и ее корректировки
            filters.fillVersions();
            update();
        }

        return result;
    }

    public PlannedOrderDto createPlannedOrder() {
        val searchCriteria = PlannedOrdersSearchCriteria.builder()
                .type(PlannedOrderType.MONTH)
                .period(filters.getPeriod().minusMonths(1))
                .cargoType(CargoType.OIL)
                .build();

        plannedOrderService.find(searchCriteria)
                .ifPresentOrElse(
                        po -> {
                            lastPeriodPlannedOrder = po;
                            chosenPlannedOrder = plannedOrderCopyStrategy.copy(po, filters.getPeriod());
                        },
                        () -> {
                            lastPeriodPlannedOrder = null;
                            chosenPlannedOrder = createNewPlannedOrder();
                        });

        return chosenPlannedOrder;
    }

    public boolean isPlannedOrderExists() {
        return chosenPlannedOrder != null && chosenPlannedOrder.isInitiated();
    }

    public boolean isEditable() {
        return isPlannedOrderExists()
                && !editMode
                && isLastVersion();
    }

    public int getColumnAmount(SalesPlaceDirection direction) {
        int totalColumnNumber = 1;

        return columns.containsKey(direction)
                ? columns.get(direction).size() + totalColumnNumber
                : 0;
    }

    private void clearData() {
        clearCache();
        chosenPlannedOrder = null;
    }

    private void clearCache() {
        reports.clear();
        planBatches.clear();
        lastPeriodPlanBatches.clear();
        columns.clear();
        cargoFlows.clear();
    }

    private void fillPlannedOrders() {
        lastPeriodPlannedOrder = null;
        previousPlannedOrder = null;
        chosenPlannedOrder = plannedOrderService.find(filters.toSearchCriteria())
                .orElse(null);

        if (chosenPlannedOrder != null && !chosenPlannedOrder.isFirstVersion()) {
            val searchCriteria = PlannedOrdersSearchCriteria.builder()
                    .type(PlannedOrderType.MONTH)
                    .period(filters.getPeriod())
                    .cargoType(CargoType.OIL)
                    .version(chosenPlannedOrder.getChangeNumber() - 1)
                    .build();

            previousPlannedOrder = plannedOrderService.find(searchCriteria)
                    .orElse(null);
        }
    }

    private void initiateMainTable() {
        reports.clear();

        fillCargoFlows();
        fillPlanBatches();
        initiateReports();
        addNewColumns();
        sortReports();
    }

    public void initiateMainTableAfterSetup() {
        editMode = true;
        initiateMainTable();
    }

    public void initiateMainTableAfterEdit() {
        planBatches.clear();
        lastPeriodPlanBatches.clear();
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
                        itemsBySalesPlaceGroup.computeIfAbsent(
                                foundSalesPlace.getDirection(), direction -> new ArrayList<>()).add(foundSalesPlace);
                    }
                });
        report.setProducerRouteNode(producerRouteNode);
    }

    private void fillCargoFlows() {
        cargoFlows.clear();

        cargoFlows = cargoFlowService.getAll(
                CargoFlowSearchCriteria.builder()
                        .transportable(true)
                        .active(true)
                        .cargoType(CargoType.OIL)
                        .build());
    }

    private void fillPlanBatches() {
        if (chosenPlannedOrder != null) {
            planBatches = findPlanBatches(chosenPlannedOrder);
        }

        if (lastPeriodPlannedOrder != null) {
            lastPeriodPlanBatches = findPlanBatches(lastPeriodPlannedOrder);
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

                    item.setPreviousItem(getPreviousItem(item));
                    item.setDisabled(isItemDisabled(item));

                    items.computeIfAbsent(producerRouteNode, k -> new ArrayList<>()).add(item);
                });
    }

    private OrderItem getPreviousItem(PlannedOrderItemDto plannedOrderItem) {
        if (previousPlannedOrder == null) {
            return null;
        }

        return previousPlannedOrder.getPlannedOrderItems()
                .stream()
                .filter(plannedOrderItem::equals)
                .findFirst()
                .map(p -> OrderItemData.builder()
                        .amount(p.getAmount())
                        .direction(p.getDirection())
                        .salesPlace(p.getSalesPlace())
                        .build())
                .orElse(null);
    }

    private boolean isItemDisabled(PlannedOrderItemDto item) {
        return item.getType() == ORDINARY && !existsInCargoFlows(item);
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

        reportBuilder.correction(!chosenPlannedOrder.isFirstVersion());
        reportBuilder.itemsBySalesPlaceGroup(itemsBySalesPlaceGroup);

        return reportBuilder.build();
    }

    private void addNewColumns() {
        columns.clear();

        Comparator<SettingSalesPlaceDto> comparator = createSalesPlaceComparator(SettingSalesPlaceDto::getSalesPlace,
                buildMatchingHelper());

        chosenPlannedOrder.getSettings()
                .forEach(s -> s.getGroupedSalesPlaces()
                        .stream()
                        .sorted(comparator)
                        .forEach(salesPlace -> {
                            columns.computeIfAbsent(
                                    salesPlace.getDirection(), n -> new LinkedHashSet<>())
                                    .add(buildColumnModel(salesPlace));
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

    private ExternalDescriptionsMatchingHelper buildMatchingHelper() {
        Map<ExternalEncodingDictionaryDocumentType, Set<String>> codesByType =
                new EnumMap<>(ExternalEncodingDictionaryDocumentType.class);

        addSalesPlaceCodes(codesByType, getSalesPlaces());

        val descriptions = externalEncodingDictionaryService.buildExternalDescriptions(codesByType, TN);
        return new ExternalDescriptionsMatchingHelper(descriptions);
    }

    private Stream<SalesPlaceDto> getSalesPlaces() {
        return chosenPlannedOrder.getSettings()
                .stream()
                .flatMap(setting -> setting.getGroupedSalesPlaces().stream())
                .map(SettingSalesPlaceDto::getSalesPlace);
    }

    private void addSalesPlaceCodes(Map<ExternalEncodingDictionaryDocumentType, Set<String>> codesByType,
                                    Stream<SalesPlaceDto> salesPlaces) {
        codesByType.put(SALES_PLACE,
                salesPlaces
                        .map(SalesPlaceDto::getCode)
                        .collect(Collectors.toSet()));
    }

    public void prepareReport() {
        Set<RouteNodeDto> nonThirdPartyRouteNodes = reports.stream()
                .map(PlannedOrderReportDto::getProducerRouteNode)
                .filter(prn -> !prn.getProducer().isThirdParty())
                .map(ProducerRouteNodeDto::getDeparturePoint)
                .collect(Collectors.toSet());

        Set<SalesPlaceDto> salesPlaces = getSalesPlaces().collect(Collectors.toSet());

        Map<ExternalEncodingDictionaryDocumentType, Set<String>> codesByType =
                new EnumMap<>(ExternalEncodingDictionaryDocumentType.class);

        codesByType.put(ROUTE_NODE,
                nonThirdPartyRouteNodes.stream()
                        .map(RouteNodeDto::getCode)
                        .collect(Collectors.toSet()));

        addSalesPlaceCodes(codesByType, salesPlaces.stream());

        val descriptions = externalEncodingDictionaryService.buildExternalDescriptions(codesByType, TN);
        val matchingHelper = new ExternalDescriptionsMatchingHelper(descriptions);

        matchingHelper.handleMappingConflicts(
                nonThirdPartyRouteNodes,
                RouteNodeDto::getCode,
                RouteNodeDto::getName,
                ROUTE_NODE,
                noMatches -> showMessages(noMatches, "routeNodesWithoutExternalEncoding"),
                multiples -> showMessages(multiples, "routeNodesWithMultipleExternalEncoding"));

        matchingHelper.handleMappingConflicts(
                salesPlaces,
                SalesPlaceDto::getCode,
                SalesPlaceDto::getName,
                SALES_PLACE,
                noMatches -> showMessages(noMatches, "salesPlacesWithoutExternalEncoding"),
                multiples -> showMessages(multiples, "salesPlacesWithMultipleExternalEncoding"));

        printedForm = printedFormMapper.mapToPrintedForm(
                new PlannedOrderPrintedFormValuesHolder(chosenPlannedOrder, reports, matchingHelper));

        clickHiddenDownloadButton();
    }

    private void showMessages(List<String> items,
                              String messageKey) {

        if (!items.isEmpty()) {
            String message = MessageFormat.format(messagesBundle.getString(messageKey), String.join(COMMA, items));
            ToastAssistant.showInfo(message);
        }
    }

    private void clickHiddenDownloadButton() {
        String query = "document.getElementById('hiddenDownloadButton').click()";
        Ajax.oncomplete(query);
    }

    public void downloadReport() throws IOException {
        if (printedForm != null) {
            excelExporter.downloadReport(printedForm);
        }

        printedForm = null;
    }

    public void edit() {
        update();

        if (handleNewerVersionCheck()) {
            filters.fillVersions();
            return;
        }

        editMode = true;
    }

    public void createCorrection() {
        if (handleNewerVersionCheck()) {
            filters.fillVersions();
            update();
            return;
        }

        PlannedOrderDto copy = plannedOrderCopyStrategy.copy(chosenPlannedOrder);
        previousPlannedOrder = chosenPlannedOrder;
        chosenPlannedOrder = copy;
        clearCache();

        initiateMainTableAfterSetup();

        int nextChangeNumber = chosenPlannedOrder.getChangeNumber();
        filters.getVersions().add(nextChangeNumber);
        filters.setVersion(nextChangeNumber);
    }

    private boolean handleNewerVersionCheck() {
        if (plannedOrderService.isNextVersionExists(chosenPlannedOrder)) {
            ToastAssistant.showInfo(messagesBundle.getString("recordWithNewerVersionForPeriodAlreadyExists"));
            return true;
        }

        return false;
    }

    public void save() {
        String emptyFieldValidationResult = validateEmptyFields();
        if (emptyFieldValidationResult != null) {
            ToastAssistant.showError(emptyFieldValidationResult);
            Faces.validationFailed();
            return;
        }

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
                    .collect(Collectors.joining(LINE_BREAK));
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

    private String validateEmptyFields() {
        List<String> emptyFieldNames = new ArrayList<>();
        if (!StringUtils.hasText(chosenPlannedOrder.getOutgoingNumber())) {
            emptyFieldNames.add(applicationBundle.getString("outgoingNumber"));
        }

        if (chosenPlannedOrder.getLetterDate() == null) {
            emptyFieldNames.add(applicationBundle.getString("plannedOrderDate"));
        }

        if (chosenPlannedOrder.getAuthorityDocument() == null) {
            emptyFieldNames.add(applicationBundle.getString("signatory"));
            emptyFieldNames.add(applicationBundle.getString("powerOfAttorney"));
        }

        if (!emptyFieldNames.isEmpty()) {
            String errorMessage = messagesBundle.getString("plannedOrderFieldsNotFilled");
            return MessageFormat.format(errorMessage, String.join(", ", emptyFieldNames));
        }

        return null;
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

    private PlannedOrderDto createNewPlannedOrder() {
        return PlannedOrderDto.builder()
                .cargoType(CargoType.OIL)
                .type(PlannedOrderType.MONTH)
                .period(filters.getPeriod())
                .changeNumber(0)
                .consignor(counterpartyService.getByCode(LUKOIL_COUNTERPARTY_CODE))
                .build();
    }

    private boolean isLastVersion() {
        return filters.getLastVersion().equals(chosenPlannedOrder.getChangeNumber());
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

        item.setPreviousItem(getPreviousItem(item));
        item.setDisabled(isItemDisabled(item));

        return item;
    }

    private PlannedOrderItemDto buildDifferentItem(Map<ProducerRouteNodeDto, List<PlannedOrderItemDto>> existingItems,
                                                   ProducerRouteNodeDto producerRouteNode,
                                                   ItemType type,
                                                   MaterialTechnicalResourceNodeDto product) {
        boolean itemExists = existingItems.containsKey(producerRouteNode);
        BigDecimal amount = chosenPlannedOrder.getId() == null
                && type == START_OF_THE_PERIOD_REMAINS
                && chosenPlannedOrder.isFirstVersion()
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
        if (lastPeriodPlannedOrder == null
                || !containsProducerRouteNode(lastPeriodPlannedOrder, producerRouteNode, product)) {
            return null;
        }

        BigDecimal planBatchVolume = lastPeriodPlanBatches.getOrDefault(producerRouteNode, Collections.emptyList())
                .stream()
                .map(PlanBatchPlanningDataDto::getAmount)
                .filter(Objects::nonNull)
                .map(a -> a.setScale(0, RoundingMode.HALF_UP))
                .reduce(BigDecimal::add)
                .orElse(ZERO);

        BigDecimal startOfThePeriodRemains = lastPeriodPlannedOrder.getPlannedOrderItems()
                .stream()
                .filter(p -> Objects.equals(p.getProducer(), producerRouteNode.getProducer())
                        && Objects.equals(p.getDeparturePoint(), producerRouteNode.getDeparturePoint()))
                .filter(p -> p.getType() == START_OF_THE_PERIOD_REMAINS)
                .map(PlannedOrderItemDto::getAmount)
                .filter(Objects::nonNull)
                .map(a -> a.setScale(0, RoundingMode.HALF_UP))
                .reduce(BigDecimal::add)
                .orElse(ZERO);

        BigDecimal change = lastPeriodPlannedOrder.getPlannedOrderItems()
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

    public String getMobileOilStyleClass() {
        return getMobileOilStyleClass(null);
    }

    public String getMobileOilStyleClass(CounterpartyDto producer) {
        BooleanSupplier changeSupplier = createChangeSupplier(
                () -> getMobileOilBy(producer),
                () -> getAmountByProducer(producer, PlannedOrderReportDto::getMobileOil, OrderItem::getPreviousItem));

        return highlighter.getCorrectionStyleClass(!chosenPlannedOrder.isFirstVersion(), changeSupplier);
    }

    public BigDecimal getMobileOilBy(CounterpartyDto producer) {
        return getAmountByProducer(producer, PlannedOrderReportDto::getMobileOil, UnaryOperator.identity());
    }

    public BigDecimal getMobileOil() {
        return getMobileOilBy(null);
    }

    public String getStartOfThePeriodRemainsStyleClass() {
        return getStartOfThePeriodRemainsStyleClass(null);
    }

    public String getStartOfThePeriodRemainsStyleClass(CounterpartyDto producer) {
        BooleanSupplier changeSupplier = createChangeSupplier(
                () -> getStartOfThePeriodRemainsBy(producer),
                () -> getAmountByProducer(producer,
                        PlannedOrderReportDto::getStartOfThePeriodRemains,
                        OrderItem::getPreviousItem));

        return highlighter.getCorrectionStyleClass(!chosenPlannedOrder.isFirstVersion(), changeSupplier);
    }

    public BigDecimal getStartOfThePeriodRemainsBy(CounterpartyDto producer) {
        return getAmountByProducer(producer,
                PlannedOrderReportDto::getStartOfThePeriodRemains,
                UnaryOperator.identity());
    }

    public BigDecimal getStartOfThePeriodRemains() {
        return getStartOfThePeriodRemainsBy(null);
    }

    public String getDeliveryStyleClass() {
        return getDeliveryStyleClass(null);
    }

    public String getDeliveryStyleClass(CounterpartyDto producer) {
        BooleanSupplier changeSupplier = createChangeSupplier(
                () -> getDeliveryBy(producer),
                () -> getAmountByProducer(producer, PlannedOrderReportDto::getDelivery, OrderItem::getPreviousItem));

        return highlighter.getCorrectionStyleClass(!chosenPlannedOrder.isFirstVersion(), changeSupplier);
    }

    public BigDecimal getDeliveryBy(CounterpartyDto producer) {
        return getAmountByProducer(producer,
                PlannedOrderReportDto::getDelivery,
                UnaryOperator.identity());
    }

    public BigDecimal getDelivery() {
        return getDeliveryBy(null);
    }

    /**
     * Метод для подсчета суммы объемов для колонок, где объемы заполняются.
     * @param producer Производитель, для которого рассчитывается значение.
     * @param mapFunction Функция преобразования в необходимый вид элементов заявки.
     * @param itemExtractor Оператор получения текущего/предыдущего значения ячейки.
     */
    private BigDecimal getAmountByProducer(CounterpartyDto producer,
                                           Function<PlannedOrderReportDto, PlannedOrderItemDto> mapFunction,
                                           UnaryOperator<OrderItem> itemExtractor) {

        return reports.stream()
                .filter(report -> producersEqual(report, producer))
                .map(mapFunction)
                .filter(Objects::nonNull)
                .map(itemExtractor)
                .filter(Objects::nonNull)
                .map(OrderItem::getAmount)
                .filter(Objects::nonNull)
                .map(a -> a.setScale(0, RoundingMode.HALF_UP))
                .reduce(BigDecimal::add)
                .orElse(null);
    }

    private boolean producersEqual(PlannedOrderReportDto report, CounterpartyDto producer) {
        CounterpartyDto reportProducer = extractField(report.getProducerRouteNode(), ProducerRouteNodeDto::getProducer);

        return producer == null || Objects.equals(reportProducer, producer);
    }

    public String getEndOfThePeriodRemainsStyleClass() {
        return getEndOfThePeriodRemainsStyleClass(null);
    }

    public String getEndOfThePeriodRemainsStyleClass(CounterpartyDto producer) {
        BooleanSupplier changeSupplier = createChangeSupplier(
                () -> getEndOfThePeriodRemainsBy(producer),
                () -> getSumByProducer(producer, item -> item.getEndOfThePeriodRemains(OrderItem::getPreviousItem)));

        return highlighter.getCorrectionStyleClass(!chosenPlannedOrder.isFirstVersion(), changeSupplier);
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
     * @param mapFunction Функция преобразования в рассчитываемый объем.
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

    public String getDistributedStyleClass() {
        return getDistributedStyleClass(null);
    }

    public String getDistributedStyleClass(CounterpartyDto producer) {
        BooleanSupplier changeSupplier = createChangeSupplier(
                () -> getDistributedBy(producer),
                () -> getSumByProducer(producer, item -> item.getDistributed(OrderItem::getPreviousItem)));

        return highlighter.getCorrectionStyleClass(!chosenPlannedOrder.isFirstVersion(), changeSupplier);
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

    public String getSalesPlaceColumnStyleClass(SalesPlaceDirection direction) {
        return getSalesPlaceColumnStyleClass(null, direction, null);
    }

    public String getSalesPlaceColumnStyleClass(SalesPlaceDirection direction, String salesPlaceId) {
        return getSalesPlaceColumnStyleClass(null, direction, salesPlaceId);
    }

    public String getSalesPlaceColumnStyleClass(CounterpartyDto producer, SalesPlaceDirection direction) {
        return getSalesPlaceColumnStyleClass(producer, direction, null);
    }

    public String getSalesPlaceColumnStyleClass(CounterpartyDto producer,
                                                SalesPlaceDirection direction,
                                                String salesPlaceId) {

        BooleanSupplier changeSupplier = createChangeSupplier(
                () -> getSalesPlaceColumnSum(producer, direction, salesPlaceId),
                () -> getSalesPlaceColumnSum(producer, direction, salesPlaceId, OrderItem::getPreviousItem));

        return highlighter.getCorrectionStyleClass(!chosenPlannedOrder.isFirstVersion(), changeSupplier);
    }

    public BigDecimal getSalesPlaceColumnSum(SalesPlaceDirection direction) {
        return getSalesPlaceColumnSum(null, direction, null);
    }

    public BigDecimal getSalesPlaceColumnSum(SalesPlaceDirection direction, String salesPlaceId) {
        return getSalesPlaceColumnSum(null, direction, salesPlaceId);
    }

    public BigDecimal getSalesPlaceColumnSum(CounterpartyDto producer, SalesPlaceDirection direction) {
        return getSalesPlaceColumnSum(producer, direction, null);
    }

    public BigDecimal getSalesPlaceColumnSum(CounterpartyDto producer,
                                             SalesPlaceDirection direction,
                                             String salesPlaceId) {

        return getSalesPlaceColumnSum(producer, direction, salesPlaceId, UnaryOperator.identity());
    }

    private BigDecimal getSalesPlaceColumnSum(CounterpartyDto producer,
                                              SalesPlaceDirection direction,
                                              String salesPlaceId,
                                              UnaryOperator<OrderItem> itemExtractor) {

        return reports.stream()
                .filter(p -> producer == null || producer.equals(p.getProducerRouteNode().getProducer()))
                .map(PlannedOrderReportDto::getItemsBySalesPlaceGroup)
                .map(Map::values)
                .flatMap(Collection::stream)
                .flatMap(List::stream)
                .map(itemExtractor)
                .filter(Objects::nonNull)
                .filter(i -> i.getDirection() == direction)
                .filter(i -> salesPlaceId == null || UUID.fromString(salesPlaceId).equals(i.getSalesPlace().getId()))
                .map(OrderItem::getAmount)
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
        final PlannedOrderService plannedOrderService;
        final List<Integer> versions = new ArrayList<>();

        YearMonth period;
        int version;

        public Filters(WorkplaceSettingsHolder workplaceSettings,
                       PlannedOrderService plannedOrderService) {
            this.workplaceSettings = workplaceSettings;
            this.plannedOrderService = plannedOrderService;

            periodFilter = WorkplaceFilter.ofYearMonth("periodFilter");

            setFiltersValues();
        }

        public void setFiltersValues() {
            period = workplaceSettings.getFilterValue(periodFilter)
                    .orElseGet(YearMonth::now);

            fillVersions();
        }

        private void handleVersions() {
            getCurrentVersions();

            if (!versions.contains(version)) {
                version = getLastVersion();
            }
        }

        private void fillVersions() {
            getCurrentVersions();
            version = getLastVersion();
        }

        private void getCurrentVersions() {
            versions.clear();

            val searchCriteria = PlannedOrdersSearchCriteria.builder()
                    .cargoType(CargoType.OIL)
                    .type(PlannedOrderType.MONTH)
                    .period(period)
                    .build();

            Collection<Integer> versions = plannedOrderService.getVersions(searchCriteria);

            this.versions.addAll(versions.isEmpty()
                    ? List.of(0)
                    : versions);
        }

        private Integer getLastVersion() {
            return versions.stream()
                    .max(Integer::compareTo)
                    .orElseThrow(() -> new NoSuchElementException("No versions available"));
        }

        public void save() {
            workplaceSettings.setFilterValue(periodFilter, period);
            workplaceSettings.save();
        }

        @Override
        public void clear() {
            period = YearMonth.now();
            fillVersions();

            Ajax.oncomplete("onFiltersClear();");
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
