package com.icicall.lukoil.superproject.web.downloadreports.plannedorders;

import com.icicall.lukoil.superproject.common.utils.DateUtils;
import com.icicall.lukoil.superproject.common.web.plannedorders.OrderItem;
import com.icicall.lukoil.superproject.common.web.plannedorders.OrderItemData;
import com.icicall.lukoil.superproject.common.web.plannedorders.SalesPlaceDirection;
import com.icicall.lukoil.superproject.common.web.utils.BigDecimalUtils;
import com.icicall.lukoil.superproject.web.plannedorders.PlannedOrderUtils;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Value;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.UnaryOperator;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.common.utils.Constants.THOUSAND;
import static com.icicall.lukoil.superproject.common.utils.DateUtils.convertMonthToVerbal;
import static com.icicall.lukoil.superproject.common.utils.DateUtils.convertToNominativeCase;
import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractField;
import static com.icicall.lukoil.superproject.web.plannedorders.PlannedOrderUtils.createChangeSupplier;
import static com.icicall.lukoil.superproject.web.plannedorders.PlannedOrderUtils.isValueChanged;
import static com.icicall.lukoil.superproject.web.utils.Constants.SEMICOLON;
import static com.icicall.lukoil.superproject.web.utils.FormatUtils.formatDecimalValue;

@Value
public class PlannedOrderOilPrintedForm implements PlannedOrderPrintedForm {

    /**
     * Номер заявки.
     */
    String outgoingNumber;

    /**
     * Дата заявки.
     */
    LocalDate letterDate;

    /**
     * Номер заявки (изм.).
     */
    String changedOutgoingNumber;

    /**
     * Дата заявки (изм.).
     */
    LocalDate changedDate;

    /**
     * Версия заявки.
     */
    int changeNumber;

    /**
     * Признак корректировки.
     */
    boolean correction;

    /**
     * Адресат.
     */
    String addressee;

    /**
     * Период.
     */
    YearMonth period;

    /**
     * Грузоотправитель.
     */
    String consignor;

    /**
     * Контракт.
     */
    PlannedOrderTransportationContract transportationContract;

    /**
     * Подписант.
     */
    String signatory;

    /**
     * Номер доверенности.
     */
    String authorityDocumentNumber;

    /**
     * Дата доверенности.
     */
    LocalDate authorityDocumentDate;

    /**
     * Исполнители.
     */
    String executors;

    /**
     * Список производителей.
     */
    List<Producer> producers;

    /**
     * Соответствие направления и районов сбыта.
     */
    EnumMap<SalesPlaceDirection, List<SalesPlace>> salesPlaces;

    /**
     * Список комментариев.
     */
    List<String> comments;

    /**
     * Список, размер которого соответствует общему количеству элементов во всех районах сбыта
     * (включая дополнительный сдвиг на количество направлений).
     * Заполнен нулями по-умолчанию.
     *
     * <p>Используется для вычисления расположения полей на печатной форме.
     */
    List<Integer> shiftAmountSizedList = new ArrayList<>();

    @Override
    public int getTotalRowsCount() {
        final int defaultRowsCount = 35;

        int additionalTableRowsCount = producers.stream()
                .filter(p -> !p.isThirdParty())
                .mapToInt(p -> 1 + p.getRouteNodes().size())
                .sum();

        int thirdPartySalesPlacesCount = getThirdPartySalesPlaceDistribution().size();
        int commentsCount = comments.size();

        return defaultRowsCount + additionalTableRowsCount + thirdPartySalesPlacesCount + commentsCount;
    }

    @Override
    public int getTotalColumnsCount() {
        final int defaultColumnsCount = 4;
        return shiftAmountSizedList.size() + defaultColumnsCount;
    }

    @Override
    public String getSheetName() {
        return convertMonthToVerbal(period.getMonth()).toUpperCase();
    }

    @Override
    public String getTemplatePath() {
        return "/META-INF/resources/exceltemplates/plannedOrderOilTemplate.xlsx";
    }

