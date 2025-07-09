package com.icicall.lukoil.superproject.web.downloadreports.plannedorders;

import com.icicall.lukoil.superproject.common.utils.DateUtils;
import lombok.Builder;
import lombok.Value;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.ResourceBundle;
import java.util.function.Function;

import static com.icicall.lukoil.superproject.common.utils.DateUtils.convertToPrepositionalCase;
import static com.icicall.lukoil.superproject.web.utils.Constants.COMMA;
import static com.icicall.lukoil.superproject.web.utils.Constants.WHITESPACE;

@Value
public class PlannedOrderOilProductPrintedForm implements PlannedOrderPrintedForm {

    private static final ResourceBundle bundle = ResourceBundle.getBundle(
            "com.icicall.lukoil.superproject.web.PlannedOrderPrintedForm");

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
     * Заголовок заявки.
     */
    String header;

    /**
     * Период планирования.
     */
    YearMonth period;

    /**
     * Контракт.
     */
    PlannedOrderTransportationContract transportationContract;

    /**
     * Количество приложений.
     */
    Integer appendixNumber;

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
     * Список данных, сгруппированных по продуктам.
     */
    List<Product> products;

    /**
     * Список комментариев.
     */
    List<Comment> comments;

    @Override
    public int getTotalRowsCount() {
        final int defaultRowsCount = correction
                ? 22
                : 20;
        int commentsSize = 0;
        int appendixRows = 0;

        int tableRowsCount = products.stream()
                .mapToInt(product -> product.getProducerDeparturePoints()
                        .stream()
                        .mapToInt(producerDeparturePoint -> producerDeparturePoint.getDestinationPoints().size() + 1)
                        .sum() + 2)
                .sum();

        if (!CollectionUtils.isEmpty(comments)) {
            commentsSize = comments.size() + 1;
        }

        if (appendixNumber != null) {
            appendixRows = 2;
        }

        return defaultRowsCount + commentsSize + tableRowsCount + appendixRows;
    }

    @Override
    public int getTotalColumnsCount() {
        final int defaultColumnsCount = correction
                ? 11
                : 7;
        return defaultColumnsCount;
    }

    @Override
    public String getSheetName() {
        return bundle.getString(correction
                ? "correction"
                : "plannedOrder");
    }

    @Override
    public String getTemplatePath() {
        return correction
                ? "/META-INF/resources/exceltemplates/plannedOrderOilProductCorrectionTemplate.xlsx"
                : "/META-INF/resources/exceltemplates/plannedOrderOilProductTemplate.xlsx";
    }

    @Override
    public String getFileNameBundleKey() {
        return correction
                ? "plannedOrderOilProductCorrection"
                : "plannedOrderOilProduct";
    }

    @SuppressWarnings("unused")
    public String getFormattedPeriod() {
        return convertToPrepositionalCase(period).toUpperCase();
    }

    @SuppressWarnings("unused")
    public String dateFormat(LocalDate date) {
        if (date != null) {
            return DateUtils.getDateFormatter().format(date);
        }

        return null;
    }

    @SuppressWarnings("unused")
    public BigDecimal getStartOfThePeriodRemainsTotal() {
        return getTotal(Product::getStartOfThePeriodRemainsProductTotal);
    }

    @SuppressWarnings("unused")
    public BigDecimal getMobileLeftoversTotal() {
        return getTotal(Product::getMobileLeftoversProductTotal);
    }

    @SuppressWarnings("unused")
    public BigDecimal getAcceptanceTotal() {
        return getTotal(Product::getAcceptanceProductTotal);
    }

    @SuppressWarnings("unused")
    public BigDecimal getPreviousAcceptanceTotal() {
        return getTotal(Product::getPreviousAcceptanceProductTotal);
    }

    @SuppressWarnings("unused")
    public BigDecimal getDeliveryTotal() {
        return getTotal(Product::getDeliveryProductTotal);
    }

    @SuppressWarnings("unused")
    public BigDecimal getPreviousDeliveryTotal() {
        return getTotal(Product::getPreviousDeliveryProductTotal);
    }

    @SuppressWarnings("unused")
    public BigDecimal getEndOfThePeriodRemainsTotal() {
        return getTotal(Product::getEndOfThePeriodRemainsProductTotal);
    }

    @SuppressWarnings("unused")
    public BigDecimal getAcceptanceDifferenceTotal() {
        return getTotal(Product::getAcceptanceDifferenceProductTotal);
    }

    @SuppressWarnings("unused")
    public BigDecimal getDeliveryDifferenceTotal() {
        return getTotal(Product::getDeliveryDifferenceProductTotal);
    }

