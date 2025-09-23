package com.icicall.lukoil.superproject.db.tankerloads;

import com.icicall.lukoil.superproject.common.web.enums.ShippingPeriodType;
import com.icicall.lukoil.superproject.common.web.riverloads.RiverloadSearchCriteria;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.jooq.Condition;
import org.jooq.DatePart;
import org.jooq.Field;
import org.springframework.util.CollectionUtils;

import java.time.LocalDate;
import java.util.List;

import static com.icicall.lukoil.superproject.db.Tables.TANKERLOADS;
import static com.icicall.lukoil.superproject.db.Tables.TANKERLOAD_POSITIONS;
import static org.jooq.impl.DSL.noCondition;
import static org.jooq.impl.DSL.trunc;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class RiverloadsInfoView {
    static Condition buildCondition(RiverloadSearchCriteria searchCriteria) {
        Condition condition = noCondition();

        ShippingPeriodType periodType = searchCriteria.getPeriodType();
        Field<LocalDate> shippingDate = trunc(TANKERLOADS.SHIPPING_DATE, DatePart.MONTH);

        if (periodType == ShippingPeriodType.MONTH && searchCriteria.getMonth() != null) {
            LocalDate month = searchCriteria.getMonth().atDay(1);

            condition = condition.and(shippingDate.eq(month));
        } else if (periodType == ShippingPeriodType.PERIOD
                && searchCriteria.getSince() != null
                && searchCriteria.getTill() != null) {

            LocalDate since = searchCriteria.getSince().atDay(1);
            LocalDate till = searchCriteria.getTill().atDay(1);

            condition = condition.and(shippingDate.le(till)
                    .and(shippingDate.ge(since)));
        }

        if (searchCriteria.getPortId() != null) {
            condition = condition.and(TANKERLOADS.DEPARTURE_POINT_ID.eq(searchCriteria.getPortId()));
        }

        if (!CollectionUtils.isEmpty(searchCriteria.getVettingInspectionStatuses())) {
            List<String> vettingInspectionStatuses = searchCriteria.getVettingInspectionStatuses()
                    .stream()
                    .map(Enum::name)
                    .toList();
            condition = condition.and(TANKERLOADS.VETTING_INSPECTION_STATUS.in(vettingInspectionStatuses));
        }

        if (searchCriteria.getMtrNodeId() != null) {
            condition = condition.and(TANKERLOAD_POSITIONS.MATERIAL_ID.eq(searchCriteria.getMtrNodeId()));
        }

        List<String> berths = searchCriteria.getBerths();
        if (!CollectionUtils.isEmpty(berths)) {
            condition = condition.and(TANKERLOADS.BERTH.in(berths));
        }

        if (!searchCriteria.isShowDeleted()) {
            condition = condition.and(TANKERLOADS.DELETED.isFalse())
                    .and(TANKERLOAD_POSITIONS.DELETED.isDistinctFrom(true));
        }

        if (!CollectionUtils.isEmpty(searchCriteria.getTankerIds())) {
            condition = condition.and(TANKERLOADS.TANKER_ID.in(searchCriteria.getTankerIds()));
        }

        if (searchCriteria.getShipmentConditionId() != null) {
            condition = condition.and(TANKERLOADS.SHIPMENT_CONDITION_ID.eq(searchCriteria.getShipmentConditionId()));
        }

        return condition;
    }
}