    @Override
    public String getFileNameBundleKey() {
        return correction
                ? "plannedOrderOilCorrection"
                : "plannedOrderOil";
    }

    @SuppressWarnings("unused")
    public String getFormattedPeriod() {
        return convertToNominativeCase(period).toUpperCase();
    }

    @SuppressWarnings("unused")
    public List<Integer> getThousandTonnesShiftList() {
        int totalShiftSize = shiftAmountSizedList.size();

        return Collections.nCopies(totalShiftSize - getLastGroupSize(), 0);
    }

    public int getLastGroupSize() {
        return salesPlaces.values()
                .stream()
                .reduce((first, second) -> second)
                .map(List::size)
                .orElseThrow(() -> new IllegalStateException("Empty direction map"));
    }

    @SuppressWarnings("unused")
    public String getDirectionLabel(SalesPlaceDirection direction) {
        return switch (direction) {
            case INTERNAL_MARKET -> getBundle().getString("internalMarketDelivery");
            case EAEU -> getBundle().getString("eaeuDelivery");
            case EXPORT -> getBundle().getString("exportDelivery");
            case OTHERS -> getBundle().getString("othersDelivery");
            default -> throw new IllegalArgumentException("Unsupported direction: " + direction);
        };
    }

    @SuppressWarnings("unused")
    public String getDirectionTotalLabel(SalesPlaceDirection direction) {
        return switch (direction) {
            case INTERNAL_MARKET -> getBundle().getString("internalMarketDeliveryTotal");
            case EAEU -> getBundle().getString("eaeuDeliveryTotal");
            case EXPORT -> getBundle().getString("exportDeliveryTotal");
            case OTHERS -> getBundle().getString("othersDeliveryTotal");
            default -> throw new IllegalArgumentException("Unsupported direction: " + direction);
        };
    }

    @SuppressWarnings("unused")
    public List<Producer> getProducers() {
        return getProducers(p -> !p.isThirdParty());
    }

    private List<Producer> getProducers(Predicate<Producer> predicate) {
        return producers.stream()
                .filter(predicate)
                .toList();
    }

    @SuppressWarnings("unused")
    public String dateFormat(LocalDate date) {
        if (date != null) {
            return DateUtils.getDateFormatter().format(date);
        }

        return null;
    }

    public BigDecimal getStartOfThePeriodRemains(PlannedOrderOilPrintedForm.Producer producer) {
        return getTotal(producer, p -> !p.isThirdParty(), RouteNode::getStartOfThePeriodRemains);
    }

    @SuppressWarnings("unused")
    public BigDecimal getStartOfThePeriodRemains() {
        return getStartOfThePeriodRemains(null);
    }

    @SuppressWarnings("unused")
    public BigDecimal getStartOfThePeriodRemainsTotal() {
        return getTotal(null, p -> true, RouteNode::getStartOfThePeriodRemains);
    }

    @SuppressWarnings("unused")
    public boolean isStartOfThePeriodRemainsChanged(PlannedOrderOilPrintedForm.Producer producer) {
        return isTotalValueChanged(producer, RouteNode::getStartOfThePeriodRemains, true);
    }

    @SuppressWarnings("unused")
    public boolean isStartOfThePeriodRemainsChanged() {
        return isTotalValueChanged(null, RouteNode::getStartOfThePeriodRemains, true);
    }

    @SuppressWarnings("unused")
    public boolean isStartOfThePeriodRemainsTotalChanged() {
        return isTotalValueChanged(null, RouteNode::getStartOfThePeriodRemains, false);
    }

    public BigDecimal getDelivery(PlannedOrderOilPrintedForm.Producer producer) {
        return getTotal(producer, p -> !p.isThirdParty(), RouteNode::getDelivery);
    }

    @SuppressWarnings("unused")
    public BigDecimal getDelivery() {
        return getDelivery(null);
    }

    @SuppressWarnings("unused")
    public BigDecimal getDeliveryTotal() {
        return getTotal(null, p -> true, RouteNode::getDelivery);
    }