    private BigDecimal getTotal(Function<Product, BigDecimal> mapper) {
        return products.stream()
                .map(mapper)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    @Builder
    @Value
    public static class Product {
        String productName;
        List<ProducerDeparturePoint> producerDeparturePoints;

        public BigDecimal getStartOfThePeriodRemainsProductTotal() {
            return getTotal(null, DestinationPoint::getStartOfThePeriodRemains);
        }

        public BigDecimal getMobileLeftoversProductTotal() {
            return getTotal(null, DestinationPoint::getMobileLeftovers);
        }

        public BigDecimal getAcceptanceProductTotal() {
            return getTotal(null, DestinationPoint::getAcceptance);
        }

        public BigDecimal getPreviousAcceptanceProductTotal() {
            return getTotal(null, DestinationPoint::getPreviousAcceptance);
        }

        public BigDecimal getDeliveryProductTotal() {
            return getTotal(null, DestinationPoint::getDelivery);
        }

        public BigDecimal getPreviousDeliveryProductTotal() {
            return getTotal(null, DestinationPoint::getPreviousDelivery);
        }

        public BigDecimal getEndOfThePeriodRemainsProductTotal() {
            return getTotal(null, DestinationPoint::getEndOfThePeriodRemains);
        }

        public BigDecimal getAcceptanceDifferenceProductTotal() {
            return getTotal(null, DestinationPoint::getAcceptanceDifference);
        }

        public BigDecimal getDeliveryDifferenceProductTotal() {
            return getTotal(null, DestinationPoint::getDeliveryDifference);
        }

        @SuppressWarnings("unused")
        public BigDecimal getStartOfThePeriodRemainsProducerDeparturePointTotal(
                ProducerDeparturePoint producerDeparturePoint) {

            return getTotal(producerDeparturePoint, DestinationPoint::getStartOfThePeriodRemains);
        }

        @SuppressWarnings("unused")
        public BigDecimal getMobileLeftoversProducerDeparturePointTotal(ProducerDeparturePoint producerDeparturePoint) {
            return getTotal(producerDeparturePoint, DestinationPoint::getMobileLeftovers);
        }

        @SuppressWarnings("unused")
        public BigDecimal getAcceptanceProducerDeparturePointTotal(ProducerDeparturePoint producerDeparturePoint) {
            return getTotal(producerDeparturePoint, DestinationPoint::getAcceptance);
        }

        @SuppressWarnings("unused")
        public BigDecimal getPreviousAcceptanceProducerDeparturePointTotal(
                ProducerDeparturePoint producerDeparturePoint) {

            return getTotal(producerDeparturePoint, DestinationPoint::getPreviousAcceptance);
        }

        @SuppressWarnings("unused")
        public BigDecimal getDeliveryProducerDeparturePointTotal(ProducerDeparturePoint producerDeparturePoint) {
            return getTotal(producerDeparturePoint, DestinationPoint::getDelivery);
        }

        @SuppressWarnings("unused")
        public BigDecimal getPreviousDeliveryProducerDeparturePointTotal(
                ProducerDeparturePoint producerDeparturePoint) {

            return getTotal(producerDeparturePoint, DestinationPoint::getPreviousDelivery);
        }

        @SuppressWarnings("unused")
        public BigDecimal getEndOfThePeriodRemainsProducerDeparturePointTotal(
                ProducerDeparturePoint producerDeparturePoint) {

            return getTotal(producerDeparturePoint, DestinationPoint::getEndOfThePeriodRemains);
        }

        @SuppressWarnings("unused")
        public BigDecimal getAcceptanceDifferenceProducerDeparturePointTotal(
                ProducerDeparturePoint producerDeparturePoint) {

            return getTotal(producerDeparturePoint, DestinationPoint::getAcceptanceDifference);
        }

        @SuppressWarnings("unused")
        public BigDecimal getDeliveryDifferenceProducerDeparturePointTotal(
                ProducerDeparturePoint producerDeparturePoint) {

            return getTotal(producerDeparturePoint, DestinationPoint::getDeliveryDifference);
        }

        private BigDecimal getTotal(ProducerDeparturePoint producerDeparturePoint,
                                    Function<DestinationPoint, BigDecimal> mapFunction) {

            return producerDeparturePoints.stream()
                    .filter(p -> producerDeparturePoint == null || Objects.equals(p, producerDeparturePoint))
                    .map(ProducerDeparturePoint::getDestinationPoints)
                    .flatMap(Collection::stream)
                    .map(mapFunction)
                    .filter(Objects::nonNull)
                    .map(a -> a.setScale(3, RoundingMode.HALF_UP))
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
        }
    }

    @Builder
    @Value
    public static class ProducerDeparturePoint {
        String producerName;
        String departurePointName;
        List<DestinationPoint> destinationPoints;

        @SuppressWarnings("unused")
        public String getDisplayName() {
            return departurePointName + COMMA + producerName;
        }
    }

    @Builder
    @Value
    public static class DestinationPoint {
        String destinationPointName;
        BigDecimal startOfThePeriodRemains;
        BigDecimal mobileLeftovers;
        BigDecimal acceptance;
        BigDecimal previousAcceptance;
        BigDecimal delivery;
        BigDecimal previousDelivery;
        int starsCount;
        List<ExcelFontParameters> excelFontParameters;

        public BigDecimal getEndOfThePeriodRemains() {
            return startOfThePeriodRemains.add(acceptance)
                    .subtract(delivery);
        }

        public BigDecimal getAcceptanceDifference() {
            return acceptance.subtract(previousAcceptance);
        }

        public BigDecimal getDeliveryDifference() {
            return delivery.subtract(previousDelivery);
        }

        @SuppressWarnings("unused")
        public String getDisplayName() {
            return starsCount == 0
                    ? destinationPointName
                    : destinationPointName + WHITESPACE + PlannedOrderPrintedFormUtils.getBulletPoint(starsCount);
        }
    }

    @Builder
    @Value
    public static class Comment {
        String text;
        int starsCount;
        List<ExcelFontParameters> excelFontParameters;

        @SuppressWarnings("unused")
        public String getDisplayName() {
            return starsCount == 0
                    ? text
                    : PlannedOrderPrintedFormUtils.getBulletPoint(starsCount) + WHITESPACE + text;
        }
    }
}
