package com.icicall.lukoil.superproject.web.plannedorders.oil;

import com.icicall.lukoil.superproject.common.web.plannedorders.OrderItem;
import com.icicall.lukoil.superproject.common.web.plannedorders.PlannedOrderItemDto;
import com.icicall.lukoil.superproject.common.web.plannedorders.ProducerRouteNodeDto;
import com.icicall.lukoil.superproject.common.web.plannedorders.SalesPlaceDirection;
import com.icicall.lukoil.superproject.common.web.salesplaces.SalesPlaceDto;
import com.icicall.lukoil.superproject.web.plannedorders.PlannedOrderUtils;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.FieldDefaults;
import lombok.val;

import java.io.Serializable;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.BooleanSupplier;
import java.util.function.UnaryOperator;

import static com.icicall.lukoil.superproject.web.plannedorders.PlannedOrderUtils.createChangeSupplier;
import static com.icicall.lukoil.superproject.web.plannedorders.PlannedOrderUtils.getRoundedAmount;

@Data
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class PlannedOrderReportDto implements Serializable {
    /**
     * Количество дней в периоде заявки.
     */
    int periodDaysNumber;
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

    /**
     * Производитель / ПСП предыдущей версии заявки. Необходим для корректного определения стиля ячейки.
     */
    ProducerRouteNodeDto previousProducerRouteNode;

    public BigDecimal getDistributed() {
        return getDistributed(UnaryOperator.identity());
    }

    public BigDecimal getDistributed(UnaryOperator<OrderItem> itemExtractor) {
        return itemsBySalesPlaceGroup.values()
                .stream()
                .flatMap(Collection::stream)
                .map(itemExtractor)
                .filter(Objects::nonNull)
                .map(OrderItem::getAmount)
                .filter(Objects::nonNull)
                .map(PlannedOrderUtils::setScale)
                .reduce(BigDecimal::add)
                .orElse(null);
    }

    public PlannedOrderItemDto getMobileOil() {
        if (producerRouteNode.isEndOfThePeriodRemainsEqualZero()) {
            mobileOil.setAmount(null);
        }

        return mobileOil;
    }

    public BigDecimal getEndOfThePeriodRemains() {
        return getEndOfThePeriodRemains(UnaryOperator.identity(), producerRouteNode.isEndOfThePeriodRemainsEqualZero());
    }

    private BigDecimal getEndOfThePeriodRemains(UnaryOperator<OrderItem> itemExtractor,
                                                boolean endOfThePeriodRemainsEqualZero) {
        if (endOfThePeriodRemainsEqualZero) {
            return BigDecimal.ZERO;
        }

        val dividedPeriodDaysNumber = BigDecimal.valueOf(periodDaysNumber);

        OrderItem delivery = itemExtractor.apply(this.delivery);
        OrderItem mobileOil = itemExtractor.apply(this.mobileOil);

        val changeAmount = getRoundedAmount(delivery);
        val mobileOilAmount = getRoundedAmount(mobileOil);

        return changeAmount
                .divide(dividedPeriodDaysNumber, 3, RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(2))
                .setScale(0, RoundingMode.HALF_UP)
                .subtract(mobileOilAmount);
    }

    public BigDecimal getEndOfThePeriodRemainsPreviousValue() {
        if (previousProducerRouteNode == null) {
            return null;
        }

        return getEndOfThePeriodRemains(
                OrderItem::getPreviousItem, previousProducerRouteNode.isEndOfThePeriodRemainsEqualZero());
    }

    public BigDecimal getAvailableResources() {
        val changeAmount = getRoundedAmount(delivery);
        val startOfThePeriodRemainsAmount = getRoundedAmount(startOfThePeriodRemains);
        val planBatchAmount = getRoundedAmount(this::getPlanBatchVolume);

        return startOfThePeriodRemainsAmount
                .add(changeAmount)
                .subtract(getEndOfThePeriodRemains())
                .subtract(planBatchAmount);
    }

    public BigDecimal getSalesPlaceDirectionSum(SalesPlaceDirection direction) {
        return getSalesPlaceDirectionSum(direction, UnaryOperator.identity());
    }

    public BigDecimal getSalesPlaceDirectionSum(SalesPlaceDirection direction,
                                                UnaryOperator<OrderItem> itemExtractor) {

        return itemsBySalesPlaceGroup.values()
                .stream()
                .flatMap(Collection::stream)
                .map(itemExtractor)
                .filter(Objects::nonNull)
                .filter(i -> i.getDirection() == direction)
                .map(OrderItem::getAmount)
                .filter(Objects::nonNull)
                .map(PlannedOrderUtils::setScale)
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
        return createChangeSupplier(this::getEndOfThePeriodRemains, this::getEndOfThePeriodRemainsPreviousValue);
    }

    public BooleanSupplier getDistributedChangedSupplier() {
        return createChangeSupplier(this::getDistributed, () -> getDistributed(OrderItem::getPreviousItem));
    }

    public BooleanSupplier getDirectionSumChangedSupplier(SalesPlaceDirection direction) {
        return createChangeSupplier(() -> getSalesPlaceDirectionSum(direction),
                () -> getSalesPlaceDirectionSum(direction, OrderItem::getPreviousItem));
    }
}
