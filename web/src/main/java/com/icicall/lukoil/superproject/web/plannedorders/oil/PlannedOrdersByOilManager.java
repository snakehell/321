package com.icicall.lukoil.superproject.web.plannedorders.oil;

import com.icicall.ideal.idealfaces.components.datatable.ColumnModel;
import com.icicall.ideal.portal.spring.core.user.User;
import com.icicall.ideal.portal.spring.web.account.workplacesettings.WorkplaceSettingsHolder;
import com.icicall.ideal.portal.spring.web.user.AccessLevels;
import com.icicall.lukoil.superproject.application.administration.userrestrictions.UserRestrictionService;
import com.icicall.lukoil.superproject.application.cargoflows.CargoFlowService;
import com.icicall.lukoil.superproject.application.counterparties.CounterpartyService;
import com.icicall.lukoil.superproject.application.externalencodingdictionaries.ExternalEncodingDictionaryService;
import com.icicall.lukoil.superproject.application.planbatches.PlanBatchesPlanningDataQuery;
import com.icicall.lukoil.superproject.application.plannedorders.PlannedOrderService;
import com.icicall.lukoil.superproject.common.externalencoding.ExternalDescriptionsMatchingHelper;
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
import com.icicall.lukoil.superproject.common.web.plannedorders.ProducerRouteNodeDto;
import com.icicall.lukoil.superproject.common.web.plannedorders.ProducerRouteNodeGroupKey;
import com.icicall.lukoil.superproject.common.web.plannedorders.SalesPlaceDirection;
import com.icicall.lukoil.superproject.common.web.plannedorders.SettingDto;
import com.icicall.lukoil.superproject.common.web.plannedorders.SettingSalesPlaceDto;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import com.icicall.lukoil.superproject.common.web.salesplaces.SalesPlaceDto;
import com.icicall.lukoil.superproject.common.web.userrestrictions.UserRestrictionType;
import com.icicall.lukoil.superproject.common.web.userrestrictions.UserRestrictionsSearchCriteria;
import com.icicall.lukoil.superproject.web.downloadreports.plannedorders.PlannedOrderExcelExporter;
import com.icicall.lukoil.superproject.web.downloadreports.plannedorders.PlannedOrderOilPrintedFormMapper;
import com.icicall.lukoil.superproject.web.downloadreports.plannedorders.PlannedOrderOilPrintedFormValuesHolder;
import com.icicall.lukoil.superproject.web.plannedorders.PlannedOrderCopyStrategy;
import com.icicall.lukoil.superproject.web.plannedorders.PlannedOrderHighlighter;
import com.icicall.lukoil.superproject.web.plannedorders.PlannedOrderUtils;
import com.icicall.lukoil.superproject.web.plannedorders.PlannedOrdersManager;
import com.icicall.lukoil.superproject.web.utils.ToastAssistant;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.omnifaces.util.Faces;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;
import java.math.BigDecimal;
import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.Set;
import java.util.UUID;
import java.util.function.BooleanSupplier;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.UnaryOperator;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static com.icicall.lukoil.superproject.common.web.externalencodingdictionaries.ExternalEncodingDictionaryBelonging.TN;
import static com.icicall.lukoil.superproject.common.web.externalencodingdictionaries.ExternalEncodingDictionaryDocumentType.ROUTE_NODE;
import static com.icicall.lukoil.superproject.common.web.externalencodingdictionaries.ExternalEncodingDictionaryDocumentType.SALES_PLACE;
import static com.icicall.lukoil.superproject.common.web.plannedorders.ItemType.DELIVERY;
import static com.icicall.lukoil.superproject.common.web.plannedorders.ItemType.MOBILE_OIL;
import static com.icicall.lukoil.superproject.common.web.plannedorders.ItemType.ORDINARY;
import static com.icicall.lukoil.superproject.common.web.plannedorders.ItemType.START_OF_THE_PERIOD_REMAINS;
import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractField;
import static com.icicall.lukoil.superproject.common.web.utils.StringUtils.strip;
import static com.icicall.lukoil.superproject.web.plannedorders.PlannedOrderUtils.createChangeSupplier;
import static com.icicall.lukoil.superproject.web.plannedorders.PlannedOrderUtils.createSalesPlaceComparator;
import static com.icicall.lukoil.superproject.web.plannedorders.PlannedOrderUtils.showMessages;
import static com.icicall.lukoil.superproject.web.utils.Constants.COMMA;
import static java.math.BigDecimal.ZERO;