    @SuppressWarnings("unused")
    public boolean isDeliveryChanged(PlannedOrderOilPrintedForm.Producer producer) {
        return isTotalValueChanged(producer, RouteNode::getDelivery, true);
    }

    @SuppressWarnings("unused")
    public boolean isDeliveryChanged() {
        return isTotalValueChanged(null, RouteNode::getDelivery, true);
    }

    @SuppressWarnings("unused")
    public boolean isDeliveryTotalChanged() {
        return isTotalValueChanged(null, RouteNode::getDelivery, false);
    }

    public BigDecimal getEndOfThePeriodRemains(PlannedOrderOilPrintedForm.Producer producer) {
        return getTotal(producer, p -> !p.isThirdParty(), RouteNode::getEndOfThePeriodRemains);
    }

    @SuppressWarnings("unused")
    public BigDecimal getEndOfThePeriodRemains() {
        return getEndOfThePeriodRemains(null);
    }

    @SuppressWarnings("unused")
    public BigDecimal getEndOfThePeriodRemainsTotal() {
        return getTotal(null, p -> true, RouteNode::getEndOfThePeriodRemains);
    }

    @SuppressWarnings("unused")
    public boolean isEndOfThePeriodRemainsChanged(PlannedOrderOilPrintedForm.Producer producer) {
        return isTotalValueChanged(producer, RouteNode::getEndOfThePeriodRemains, true);
    }

    @SuppressWarnings("unused")
    public boolean isEndOfThePeriodRemainsChanged() {
        return isTotalValueChanged(null, RouteNode::getEndOfThePeriodRemains, true);
    }

    @SuppressWarnings("unused")
    public boolean isEndOfThePeriodRemainsTotalChanged() {
        return isTotalValueChanged(null, RouteNode::getDelivery, false);
    }

    public BigDecimal getDistributed(PlannedOrderOilPrintedForm.Producer producer) {
        return getTotal(producer, p -> !p.isThirdParty(), RouteNode::getDistributed);
    }

    @SuppressWarnings("unused")
    public BigDecimal getDistributed() {
        return getDistributed(null);
    }

    @SuppressWarnings("unused")
    public BigDecimal getDistributedTotal() {
        return getTotal(null, p -> true, RouteNode::getDistributed);
    }

    @SuppressWarnings("unused")
    public boolean isDistributedChanged(PlannedOrderOilPrintedForm.Producer producer) {
        return isTotalValueChanged(producer, RouteNode::getDistributed, true);
    }

    @SuppressWarnings("unused")
    public boolean isDistributedChanged() {
        return isTotalValueChanged(null, RouteNode::getDistributed, true);
    }

    @SuppressWarnings("unused")
    public boolean isDistributedTotalChanged() {
        return isTotalValueChanged(null, RouteNode::getDistributed, false);
    }

    private BigDecimal getTotal(PlannedOrderOilPrintedForm.Producer producer,
                                Predicate<PlannedOrderOilPrintedForm.Producer> predicate,
                                Function<PlannedOrderOilPrintedForm.RouteNode, OrderItemData> mapFunction) {

        return producers.stream()
                .filter(p -> producer == null || Objects.equals(p, producer))
                .filter(predicate)
                .flatMap(p -> p.getRouteNodes().stream())
                .map(mapFunction)
                .filter(Objects::nonNull)
                .map(OrderItemData::getAmount)
                .filter(Objects::nonNull)
                .map(PlannedOrderUtils::setScale)
                .reduce(BigDecimal::add)
                .map(this::getConvertedValue)
                .orElse(null);
    }

    private BigDecimal getTotal(PlannedOrderOilPrintedForm.Producer producer,
                                Predicate<PlannedOrderOilPrintedForm.Producer> predicate,
                                Function<PlannedOrderOilPrintedForm.RouteNode, OrderItemData> mapFunction,
                                UnaryOperator<OrderItem> itemExtractor) {

        return producers.stream()
                .filter(p -> producer == null || Objects.equals(p, producer))
                .filter(predicate)
                .flatMap(p -> p.getRouteNodes().stream())
                .map(mapFunction)
                .filter(Objects::nonNull)
                .map(itemExtractor)
                .filter(Objects::nonNull)
                .map(OrderItem::getAmount)
                .filter(Objects::nonNull)
                .map(PlannedOrderUtils::setScale)
                .reduce(BigDecimal::add)
                .map(this::getConvertedValue)
                .orElse(null);
    }

