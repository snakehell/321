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

import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractField;
import static java.math.BigDecimal.ZERO;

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
     * Элементы заявки с районом сбыта.
     */
    Map<SalesPlaceDirection, List<PlannedOrderItemDto>> itemsBySalesPlaceGroup = new HashMap<>();

    public BigDecimal getDistributed() {
        return itemsBySalesPlaceGroup.values()
                .stream()
                .flatMap(Collection::stream)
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
        val dividedPeriod = BigDecimal.valueOf(extractField(period, YearMonth::lengthOfMonth));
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

    public BigDecimal getInternalMarketSum() {
        return getSalesPlaceGroupSum(SalesPlaceDirection.INTERNAL_MARKET);
    }

    public BigDecimal getEaeuSum() {
        return getSalesPlaceGroupSum(SalesPlaceDirection.EAEU);
    }

    public BigDecimal getExportSum() {
        return getSalesPlaceGroupSum(SalesPlaceDirection.EXPORT);
    }

    public BigDecimal getOthersSum() {
        return getSalesPlaceGroupSum(SalesPlaceDirection.OTHERS);
    }

    public List<PlannedOrderItemDto> getItemsBy(SalesPlaceDirection group) {
        return itemsBySalesPlaceGroup.get(group);
    }

    private BigDecimal getSalesPlaceGroupSum(SalesPlaceDirection direction) {
        List<PlannedOrderItemDto> itemsBy = getItemsBy(direction);

        if (itemsBy == null) {
            return ZERO;
        }

        return itemsBy.stream()
                .filter(Objects::nonNull)
                .map(PlannedOrderItemDto::getAmount)
                .filter(Objects::nonNull)
                .map(a -> a.setScale(0, RoundingMode.HALF_UP))
                .reduce(BigDecimal::add)
                .orElse(null);
    }

    public PlannedOrderItemDto findItem(SalesPlaceDto salesPlace, SalesPlaceDirection direction) {
        return getItemsBy(direction)
                .stream()
                .filter(p -> Objects.equals(p.getSalesPlace(), salesPlace))
                .findAny()
                .orElseThrow();
    }
}