@Component
@ViewScoped
@FieldDefaults(level = AccessLevel.PRIVATE)
public class PlannedOrdersByOilManager extends PlannedOrdersManager {

    final PlannedOrderHighlighter highlighter;

    final User currentUser;

    final PlanBatchesPlanningDataQuery planBatchesPlanningDataQuery;

    final PlannedOrderOilPrintedFormMapper printedFormMapper;

    final UserRestrictionService userRestrictionService;

    Map<ProducerRouteNodeDto, List<PlanBatchPlanningDataDto>> planBatches = new HashMap<>();
    Map<ProducerRouteNodeDto, List<PlanBatchPlanningDataDto>> lastPeriodPlanBatches = new HashMap<>();

    @Getter
    List<PlannedOrderReportDto> reports = new ArrayList<>();

    @Getter
    Map<SalesPlaceDirection, Set<ColumnModel>> columns = new HashMap<>();

    public PlannedOrdersByOilManager(
            ResourceBundle messagesBundle,
            PlannedOrderService plannedOrderService,
            ResourceBundle applicationBundle,
            PlannedOrderCopyStrategy plannedOrderCopyStrategy,
            CounterpartyService counterpartyService,
            ExternalEncodingDictionaryService externalEncodingDictionaryService,
            PlannedOrderOilPrintedFormMapper printedFormMapper,
            PlannedOrderExcelExporter excelExporter,
            AccessLevels accessLevels,
            User currentUser,
            PlanBatchesPlanningDataQuery planBatchesPlanningDataQuery,
            Filters filters,
            PlannedOrderHighlighter highlighter,
            CargoFlowService cargoFlowService,
            UserRestrictionService userRestrictionService) {

        super(counterpartyService,
                cargoFlowService,
                messagesBundle,
                applicationBundle,
                plannedOrderCopyStrategy,
                plannedOrderService,
                externalEncodingDictionaryService,
                excelExporter,
                accessLevels,
                filters);
        this.currentUser = currentUser;
        this.planBatchesPlanningDataQuery = planBatchesPlanningDataQuery;
        this.highlighter = highlighter;
        this.printedFormMapper = printedFormMapper;
        this.userRestrictionService = userRestrictionService;
    }

    public int getColumnAmount(SalesPlaceDirection direction) {
        int totalColumnNumber = 1;

        return columns.containsKey(direction)
                ? columns.get(direction).size() + totalColumnNumber
                : 0;
    }

    @Override
    protected void clearCache() {
        reports.clear();
        planBatches.clear();
        lastPeriodPlanBatches.clear();
        columns.clear();
        cargoFlows.clear();
    }

    @Override
    protected void initiateMainTable() {
        reports.clear();

        fillCargoFlows();
        fillPlanBatches();
        initiateReports();
        addNewColumns();
        sortReports();
        initKeyboardNavigation();
    }

