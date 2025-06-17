package com.icicall.lukoil.superproject.web.downloadreports.plannedorders;

import com.icicall.lukoil.superproject.common.contracts.ContractContentDto;
import com.icicall.lukoil.superproject.common.utils.DateUtils;
import com.icicall.lukoil.superproject.common.web.plannedorders.SalesPlaceDirection;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Value;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.ResourceBundle;
import java.util.UUID;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.common.utils.Constants.THOUSAND;
import static com.icicall.lukoil.superproject.common.utils.DateUtils.convertMonthToVerbal;
import static com.icicall.lukoil.superproject.common.utils.DateUtils.convertToNominativeCase;
import static com.icicall.lukoil.superproject.web.utils.Constants.SEMICOLON;
import static com.icicall.lukoil.superproject.web.utils.FormatUtils.formatDecimalValue;

@Value
public class PlannedOrderOilPrintedForm implements PlannedOrderPrintedForm {

    private static final ResourceBundle bundle = ResourceBundle.getBundle(
            "com.icicall.lukoil.superproject.web.PlannedOrderByOilPrintedForm");

    /**
     * Номер заявки.
     */
    String outgoingNumber;

    /**
     * Дата заявки.
     */
    LocalDate letterDate;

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
    TransportationContract transportationContract;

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
                .mapToInt(p -> 1 + p.getRouteNodes().size())
                .sum();

        int thirdPartySalesPlacesCount = getThirdPartySalesPlaceDistribution().size();

