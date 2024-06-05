package com.icicall.lukoil.superproject.db.tankers;

import com.icicall.lukoil.superproject.application.tankers.TankerNamesWithUsesQuery;
import com.icicall.lukoil.superproject.db.Jooq;

import com.icicall.lukoil.superproject.db.utils.QueryUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.jooq.Condition;
import org.jooq.Field;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static com.icicall.lukoil.superproject.db.Tables.SHIPMENTS;
import static com.icicall.lukoil.superproject.db.Tables.TANKERLOADS;
import static com.icicall.lukoil.superproject.db.Tables.TANKER_NAMES;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACTS;

import static org.jooq.impl.DSL.exists;
import static org.jooq.impl.DSL.selectOne;
import static org.jooq.impl.DSL.when;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TankerNamesWithUsesQueryImpl implements TankerNamesWithUsesQuery {

    Jooq jooq;

    @Override
    public List<UUID> perform(Integer tankerId) {
        val dateForTankerName = when(TANKERLOADS.TRANSFERRING,
                QueryUtils.getLastDayOfMonthForYearMonth(TANKERLOADS.PLAN_BATCH_TILL))
                .otherwise(TANKERLOADS.SHIPPING_DATE_TILL);

        var query = jooq.create()
                .select(TANKER_NAMES.ID)
                .from(TANKER_NAMES)
                .where(TANKER_NAMES.TANKER_ID.eq(tankerId)
                        .and(exists(selectOne()
                                .from(SHIPMENTS)
                                .where(SHIPMENTS.TANKER_ID.eq(tankerId)
                                        .and(buildDateShipmentCondition(SHIPMENTS.SHIPMENT_DATE))))
                                .or(exists(selectOne()
                                        .from(TRANSSHIPMENT_ACTS)
                                        .where(TRANSSHIPMENT_ACTS.TANKER_ID.eq(tankerId)
                                                .and(buildDateShipmentCondition(TRANSSHIPMENT_ACTS.DATE)))))
                                .or(exists(selectOne()
                                        .from(TANKERLOADS)
                                        .where(TANKERLOADS.TANKER_ID.eq(tankerId)
                                                .and(buildDateShipmentCondition(dateForTankerName)))))));

        return query.fetch(TANKER_NAMES.ID);
    }

    private static Condition buildDateShipmentCondition(Field<LocalDate> date) {
        return date.ge(TANKER_NAMES.SINCE_DATE)
                .and(date.le(TANKER_NAMES.TILL_DATE)
                        .or(TANKER_NAMES.TILL_DATE.isNull()));
    }
}