    private boolean isTotalValueChanged(PlannedOrderOilPrintedForm.Producer producer,
                                        Function<PlannedOrderOilPrintedForm.RouteNode, OrderItemData> itemExtractor,
                                        boolean excludeThirdParty) {

        Predicate<PlannedOrderOilPrintedForm.Producer> producerPredicate = resolveProducerPredicate(excludeThirdParty);

        return isValueChanged(correction,
                createChangeSupplier(
                        () -> getTotal(producer,
                                producerPredicate,
                                itemExtractor,
                                UnaryOperator.identity()),
                        () -> getTotal(producer,
                                producerPredicate,
                                itemExtractor,
                                OrderItem::getPreviousItem)));
    }

    @SuppressWarnings("unused")
    public BigDecimal getDirectionDistribution(SalesPlaceDirection salesPlaceDirection,
                                               PlannedOrderOilPrintedForm.Producer producer) {

        return getDistribution(producer,
                null,
                salesPlaceDirection,
                null,
                p -> !p.isThirdParty(),
                UnaryOperator.identity());
    }

    @SuppressWarnings("unused")
    public BigDecimal getDirectionDistribution(SalesPlaceDirection salesPlaceDirection) {
        return getDistribution(null,
                null,
                salesPlaceDirection,
                null,
                p -> !p.isThirdParty(),
                UnaryOperator.identity());
    }

    @SuppressWarnings("unused")
    public BigDecimal getDirectionDistribution(PlannedOrderOilPrintedForm.Producer producer,
                                               PlannedOrderOilPrintedForm.SalesPlace salesPlace) {
        return getDistribution(producer,
                null,
                null,
                salesPlace.getId(),
                p -> !p.isThirdParty(),
                UnaryOperator.identity());
    }

    @SuppressWarnings("unused")
    public BigDecimal getDirectionDistribution(PlannedOrderOilPrintedForm.SalesPlace salesPlace) {
        return getDistribution(null,
                null,
                null,
                salesPlace.getId(),
                p -> !p.isThirdParty(),
                UnaryOperator.identity());
    }

    @SuppressWarnings("unused")
    public BigDecimal getDirectionDistribution(SalesPlaceDirection salesPlaceDirection,
                                               PlannedOrderOilPrintedForm.RouteNode routeNode) {
        return getDistribution(null,
                routeNode,
                salesPlaceDirection,
                null,
                p -> !p.isThirdParty(),
                UnaryOperator.identity());
    }

    @SuppressWarnings("unused")
    public BigDecimal getDirectionDistributionTotal(SalesPlaceDirection salesPlaceDirection) {
        return getDistribution(null,
                null,
                salesPlaceDirection,
                null,
                p -> true,
                UnaryOperator.identity());
    }

    @SuppressWarnings("unused")
    public BigDecimal getDirectionDistributionTotal(PlannedOrderOilPrintedForm.SalesPlace salesPlace) {
        return getDistribution(null,
                null,
                null,
                salesPlace.getId(),
                p -> true,
                UnaryOperator.identity());
    }

    @SuppressWarnings("unused")
    public boolean isDirectionDistributionChanged(SalesPlaceDirection salesPlaceDirection,
                                                  PlannedOrderOilPrintedForm.Producer producer,
                                                  PlannedOrderOilPrintedForm.SalesPlace salesPlace) {

        return isDirectionDistributionChanged(salesPlaceDirection, producer, null, salesPlace, true);
    }

    @SuppressWarnings("unused")
    public boolean isDirectionDistributionChanged(SalesPlaceDirection salesPlaceDirection,
                                                  PlannedOrderOilPrintedForm.SalesPlace salesPlace) {

        return isDirectionDistributionChanged(salesPlaceDirection, null, null, salesPlace, true);
    }