        return defaultRowsCount + additionalTableRowsCount + thirdPartySalesPlacesCount;
    }

    @Override
    public int getTotalColumnsCount() {
        final int defaultColumnsCount = 5;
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

    @Override
    public List<String> getFileNameParams() {
        DateTimeFormatter dateFormatter = DateUtils.getDateFormatter(DateUtils.DatePattern.DEFAULT_WITH_DASHES);
        return List.of(dateFormatter.format(letterDate));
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
    public static String getDirectionLabel(SalesPlaceDirection direction) {
        return switch (direction) {
            case INTERNAL_MARKET -> bundle.getString("internalMarketDelivery");
            case EAEU -> bundle.getString("eaeuDelivery");
            case EXPORT -> bundle.getString("exportDelivery");
            case OTHERS -> bundle.getString("othersDelivery");
        };
    }

    @SuppressWarnings("unused")
    public static String getDirectionTotalLabel(SalesPlaceDirection direction) {
        return switch (direction) {
            case INTERNAL_MARKET -> bundle.getString("internalMarketDeliveryTotal");
            case EAEU -> bundle.getString("eaeuDeliveryTotal");
            case EXPORT -> bundle.getString("exportDeliveryTotal");
            case OTHERS -> bundle.getString("othersDeliveryTotal");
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

    private BigDecimal getTotal(PlannedOrderOilPrintedForm.Producer producer,
                                Predicate<PlannedOrderOilPrintedForm.Producer> predicate,
                                Function<PlannedOrderOilPrintedForm.RouteNode, BigDecimal> mapFunction) {

        return producers.stream()
                .filter(p -> producer == null || Objects.equals(p, producer))
                .filter(predicate)
                .flatMap(p -> p.getRouteNodes().stream())
                .map(mapFunction)
                .filter(Objects::nonNull)
                .map(a -> a.setScale(0, RoundingMode.HALF_UP))
                .reduce(BigDecimal::add)
                .map(this::getConvertedValue)
                .orElse(null);
    }

    @SuppressWarnings("unused")
    public BigDecimal getDirectionDistribution(SalesPlaceDirection salesPlaceDirection,
                                               PlannedOrderOilPrintedForm.Producer producer) {

        return getDistribution(producer,
                null,
                entry -> salesPlaces.get(salesPlaceDirection).contains(entry.getKey()),
                p -> !p.isThirdParty());
    }

    @SuppressWarnings("unused")
    public BigDecimal getDirectionDistribution(SalesPlaceDirection salesPlaceDirection) {
        return getDistribution(null,
                null,
                entry -> salesPlaces.get(salesPlaceDirection).contains(entry.getKey()),
                p -> !p.isThirdParty());
    }

    @SuppressWarnings("unused")
    public BigDecimal getDirectionDistribution(PlannedOrderOilPrintedForm.Producer producer,
                                               SalesPlace salesPlace) {
        return getDistribution(producer,
                null,
                entry -> entry.getKey().equals(salesPlace),
                p -> !p.isThirdParty());
    }

    @SuppressWarnings("unused")
    public BigDecimal getDirectionDistribution(SalesPlace salesPlace) {
        return getDistribution(null,
                null,
                entry -> entry.getKey().equals(salesPlace),
                p -> !p.isThirdParty());
    }

    @SuppressWarnings("unused")
    public BigDecimal getDirectionDistribution(SalesPlaceDirection salesPlaceDirection,
                                               PlannedOrderOilPrintedForm.RouteNode routeNode) {
        return getDistribution(null,
                routeNode,
                entry -> salesPlaces.get(salesPlaceDirection).contains(entry.getKey()),
                p -> !p.isThirdParty());
    }

    @SuppressWarnings("unused")
    public BigDecimal getDirectionDistributionTotal(SalesPlaceDirection salesPlaceDirection) {
        return getDistribution(null,
                null,
                entry -> salesPlaces.get(salesPlaceDirection).contains(entry.getKey()),
                p -> true);
    }

    @SuppressWarnings("unused")
    public BigDecimal getDirectionDistributionTotal(SalesPlace salesPlace) {
        return getDistribution(null,
                null,
                entry -> entry.getKey().equals(salesPlace),
                p -> true);
    }

    private BigDecimal getDistribution(PlannedOrderOilPrintedForm.Producer producer,
                                       PlannedOrderOilPrintedForm.RouteNode routeNode,
                                       Predicate<Map.Entry<SalesPlace, BigDecimal>> salesPlacePredicate,
                                       Predicate<PlannedOrderOilPrintedForm.Producer> producerPredicate) {

        return producers.stream()
                .filter(p -> producer == null || Objects.equals(p, producer))
                .filter(producerPredicate)
                .flatMap(p -> p.getRouteNodes().stream())
                .filter(rn -> routeNode == null || Objects.equals(rn, routeNode))
                .flatMap(rn -> rn.getSalesPlaceValues().entrySet()
                        .stream()
                        .filter(salesPlacePredicate))
                .map(Map.Entry::getValue)
                .filter(Objects::nonNull)
                .map(a -> a.setScale(0, RoundingMode.HALF_UP))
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
                        .anyMatch(values -> values.get(salesPlace) != null))
                .map(producer -> {
                    BigDecimal totalDistribution = getDistribution(producer,
                            null,
                            entry -> entry.getKey().equals(salesPlace),
                            Producer::isThirdParty);

                    String formattedValue = formatDecimalValue("#,##0.000", totalDistribution);

                    return String.format(bundle.getString("producerDistributionInfo"),
                            producer.getName().toUpperCase(),
                            formattedValue);
                })
                .collect(Collectors.joining(SEMICOLON));

        return String.format(bundle.getString("thirdPartySalesPlaceDistributionMessage"),
                PlannedOrderPrintedFormUtils.getBulletPoint(salesPlace.getStarCount()),
                salesPlace.getName().toUpperCase(),
                producersDistributionInfo);
    }

    @Value
    @Builder
    public static class TransportationContract implements ContractContentDto {
        /**
         * Реестровый номер договора.
         */
        String registryNumber;

        /**
         * Полный номер договора.
         */
        String fullNumber;

        /**
         * Номер доп соглашения.
         */
        String additionalAgreementNumber;

        /**
         * Дата создания.
         */
        LocalDate creationDate;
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
        BigDecimal startOfThePeriodRemains;

        /**
         * Сдача.
         */
        BigDecimal delivery;

        /**
         * Остатки на конец периода.
         */
        BigDecimal endOfThePeriodRemains;

        /**
         * Распределено.
         */
        BigDecimal distributed;

        /**
         * Соответствие района сбыта и его объема.
         */
        Map<SalesPlace, BigDecimal> salesPlaceValues;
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
