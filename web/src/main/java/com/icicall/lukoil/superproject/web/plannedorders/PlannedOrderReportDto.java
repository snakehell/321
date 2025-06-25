package com.icicall.lukoil.superproject.web.plannedorders;

import com.icicall.lukoil.superproject.common.web.plannedorders.PlannedOrderItemDto;
import com.icicall.lukoil.superproject.common.web.plannedorders.ProducerRouteNodeDto;
import com.icicall.lukoil.superproject.common.web.plannedorders.SalesPlaceDirection;
import com.icicall.lukoil.superproject.common.web.salesplaces.SalesPlaceDto;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.FieldDefaults;
import lombok.val;

import java.io.Serializable;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.YearMonth;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.BooleanSupplier;
import java.util.function.UnaryOperator;

import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractField;
import static com.icicall.lukoil.superproject.web.plannedorders.PlannedOrderUtils.createChangeSupplier;

@Data
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class PlannedOrderReportDto implements Serializable {
    /**
     * Период заявки.
     */
    YearMonth period;
    /**
     * Оформлено.
     */
    BigDecimal planBatchVolume;
    /**
     * Производитель / ПСП.
     */
    @EqualsAndHashCode.Include
    ProducerRouteNodeDto producerRouteNode;
    /**
     * Использование мобильной нефти.
     */
    PlannedOrderItemDto mobileOil;
    /**
     * Остатки на начало периода.
     */
    PlannedOrderItemDto startOfThePeriodRemains;
    /**
     * Сдача.
     */
    PlannedOrderItemDto delivery;
    /**
     * Признак корректировки.
     */
    boolean correction;
    /**
     * Элементы заявки с районом сбыта.
     */
    Map<SalesPlaceDirection, List<PlannedOrderItemDto>> itemsBySalesPlaceGroup = new HashMap<>();

    public BigDecimal getDistributed() {
        return getDistributed(UnaryOperator.identity());
    }

    public BigDecimal getDistributed(UnaryOperator<PlannedOrderItemDto> itemExtractor) {
        return itemsBySalesPlaceGroup.values()
                .stream()
                .flatMap(Collection::stream)
                .map(itemExtractor)
                .filter(Objects::nonNull)
                .map(PlannedOrderItemDto::getAmount)
                .filter(Objects::nonNull)
                .map(a -> a.setScale(0, RoundingMode.HALF_UP))
                .reduce(BigDecimal::add)
                .orElse(null);
    }

    public PlannedOrderItemDto getMobileOil() {
        if (producerRouteNode.isEndOfThePeriodRemainsEqualZero()) {
            val changeAmount = extractField(delivery, PlannedOrderItemDto::getAmount) == null
                    ? BigDecimal.ZERO
                    : delivery.getAmount().setScale(0, RoundingMode.HALF_UP);

            val amount = changeAmount
                    .multiply(BigDecimal.valueOf(2))
                    .divide(BigDecimal.valueOf(extractField(period, YearMonth::lengthOfMonth)),
                            3,
                            RoundingMode.HALF_UP);

            mobileOil.setAmount(amount);
        }

        return mobileOil;
    }

    public BigDecimal getEndOfThePeriodRemains() {
        return getEndOfThePeriodRemains(UnaryOperator.identity());
    }

    public BigDecimal getEndOfThePeriodRemains(UnaryOperator<PlannedOrderItemDto> itemExtractor) {
        val dividedPeriod = BigDecimal.valueOf(extractField(period, YearMonth::lengthOfMonth));

        PlannedOrderItemDto delivery = itemExtractor.apply(this.delivery);
        PlannedOrderItemDto mobileOil = itemExtractor.apply(this.mobileOil);

        val changeAmount = extractField(delivery, PlannedOrderItemDto::getAmount) == null
                ? BigDecimal.ZERO
                : delivery.getAmount().setScale(0, RoundingMode.HALF_UP);
        val mobileOilAmount = extractField(mobileOil, PlannedOrderItemDto::getAmount) == null
                ? BigDecimal.ZERO
                : mobileOil.getAmount().setScale(0, RoundingMode.HALF_UP);

        return changeAmount
                .divide(dividedPeriod, 3, RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(2))
                .setScale(0, RoundingMode.HALF_UP)
                .subtract(mobileOilAmount);
    }

    public BigDecimal getAvailableResources() {
        val changeAmount = extractField(delivery, PlannedOrderItemDto::getAmount) == null
                ? BigDecimal.ZERO
                : delivery.getAmount().setScale(0, RoundingMode.HALF_UP);

        val startOfThePeriodRemainsAmount =
                extractField(startOfThePeriodRemains, PlannedOrderItemDto::getAmount) == null
                        ? BigDecimal.ZERO
                        : startOfThePeriodRemains.getAmount().setScale(0, RoundingMode.HALF_UP);

        val planBatchAmount = getPlanBatchVolume() == null
                ? BigDecimal.ZERO
                : getPlanBatchVolume().setScale(0, RoundingMode.HALF_UP);

        return startOfThePeriodRemainsAmount
                .add(changeAmount)
                .subtract(getEndOfThePeriodRemains())
                .subtract(planBatchAmount);
    }

    public BigDecimal getSalesPlaceDirectionSum(SalesPlaceDirection direction) {
        return getSalesPlaceDirectionSum(direction, UnaryOperator.identity());
    }

    public BigDecimal getSalesPlaceDirectionSum(SalesPlaceDirection direction,
                                                 UnaryOperator<PlannedOrderItemDto> itemExtractor) {

        return itemsBySalesPlaceGroup.values()
                .stream()
                .flatMap(Collection::stream)
                .map(itemExtractor)
                .filter(Objects::nonNull)
                .filter(i -> i.getDirection() == direction)
                .map(PlannedOrderItemDto::getAmount)
                .filter(Objects::nonNull)
                .map(a -> a.setScale(0, RoundingMode.HALF_UP))
                .reduce(BigDecimal::add)
                .orElse(null);
    }

    public PlannedOrderItemDto findItem(SalesPlaceDto salesPlace, SalesPlaceDirection direction) {
        return itemsBySalesPlaceGroup.get(direction)
                .stream()
                .filter(p -> Objects.equals(p.getSalesPlace(), salesPlace))
                .findAny()
                .orElseThrow();
    }

    public BooleanSupplier getEndOfThePeriodRemainsChangedSupplier() {
        return createChangeSupplier(this::getEndOfThePeriodRemains,
                () -> getEndOfThePeriodRemains(PlannedOrderItemDto::getPreviousItem));
    }

    public BooleanSupplier getDistributedChangedSupplier() {
        return createChangeSupplier(this::getDistributed, () -> getDistributed(PlannedOrderItemDto::getPreviousItem));
    }

    public BooleanSupplier getDirectionSumChangedSupplier(SalesPlaceDirection direction) {
        return createChangeSupplier(() -> getSalesPlaceDirectionSum(direction),
                () -> getSalesPlaceDirectionSum(direction, PlannedOrderItemDto::getPreviousItem));
    }
}