    @SuppressWarnings("unused")
    public boolean isDirectionDistributionChanged(SalesPlaceDirection salesPlaceDirection,
                                                  PlannedOrderOilPrintedForm.Producer producer) {

        return isDirectionDistributionChanged(salesPlaceDirection, producer, null, null, true);
    }

    @SuppressWarnings("unused")
    public boolean isDirectionDistributionChanged(SalesPlaceDirection salesPlaceDirection,
                                                  PlannedOrderOilPrintedForm.RouteNode routeNode) {

        return isDirectionDistributionChanged(salesPlaceDirection, null, routeNode, null, true);
    }

    @SuppressWarnings("unused")
    public boolean isDirectionDistributionChanged(SalesPlaceDirection salesPlaceDirection) {
        return isDirectionDistributionChanged(salesPlaceDirection, null, null, null, true);
    }

    private boolean isDirectionDistributionChanged(SalesPlaceDirection salesPlaceDirection,
                                                   PlannedOrderOilPrintedForm.Producer producer,
                                                   PlannedOrderOilPrintedForm.RouteNode routeNode,
                                                   PlannedOrderOilPrintedForm.SalesPlace salesPlace,
                                                   boolean excludeThirdParty) {

        Predicate<PlannedOrderOilPrintedForm.Producer> producerPredicate = resolveProducerPredicate(excludeThirdParty);

        return isValueChanged(correction,
                createChangeSupplier(
                        () -> getDistribution(producer,
                                routeNode,
                                salesPlaceDirection,
                                extractField(salesPlace, SalesPlace::getId),
                                producerPredicate,
                                UnaryOperator.identity()),
                        () -> getDistribution(producer,
                                routeNode,
                                salesPlaceDirection,
                                extractField(salesPlace, SalesPlace::getId),
                                producerPredicate,
                                OrderItem::getPreviousItem)));
    }

    @SuppressWarnings("unused")
    public boolean isDirectionDistributionTotalChanged(SalesPlaceDirection salesPlaceDirection) {
        return isDirectionDistributionChanged(salesPlaceDirection, null, null, null, false);
    }

    @SuppressWarnings("unused")
    public boolean isDirectionDistributionTotalChanged(SalesPlaceDirection salesPlaceDirection,
                                                       PlannedOrderOilPrintedForm.SalesPlace salesPlace) {

        return isDirectionDistributionChanged(salesPlaceDirection, null, null, salesPlace, false);
    }

    private Predicate<PlannedOrderOilPrintedForm.Producer> resolveProducerPredicate(boolean excludeThirdParty) {
        return excludeThirdParty
                ? p -> !p.isThirdParty()
                : p -> true;
    }

    private BigDecimal getDistribution(PlannedOrderOilPrintedForm.Producer producer,
                                       PlannedOrderOilPrintedForm.RouteNode routeNode,
                                       SalesPlaceDirection direction,
                                       UUID salesPlaceId,
                                       Predicate<PlannedOrderOilPrintedForm.Producer> producerPredicate,
                                       UnaryOperator<OrderItem> itemExtractor) {

        return producers.stream()
                .filter(p -> producer == null || Objects.equals(p, producer))
                .filter(producerPredicate)
                .flatMap(p -> p.getRouteNodes().stream())
                .filter(rn -> routeNode == null || Objects.equals(rn, routeNode))
                .flatMap(rn -> rn.getSalesPlaceValues().values().stream())
                .map(itemExtractor)
                .filter(Objects::nonNull)
                .filter(i -> direction == null || i.getDirection() == direction)
                .filter(i -> salesPlaceId == null || salesPlaceId.equals(i.getSalesPlace().getId()))
                .map(OrderItem::getAmount)
                .filter(Objects::nonNull)
                .map(PlannedOrderUtils::setScale)
                .reduce(BigDecimal::add)
                .map(this::getConvertedValue)
                .orElse(null);
    }