    @Override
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
        initKeyboardNavigation();
    }

    @Override
    protected List<String> getColumnsClassesForKeyboardNavigation() {
        List<String> notDynamicColumnsClasses = List.of(
                "mobile-oil-amount",
                "start-of-the-period-remains",
                "delivery-amount");
        List<String> dynamicColumnsClasses = columns.values().stream()
                .flatMap(Set::stream)
                .map(ColumnModel::getStyleClass)
                .toList();

        List<String> columnsClasses = new ArrayList<>();
        columnsClasses.addAll(dynamicColumnsClasses);
        columnsClasses.addAll(notDynamicColumnsClasses);

        return columnsClasses;
    }

    @Override
    protected void updateReports() {
        Map<ProducerRouteNodeDto, List<PlannedOrderItemDto>> existingItemsValues = new HashMap<>();

        for (var setting : chosenPlannedOrder.getSettings()) {
            setting.getProducerRouteNodes().forEach(
                    producerRouteNode -> updateReport(existingItemsValues, setting, producerRouteNode));
        }
    }

    @Override
    protected boolean isItemDisabled(PlannedOrderItemDto item) {
        return item.getType() == ORDINARY && !existsInCargoFlows(item);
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
                    val foundSalesPlaceOpt = findExistingSalesPlace(itemsBySalesPlaceGroup, groupedSalesPlace);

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
        report.setPreviousProducerRouteNode(findPreviousItemProducerRouteNodeDto(producerRouteNode));
    }

    private void fillPlanBatches() {
        val searchCriteria = new UserRestrictionsSearchCriteria(
                strip(currentUser.getUsername()), UserRestrictionType.SALES_PLACE);
        val hasSalesPlaceRestrictions = userRestrictionService.isRestrictionExists(searchCriteria);

        if (!hasSalesPlaceRestrictions) {
            if (chosenPlannedOrder != null) {
                planBatches = findPlanBatches(chosenPlannedOrder);
            }

            if (lastPeriodPlannedOrder != null) {
                lastPeriodPlanBatches = findPlanBatches(lastPeriodPlannedOrder);
            }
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

    @Override
    protected OrderItemData buildPreviousItem(PlannedOrderItemDto p) {
        return OrderItemData.builder()
                .amount(p.getAmount())
                .direction(p.getDirection())
                .salesPlace(p.getSalesPlace())
                .build();
    }

    private ProducerRouteNodeDto findPreviousItemProducerRouteNodeDto(ProducerRouteNodeDto producerRouteNode) {
        if (previousPlannedOrder == null) {
            return null;
        }

        return previousPlannedOrder.getSettings()
                .stream()
                .flatMap(setting -> setting.getProducerRouteNodes().stream())
                .filter(p -> p.equals(producerRouteNode))
                .findFirst()
                .orElse(null);
    }

    private ProducerRouteNodeDto buildProducerRouteNode(SettingDto setting, ProducerRouteNodeDto producerRouteNode) {
        val producerRouteNodeFromSetting = findProducerRouteNodeFromSetting(setting, producerRouteNode);

        ProducerRouteNodeGroupKey groupKey = new ProducerRouteNodeGroupKey(
                producerRouteNodeFromSetting.getProducer(),
                null,
                producerRouteNodeFromSetting.getSortNumber(),
                false,
                chosenPlannedOrder.getLetterDate());

        producerRouteNodeFromSetting.setProducerRouteNodeGroupKey(groupKey);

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
        reportBuilder.periodDaysNumber(chosenPlannedOrder.getPeriod().lengthOfMonth());
        reportBuilder.delivery(buildDifferentItem(existingItems, producerRouteNode, DELIVERY, setting.getProduct()));
        reportBuilder.mobileOil(buildDifferentItem(existingItems, producerRouteNode, MOBILE_OIL, setting.getProduct()));
        reportBuilder.startOfThePeriodRemains(buildDifferentItem(
                existingItems, producerRouteNode, START_OF_THE_PERIOD_REMAINS, setting.getProduct()));
        reportBuilder.previousProducerRouteNode(findPreviousItemProducerRouteNodeDto(producerRouteNode));

        reportBuilder.planBatchVolume(
                planBatches.getOrDefault(producerRouteNode, Collections.emptyList())
                        .stream()
                        .map(PlanBatchPlanningDataDto::getAmount)
                        .filter(Objects::nonNull)
                        .map(PlannedOrderUtils::setScale)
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
        SalesPlaceDto salesPlace = groupedSalesPlace.getSalesPlace();
        return ColumnModel.builder()
                .header(salesPlace.getName())
                .styleClass("style-"
                        + groupedSalesPlace.getDirection().name().toLowerCase()
                        + "-"
                        + salesPlace.getCode())
                .property(String.valueOf(salesPlace.getId()))
                .build();
    }

    private void removeUnselectedSalesPlaces() {
        reports.stream()
                .map(PlannedOrderReportDto::getItemsBySalesPlaceGroup)
                .map(Map::values)
                .flatMap(Collection::stream)
                .forEach(l -> l.removeIf(this::containedInSettings));
    }

    private void removeUnselectedProducerRouteNodes() {
        reports.removeIf(r -> containedInSettings(r.getProducerRouteNode()));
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

    private Optional<PlannedOrderItemDto> findExistingSalesPlace(
            Map<SalesPlaceDirection, List<PlannedOrderItemDto>> existingItems,
            SettingSalesPlaceDto groupedSalesPlace) {

        return existingItems.values()
                .stream()
                .flatMap(Collection::stream)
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

    @Override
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
                noMatches -> showMessages(noMatches, messagesBundle, "routeNodesWithoutExternalEncoding"),
                multiples -> showMessages(multiples, messagesBundle, "routeNodesWithMultipleExternalEncoding"));

        matchingHelper.handleMappingConflicts(
                salesPlaces,
                SalesPlaceDto::getCode,
                SalesPlaceDto::getName,
                SALES_PLACE,
                noMatches -> showMessages(noMatches, messagesBundle, "salesPlacesWithoutExternalEncoding"),
                multiples -> showMessages(multiples, messagesBundle, "salesPlacesWithMultipleExternalEncoding"));

        printedForm = printedFormMapper.mapToPrintedForm(
                new PlannedOrderOilPrintedFormValuesHolder(chosenPlannedOrder, reports, matchingHelper));

        clickHiddenDownloadButton();
    }

    private void sortReports() {
        reports = reports.stream()
                .sorted(Comparator.comparing(PlannedOrderReportDto::getProducerRouteNode))
                .collect(Collectors.toList());
    }

    @Override
    protected boolean isRequiredAmountType(PlannedOrderItemDto item) {
        return !item.getProducer().isThirdParty()
                && (item.getType() == DELIVERY || item.getType() == START_OF_THE_PERIOD_REMAINS);
    }

    @Override
    protected String resolveItemTypeBundleKey(PlannedOrderItemDto item) {
        return switch (item.getType()) {
            case DELIVERY -> "delivery";
            case START_OF_THE_PERIOD_REMAINS -> "startOfPeriodRemainsOil";
            default -> "";
        };
    }

    @Override
    protected String getEmptyAmountValidationMessage() {
        return messagesBundle.getString("nonThirdPartyItemsAmountShouldBeFilled");
    }

    @Override
    protected void fillItemsData() {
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
        return buildItem(type, producerRouteNode, null, product);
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
                .orElseGet(() -> buildOrdinaryItem(groupedSalesPlace, producerRouteNode, setting));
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
                .map(PlannedOrderUtils::setScale)
                .reduce(BigDecimal::add)
                .orElse(ZERO);

        BigDecimal startOfThePeriodRemains = lastPeriodPlannedOrder.getPlannedOrderItems()
                .stream()
                .filter(p -> Objects.equals(p.getProducer(), producerRouteNode.getProducer())
                        && Objects.equals(p.getDeparturePoint(), producerRouteNode.getDeparturePoint()))
                .filter(p -> p.getType() == START_OF_THE_PERIOD_REMAINS)
                .map(PlannedOrderItemDto::getAmount)
                .filter(Objects::nonNull)
                .map(PlannedOrderUtils::setScale)
                .reduce(BigDecimal::add)
                .orElse(ZERO);

        BigDecimal change = lastPeriodPlannedOrder.getPlannedOrderItems()
                .stream()
                .filter(p -> Objects.equals(p.getProducer(), producerRouteNode.getProducer())
                        && Objects.equals(p.getDeparturePoint(), producerRouteNode.getDeparturePoint()))
                .filter(p -> p.getType() == DELIVERY)
                .map(PlannedOrderItemDto::getAmount)
                .filter(Objects::nonNull)
                .map(PlannedOrderUtils::setScale)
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
        return getFormalizedBy(producer, p -> true);
    }

    public BigDecimal getFormalizedBy(CounterpartyDto producer, Predicate<PlannedOrderReportDto> predicate) {
        return getSumByProducer(producer, PlannedOrderReportDto::getPlanBatchVolume, predicate);
    }

    public BigDecimal getFormalizedTotal() {
        return getFormalizedBy(null, p -> true);
    }

    public BigDecimal getFormalized() {
        return getFormalizedBy(null, p -> !p.getProducerRouteNode().getProducer().isThirdParty());
    }

    public BigDecimal getAvailableResourcesBy(CounterpartyDto producer) {
        return getAvailableResourcesBy(producer, p -> true);
    }

    public BigDecimal getAvailableResourcesBy(CounterpartyDto producer, Predicate<PlannedOrderReportDto> predicate) {
        return getSumByProducer(producer, PlannedOrderReportDto::getAvailableResources, predicate);
    }

    public BigDecimal getAvailableResourcesTotal() {
        return getAvailableResourcesBy(null, p -> true);
    }

    public BigDecimal getAvailableResources() {
        return getAvailableResourcesBy(null, p -> !p.getProducerRouteNode().getProducer().isThirdParty());
    }

    public String getMobileOilStyleClass() {
        return getMobileOilStyleClass(null, p -> !p.getProducerRouteNode().getProducer().isThirdParty());
    }

    public String getMobileOilStyleClass(CounterpartyDto producer, Predicate<PlannedOrderReportDto> predicate) {
        BooleanSupplier changeSupplier = createChangeSupplier(
                () -> getMobileOilBy(producer, predicate),
                () -> getAmountByProducer(producer,
                        PlannedOrderReportDto::getMobileOil,
                        OrderItem::getPreviousItem,
                        predicate));

        return highlighter.getCorrectionStyleClass(!chosenPlannedOrder.isFirstVersion(), changeSupplier);
    }

    public String getMobileOilTotalStyleClass() {
        return getMobileOilTotalStyleClass(null);
    }

    public String getMobileOilTotalStyleClass(CounterpartyDto producer) {
        return getMobileOilStyleClass(producer, p -> true);
    }

    public BigDecimal getMobileOilBy(CounterpartyDto producer) {
        return getMobileOilBy(producer, p -> true);
    }

    public BigDecimal getMobileOilBy(CounterpartyDto producer, Predicate<PlannedOrderReportDto> predicate) {
        return getAmountByProducer(producer,
                PlannedOrderReportDto::getMobileOil,
                UnaryOperator.identity(),
                predicate);
    }

    public BigDecimal getMobileOilTotal() {
        return getMobileOilBy(null, p -> true);
    }

    public BigDecimal getMobileOil() {
        return getMobileOilBy(null, p -> !p.getProducerRouteNode().getProducer().isThirdParty());
    }

    public String getStartOfThePeriodRemainsStyleClass() {
        return getStartOfThePeriodRemainsStyleClass(null,
                p -> !p.getProducerRouteNode().getProducer().isThirdParty());
    }

    public String getStartOfThePeriodRemainsStyleClass(CounterpartyDto producer,
                                                       Predicate<PlannedOrderReportDto> predicate) {
        BooleanSupplier changeSupplier = createChangeSupplier(
                () -> getStartOfThePeriodRemainsBy(producer, predicate),
                () -> getAmountByProducer(producer,
                        PlannedOrderReportDto::getStartOfThePeriodRemains,
                        OrderItem::getPreviousItem,
                        predicate));

        return highlighter.getCorrectionStyleClass(!chosenPlannedOrder.isFirstVersion(), changeSupplier);
    }

    public String getStartOfThePeriodRemainsTotalStyleClass() {
        return getStartOfThePeriodRemainsTotalStyleClass(null);
    }

    public String getStartOfThePeriodRemainsTotalStyleClass(CounterpartyDto producer) {
        return getStartOfThePeriodRemainsStyleClass(producer, p -> true);
    }

    public BigDecimal getStartOfThePeriodRemainsBy(CounterpartyDto producer) {
        return getStartOfThePeriodRemainsBy(producer, p -> true);
    }

    public BigDecimal getStartOfThePeriodRemainsBy(CounterpartyDto producer,
                                                   Predicate<PlannedOrderReportDto> predicate) {
        return getAmountByProducer(producer,
                PlannedOrderReportDto::getStartOfThePeriodRemains,
                UnaryOperator.identity(),
                predicate);
    }

    public BigDecimal getStartOfThePeriodRemains() {
        return getStartOfThePeriodRemainsBy(null, p -> !p.getProducerRouteNode().getProducer().isThirdParty());
    }

    public BigDecimal getStartOfThePeriodRemainsTotal() {
        return getStartOfThePeriodRemainsBy(null, p -> true);
    }

    public String getDeliveryStyleClass() {
        return getDeliveryStyleClass(null, p -> !p.getProducerRouteNode().getProducer().isThirdParty());
    }

    public String getDeliveryStyleClass(CounterpartyDto producer, Predicate<PlannedOrderReportDto> predicate) {
        BooleanSupplier changeSupplier = createChangeSupplier(
                () -> getDeliveryBy(producer, predicate),
                () -> getAmountByProducer(producer,
                        PlannedOrderReportDto::getDelivery,
                        OrderItem::getPreviousItem,
                        predicate));

        return highlighter.getCorrectionStyleClass(!chosenPlannedOrder.isFirstVersion(), changeSupplier);
    }

    public String getDeliveryTotalStyleClass() {
        return getDeliveryTotalStyleClass(null);
    }

    public String getDeliveryTotalStyleClass(CounterpartyDto producer) {
        return getDeliveryStyleClass(producer, p -> true);
    }

    public BigDecimal getDeliveryBy(CounterpartyDto producer) {
        return getDeliveryBy(producer, p -> true);
    }

    public BigDecimal getDeliveryBy(CounterpartyDto producer, Predicate<PlannedOrderReportDto> predicate) {
        return getAmountByProducer(producer, PlannedOrderReportDto::getDelivery, UnaryOperator.identity(), predicate);
    }

    public BigDecimal getDeliveryTotal() {
        return getDeliveryBy(null, p -> true);
    }

    public BigDecimal getDelivery() {
        return getDeliveryBy(null, p -> !p.getProducerRouteNode().getProducer().isThirdParty());
    }

    /**
     * Метод для подсчета суммы объемов для колонок, где объемы заполняются.
     * @param producer Производитель, для которого рассчитывается значение.
     * @param mapFunction Функция преобразования в необходимый вид элементов заявки.
     * @param itemExtractor Оператор получения текущего/предыдущего значения ячейки.
     * @param predicate Предикат для фильтрации третьих лиц.
     */
    private BigDecimal getAmountByProducer(CounterpartyDto producer,
                                           Function<PlannedOrderReportDto, PlannedOrderItemDto> mapFunction,
                                           UnaryOperator<OrderItem> itemExtractor,
                                           Predicate<PlannedOrderReportDto> predicate) {
        return reports.stream()
                .filter(report -> producersEqual(report, producer))
                .filter(predicate)
                .map(mapFunction)
                .filter(Objects::nonNull)
                .map(itemExtractor)
                .filter(Objects::nonNull)
                .map(OrderItem::getAmount)
                .filter(Objects::nonNull)
                .map(PlannedOrderUtils::setScale)
                .reduce(BigDecimal::add)
                .orElse(null);
    }

    private boolean producersEqual(PlannedOrderReportDto report, CounterpartyDto producer) {
        CounterpartyDto reportProducer = extractField(report.getProducerRouteNode(), ProducerRouteNodeDto::getProducer);

        return producer == null || Objects.equals(reportProducer, producer);
    }

    public String getEndOfThePeriodRemainsStyleClass() {
        return getEndOfThePeriodRemainsStyleClass(null, p -> !p.getProducerRouteNode().getProducer().isThirdParty());
    }

    public String getEndOfThePeriodRemainsStyleClass(CounterpartyDto producer,
                                                     Predicate<PlannedOrderReportDto> predicate) {
        BooleanSupplier changeSupplier = createChangeSupplier(
                () -> getEndOfThePeriodRemainsBy(producer, predicate),
                () -> getSumByProducer(producer,
                        PlannedOrderReportDto::getEndOfThePeriodRemainsPreviousValue, predicate));

        return highlighter.getCorrectionStyleClass(!chosenPlannedOrder.isFirstVersion(), changeSupplier);
    }

    public String getEndOfThePeriodRemainsTotalStyleClass() {
        return getEndOfThePeriodRemainsTotalStyleClass(null);
    }

    public String getEndOfThePeriodRemainsTotalStyleClass(CounterpartyDto producer) {
        return getEndOfThePeriodRemainsStyleClass(producer, p -> true);
    }

    public BigDecimal getEndOfThePeriodRemainsBy(CounterpartyDto producer) {
        return getEndOfThePeriodRemainsBy(producer, p -> true);
    }

    public BigDecimal getEndOfThePeriodRemainsBy(CounterpartyDto producer, Predicate<PlannedOrderReportDto> predicate) {
        return getSumByProducer(producer, PlannedOrderReportDto::getEndOfThePeriodRemains, predicate);
    }

    public BigDecimal getEndOfThePeriodRemainsTotal() {
        return getEndOfThePeriodRemainsBy(null, p -> true);
    }

    public BigDecimal getEndOfThePeriodRemains() {
        return getEndOfThePeriodRemainsBy(null, p -> !p.getProducerRouteNode().getProducer().isThirdParty());
    }

    /**
     * Метод для подсчета суммы объемов для колонок, где объемы не заполняются,а рассчитываются по формулам.
     * @param producer Производитель, для которого рассчитывается значение.
     * @param mapFunction Функция преобразования в рассчитываемый объем.
     * @param predicate Предикат для фильтрации третьих лиц.
     */
    private BigDecimal getSumByProducer(CounterpartyDto producer,
                                        Function<PlannedOrderReportDto, BigDecimal> mapFunction,
                                        Predicate<PlannedOrderReportDto> predicate) {
        return reports.stream()
                .filter(report -> producersEqual(report, producer))
                .filter(predicate)
                .map(mapFunction)
                .filter(Objects::nonNull)
                .map(PlannedOrderUtils::setScale)
                .reduce(BigDecimal::add)
                .orElse(null);
    }

    public String getDistributedStyleClass() {
        return getDistributedStyleClass(null, p -> !p.getProducerRouteNode().getProducer().isThirdParty());
    }

    public String getDistributedStyleClass(CounterpartyDto producer, Predicate<PlannedOrderReportDto> predicate) {
        BooleanSupplier changeSupplier = createChangeSupplier(
                () -> getDistributedBy(producer, predicate),
                () -> getSumByProducer(producer, item -> item.getDistributed(OrderItem::getPreviousItem), predicate));

        return highlighter.getCorrectionStyleClass(!chosenPlannedOrder.isFirstVersion(), changeSupplier);
    }

    public String getDistributedTotalStyleClass() {
        return getDistributedTotalStyleClass(null);
    }

    public String getDistributedTotalStyleClass(CounterpartyDto producer) {
        return getDistributedStyleClass(producer, p -> true);
    }

    public BigDecimal getDistributedBy(CounterpartyDto producer) {
        return getDistributedBy(producer, p -> true);
    }

    public BigDecimal getDistributedBy(CounterpartyDto producer, Predicate<PlannedOrderReportDto> predicate) {
        return getSumByProducer(producer, PlannedOrderReportDto::getDistributed, predicate);
    }

    public BigDecimal getDistributedTotal() {
        return getDistributedBy(null, p -> true);
    }

    public BigDecimal getDistributed() {
        return getDistributedBy(null, p -> !p.getProducerRouteNode().getProducer().isThirdParty());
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
        return getSalesPlaceColumnStyleClass(null, direction, null,
                p -> !p.getProducerRouteNode().getProducer().isThirdParty());
    }

    public String getSalesPlaceColumnStyleClass(SalesPlaceDirection direction, String salesPlaceId) {
        return getSalesPlaceColumnStyleClass(null, direction, salesPlaceId,
                p -> !p.getProducerRouteNode().getProducer().isThirdParty());
    }

    public String getSalesPlaceColumnStyleClass(CounterpartyDto producer,
                                                SalesPlaceDirection direction,
                                                String salesPlaceId,
                                                Predicate<PlannedOrderReportDto> predicate) {

        BooleanSupplier changeSupplier = createChangeSupplier(
                () -> getSalesPlaceColumnSum(producer, direction, salesPlaceId, predicate),
                () -> getSalesPlaceColumnSum(producer, direction, salesPlaceId, OrderItem::getPreviousItem, predicate));

        return highlighter.getCorrectionStyleClass(!chosenPlannedOrder.isFirstVersion(), changeSupplier);
    }

    public String getSalesPlaceColumnTotalStyleClass(SalesPlaceDirection direction) {
        return getSalesPlaceColumnTotalStyleClass(null, direction, null);
    }

    public String getSalesPlaceColumnTotalStyleClass(SalesPlaceDirection direction, String salesPlaceId) {
        return getSalesPlaceColumnTotalStyleClass(null, direction, salesPlaceId);
    }

    public String getSalesPlaceColumnTotalStyleClass(CounterpartyDto producer, SalesPlaceDirection direction) {
        return getSalesPlaceColumnTotalStyleClass(producer, direction, null);
    }

    public String getSalesPlaceColumnTotalStyleClass(CounterpartyDto producer,
                                                     SalesPlaceDirection direction,
                                                     String salesPlaceId) {
        return getSalesPlaceColumnStyleClass(producer, direction, salesPlaceId, p -> true);
    }

    public BigDecimal getSalesPlaceColumnSumTotal(SalesPlaceDirection direction) {
        return getSalesPlaceColumnSum(direction, p -> true);
    }

    public BigDecimal getSalesPlaceColumnSumTotal(SalesPlaceDirection direction, String salesPlaceId) {
        return getSalesPlaceColumnSum(direction, salesPlaceId, p -> true);
    }

    public BigDecimal getSalesPlaceColumnSum(SalesPlaceDirection direction) {
        return getSalesPlaceColumnSum(direction,
                p -> !p.getProducerRouteNode().getProducer().isThirdParty());
    }

    public BigDecimal getSalesPlaceColumnSum(SalesPlaceDirection direction, String salesPlaceId) {
        return getSalesPlaceColumnSum(direction, salesPlaceId,
                p -> !p.getProducerRouteNode().getProducer().isThirdParty());
    }

    public BigDecimal getSalesPlaceColumnSum(SalesPlaceDirection direction,
                                             Predicate<PlannedOrderReportDto> predicate) {
        return getSalesPlaceColumnSum(null, direction, null, UnaryOperator.identity(), predicate);
    }

    public BigDecimal getSalesPlaceColumnSum(SalesPlaceDirection direction,
                                             String salesPlaceId,
                                             Predicate<PlannedOrderReportDto> predicate) {
        return getSalesPlaceColumnSum(null, direction, salesPlaceId, UnaryOperator.identity(), predicate);
    }

    public BigDecimal getSalesPlaceColumnSum(CounterpartyDto producer, SalesPlaceDirection direction) {
        return getSalesPlaceColumnSum(producer, direction, p -> true);
    }

    public BigDecimal getSalesPlaceColumnSum(CounterpartyDto producer,
                                             SalesPlaceDirection direction,
                                             Predicate<PlannedOrderReportDto> predicate) {
        return getSalesPlaceColumnSum(producer, direction, null, UnaryOperator.identity(), predicate);
    }

    public BigDecimal getSalesPlaceColumnSum(CounterpartyDto producer,
                                             SalesPlaceDirection direction,
                                             String salesPlaceId) {

        return getSalesPlaceColumnSum(producer, direction, salesPlaceId, UnaryOperator.identity(), p -> true);
    }

    public BigDecimal getSalesPlaceColumnSum(CounterpartyDto producer,
                                             SalesPlaceDirection direction,
                                             String salesPlaceId,
                                             Predicate<PlannedOrderReportDto> predicate) {
        return getSalesPlaceColumnSum(producer, direction, salesPlaceId, UnaryOperator.identity(), predicate);
    }

    public BigDecimal getSalesPlaceColumnSum(CounterpartyDto producer,
                                             SalesPlaceDirection direction,
                                             String salesPlaceId,
                                             UnaryOperator<OrderItem> itemExtractor) {
        return getSalesPlaceColumnSum(producer, direction, salesPlaceId, itemExtractor, p -> true);
    }

    private BigDecimal getSalesPlaceColumnSum(CounterpartyDto producer,
                                              SalesPlaceDirection direction,
                                              String salesPlaceId,
                                              UnaryOperator<OrderItem> itemExtractor,
                                              Predicate<PlannedOrderReportDto> predicate) {
        return reports.stream()
                .filter(p -> producer == null || producer.equals(p.getProducerRouteNode().getProducer()))
                .filter(predicate)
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
                .map(PlannedOrderUtils::setScale)
                .reduce(BigDecimal::add)
                .orElse(null);
    }

    @Override
    public void save() {
        String salesPlacesFieldsValidationResult = validateAmountsInSalesPlacesFields();

        if (salesPlacesFieldsValidationResult != null) {
            ToastAssistant.showError(salesPlacesFieldsValidationResult);
            Faces.validationFailed();
            return;
        }

        super.save();
    }

    private String validateAmountsInSalesPlacesFields() {
        val itemsBySalesPlace = reports.stream()
                .flatMap(report -> report.getItemsBySalesPlaceGroup().values().stream())
                .flatMap(Collection::stream)
                .collect(Collectors.groupingBy(PlannedOrderItemDto::getSalesPlace));

        List<String> invalidSalesPlaces = getInvalidSalesPlaces(itemsBySalesPlace);

        if (invalidSalesPlaces.isEmpty()) {
            return null;
        }

        String salesPlacesNames = String.join(COMMA, invalidSalesPlaces);
        return MessageFormat.format(
                messagesBundle.getString("eachSalesPlaceColumnMustHaveAtLeastOneFieldFilledIn"), salesPlacesNames);
    }

    private List<String> getInvalidSalesPlaces(Map<SalesPlaceDto, List<PlannedOrderItemDto>> itemsBySalesPlace) {
        return itemsBySalesPlace.entrySet()
                .stream()
                .filter(entry -> entry.getValue()
                        .stream()
                        .noneMatch(item -> item.getAmount() != null))
                .map(entry -> entry.getKey().getName())
                .toList();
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
            super(workplaceSettings, plannedOrderService, currentUser, CargoType.OIL);
        }
    }
}
