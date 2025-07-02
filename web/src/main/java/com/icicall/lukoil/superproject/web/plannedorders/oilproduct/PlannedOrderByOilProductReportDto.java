package com.icicall.lukoil.superproject.web.plannedorders.oilproduct;

import com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeDto;
import com.icicall.lukoil.superproject.common.web.plannedorders.PlannedOrderItemDto;
import com.icicall.lukoil.superproject.common.web.plannedorders.ProducerRouteNodeDto;
import com.icicall.lukoil.superproject.common.web.plannedorders.SettingSalesPlaceDto;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.FieldDefaults;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractNotNullField;

@Data
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class PlannedOrderByOilProductReportDto implements Serializable {
    @EqualsAndHashCode.Include
    MaterialTechnicalResourceNodeDto product;
    Integer sortNumber;
    @Builder.Default
    List<Row> rows = new ArrayList<>();

    @Data
    @Builder
    public static class Row implements Serializable {
        ProducerRouteNodeDto producerRouteNode;
        PlannedOrderItemDto startOfThePeriodRemains;
        PlannedOrderItemDto mobileLeftovers;
        PlannedOrderItemDto acceptanceOgl;
        PlannedOrderItemDto delivery;
        SettingSalesPlaceDto destinationPoint;

        public BigDecimal getMobileLeftoversUsage() {
            return getStartOfThePeriodRemainsAmount()
                    .add(getAcceptanceOglAmount())
                    .subtract(getDeliveryAmount())
                    .subtract(getMobileLeftoversAmount());
        }

        public BigDecimal getEndOfThePeriodRemains() {
            return getStartOfThePeriodRemainsAmount()
                    .add(getAcceptanceOglAmount())
                    .subtract(getDeliveryAmount());
        }

        private BigDecimal getStartOfThePeriodRemainsAmount() {
            return extractNotNullField(startOfThePeriodRemains, PlannedOrderItemDto::getAmount, BigDecimal.ZERO);
        }

        private BigDecimal getAcceptanceOglAmount() {
            return extractNotNullField(acceptanceOgl, PlannedOrderItemDto::getAmount, BigDecimal.ZERO);
        }

        private BigDecimal getDeliveryAmount() {
            return extractNotNullField(delivery, PlannedOrderItemDto::getAmount, BigDecimal.ZERO);
        }

        private BigDecimal getMobileLeftoversAmount() {
            return extractNotNullField(mobileLeftovers, PlannedOrderItemDto::getAmount, BigDecimal.ZERO);
        }
    }
}