    public BigDecimal getConvertedValue(BigDecimal value) {
        if (value == null) {
            return null;
        }
        return value.divide(THOUSAND, 3, RoundingMode.HALF_UP);
    }

    @SuppressWarnings("unused")
    public List<String> getThirdPartySalesPlaceDistribution() {
        return salesPlaces.values()
                .stream()
                .flatMap(Collection::stream)
                .filter(sp -> sp.getStarCount() > 0)
                .sorted(Comparator.comparing(SalesPlace::getStarCount))
                .map(this::buildThirdPartySalesPlaceDistributionMessage)
                .toList();
    }

    private String buildThirdPartySalesPlaceDistributionMessage(SalesPlace salesPlace) {
        String producersDistributionInfo = getProducers(Producer::isThirdParty)
                .stream()
                .filter(producer -> producer.getRouteNodes()
                        .stream()
                        .map(RouteNode::getSalesPlaceValues)
                        .anyMatch(values -> !BigDecimalUtils.isNullOrZero(values.get(salesPlace).getAmount())))
                .map(producer -> {
                    BigDecimal totalDistribution = getDistribution(producer,
                            null,
                            null,
                            salesPlace.getId(),
                            Producer::isThirdParty,
                            UnaryOperator.identity());

                    String formattedValue = formatDecimalValue("#,##0.000", totalDistribution);

                    return String.format(getBundle().getString("producerDistributionInfo"),
                            producer.getName().toUpperCase(),
                            formattedValue);
                })
                .collect(Collectors.joining(SEMICOLON));

        return String.format(getBundle().getString("thirdPartySalesPlaceDistributionMessage"),
                PlannedOrderPrintedFormUtils.getBulletPoint(salesPlace.getStarCount()),
                salesPlace.getName().toUpperCase(),
                producersDistributionInfo);
    }

    @Value
    @Builder
    @EqualsAndHashCode(onlyExplicitlyIncluded = true)
    public static class Producer {
        /**
         * ID Производителя.
         */
        @EqualsAndHashCode.Include
        UUID id;

        /**
         * Наименование Производителя.
         */
        String name;

        /**
         * Третье лицо.
         */
        boolean thirdParty;

        /**
         * Список ПСП.
         */
        List<RouteNode> routeNodes;

        @SuppressWarnings("unused")
        public boolean isFirstRouteNode(RouteNode routeNode) {
            return routeNodes.indexOf(routeNode) == 0 && routeNodes.size() > 1;
        }

        @SuppressWarnings("unused")
        public boolean isLastRouteNode(RouteNode routeNode) {
            return routeNodes.indexOf(routeNode) == routeNodes.size() - 1 && routeNodes.size() > 1;
        }
    }

    @Value
    @Builder
    @EqualsAndHashCode(onlyExplicitlyIncluded = true)
    public static class RouteNode {
        /**
         * ID ПСП.
         */
        @EqualsAndHashCode.Include
        UUID id;

        /**
         * Наименование ПСП.
         */
        String name;

        /**
         * Остатки на начало периода.
         */
        OrderItemData startOfThePeriodRemains;

        /**
         * Сдача.
         */
        OrderItemData delivery;

        /**
         * Остатки на конец периода.
         */
        OrderItemData endOfThePeriodRemains;

        /**
         * Распределено.
         */
        OrderItemData distributed;

        /**
         * Соответствие района сбыта и его объема.
         */
        Map<SalesPlace, OrderItemData> salesPlaceValues;
    }

    @Value
    @Builder
    @EqualsAndHashCode(onlyExplicitlyIncluded = true)
    public static class SalesPlace {
        /**
         * ID района сбыта.
         */
        @EqualsAndHashCode.Include
        UUID id;

        /**
         * Наименование района сбыта.
         */
        String name;

        /**
         * Количество звёздочек для отображения.
         */
        int starCount;

        @SuppressWarnings("unused")
        public String getDisplayName() {
            return name + PlannedOrderPrintedFormUtils.getBulletPoint(starCount);
        }
    }
}
